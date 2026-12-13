package com.bizmanager.app.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.ProductDao;
import com.bizmanager.app.data.local.dao.StockMovementDao;
import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.database.BizManagerDatabase;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.StockMovementEntity;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.data.remote.dto.StockMovementDto;
import com.bizmanager.app.utils.AppError;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.NetworkMonitor;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.currency.MoneyUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Transaction-safe Inventory Repository.
 * Enforces idempotent stock movements, negative-stock prevention, and valuation math.
 */
@Singleton
public class InventoryRepository {

    private final BizManagerDatabase database;
    private final ProductDao productDao;
    private final StockMovementDao stockMovementDao;
    private final SyncQueueDao syncQueueDao;
    private final FirebaseFirestore firestore;
    private final FirebaseAuth firebaseAuth;
    private final NetworkMonitor networkMonitor;
    private final Gson gson;
    private final AppExecutors executors;

    @Inject
    public InventoryRepository(
            @NonNull BizManagerDatabase database,
            @NonNull ProductDao productDao,
            @NonNull StockMovementDao stockMovementDao,
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull FirebaseFirestore firestore,
            @NonNull FirebaseAuth firebaseAuth,
            @NonNull NetworkMonitor networkMonitor,
            @NonNull Gson gson,
            @NonNull AppExecutors executors) {
        this.database = database;
        this.productDao = productDao;
        this.stockMovementDao = stockMovementDao;
        this.syncQueueDao = syncQueueDao;
        this.firestore = firestore;
        this.firebaseAuth = firebaseAuth;
        this.networkMonitor = networkMonitor;
        this.gson = gson;
        this.executors = executors;
    }

    @NonNull
    public LiveData<List<StockMovementEntity>> observeMovements(@NonNull String businessId) {
        return stockMovementDao.observeMovements(businessId);
    }

    /**
     * Pure stock math helper: computes new stock for a given movement type.
     */
    @NonNull
    public static BigDecimal computeNewStock(
            @NonNull BigDecimal currentStock,
            @NonNull BigDecimal quantity,
            @NonNull String movementType,
            boolean allowNegativeStock) {
        if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        BigDecimal delta;
        switch (movementType) {
            case AppConstants.MOVEMENT_OPENING:
            case AppConstants.MOVEMENT_PURCHASE:
            case AppConstants.MOVEMENT_SALES_RETURN:
                delta = quantity;
                break;
            case AppConstants.MOVEMENT_SALE:
            case AppConstants.MOVEMENT_PURCHASE_RETURN:
            case AppConstants.MOVEMENT_DAMAGE:
            case AppConstants.MOVEMENT_EXPIRY:
                delta = quantity.negate();
                break;
            case AppConstants.MOVEMENT_ADJUSTMENT:
                delta = quantity;
                break;
            default:
                throw new IllegalArgumentException("Unsupported movement type: " + movementType);
        }
        BigDecimal result = currentStock.add(delta);
        if (!allowNegativeStock && result.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Insufficient stock. Negative inventory is disabled.");
        }
        return result;
    }

    /**
     * Computes total inventory valuation in minor units using purchase prices.
     */
    public static long computeTotalValuationMinor(@NonNull List<ProductEntity> products) {
        long totalMinor = 0L;
        for (ProductEntity p : products) {
            if (p.isActive() && p.isTrackInventory() && p.getCurrentStock().compareTo(BigDecimal.ZERO) > 0) {
                totalMinor += MoneyUtils.multiplyPriceByQuantity(p.getPurchasePriceMinor(), p.getCurrentStock());
            }
        }
        return totalMinor;
    }

    @NonNull
    public LiveData<Resource<StockMovementEntity>> adjustStock(
            @NonNull String businessId,
            @NonNull String productId,
            @NonNull String movementType,
            @NonNull BigDecimal quantity,
            boolean isDeduction,
            @Nullable String referenceType,
            @Nullable String referenceId,
            @Nullable String notes,
            boolean allowNegativeStock) {

        MutableLiveData<Resource<StockMovementEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            if (referenceType != null && referenceId != null) {
                int existing = stockMovementDao.countByReference(businessId, referenceType, referenceId, movementType);
                if (existing > 0) {
                    result.postValue(Resource.error(
                            new AppError(AppError.ErrorType.CONFLICT, "Stock movement already processed for this reference."), null));
                    return;
                }
            }

            ProductEntity product = productDao.getProductByIdSync(businessId, productId);
            if (product == null) {
                result.postValue(Resource.error(new AppError(AppError.ErrorType.NOT_FOUND, "Product not found."), null));
                return;
            }

            BigDecimal previous = product.getCurrentStock();
            BigDecimal effectiveDelta = isDeduction ? quantity.negate() : quantity;
            BigDecimal next = previous.add(effectiveDelta);
            if (!allowNegativeStock && next.compareTo(BigDecimal.ZERO) < 0) {
                result.postValue(Resource.error(AppError.validation("Insufficient stock. Available: " + previous.toPlainString()), null));
                return;
            }

            long now = System.currentTimeMillis();
            String uid = firebaseAuth.getCurrentUser() != null ? firebaseAuth.getCurrentUser().getUid() : "local";
            String movementId = UUID.randomUUID().toString();

            StockMovementEntity movement = new StockMovementEntity(
                    movementId, businessId, productId, product.getProductName(),
                    movementType, quantity, previous, next,
                    referenceType, referenceId, notes, uid, now
            );

            database.runInTransaction(() -> {
                product.setCurrentStock(next);
                product.setUpdatedAt(now);
                productDao.upsert(product);
                stockMovementDao.insert(movement);
            });

            if (networkMonitor.checkCurrentConnectivity()) {
                commitFirestoreTransaction(businessId, productId, movement, effectiveDelta, allowNegativeStock, result);
            } else {
                enqueueMovementSync(businessId, movement);
                result.postValue(Resource.offlineCached(movement));
            }
        });

        return result;
    }

    private void commitFirestoreTransaction(
            @NonNull String businessId,
            @NonNull String productId,
            @NonNull StockMovementEntity movement,
            @NonNull BigDecimal effectiveDelta,
            boolean allowNegativeStock,
            @NonNull MutableLiveData<Resource<StockMovementEntity>> result) {

        DocumentReference productRef = firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_PRODUCTS)
                .document(productId);
        DocumentReference movementRef = firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_STOCK_MOVEMENTS)
                .document(movement.getMovementId());

        StockMovementDto dto = toDto(movement);

        firestore.runTransaction(transaction -> {
            DocumentSnapshot snap = transaction.get(productRef);
            String serverStockStr = snap.getString("currentStock");
            BigDecimal serverStock = serverStockStr != null ? new BigDecimal(serverStockStr) : BigDecimal.ZERO;
            BigDecimal updatedStock = serverStock.add(effectiveDelta);
            if (!allowNegativeStock && updatedStock.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalStateException("Server stock insufficient: " + serverStock.toPlainString());
            }
            transaction.update(productRef,
                    "currentStock", updatedStock.toPlainString(),
                    "updatedAt", movement.getCreatedAt());
            transaction.set(movementRef, dto);
            return null;
        }).addOnSuccessListener(unused -> result.postValue(Resource.success(movement)))
          .addOnFailureListener(e -> {
              enqueueMovementSync(businessId, movement);
              result.postValue(Resource.offlineCached(movement));
          });
    }

    private void enqueueMovementSync(@NonNull String businessId, @NonNull StockMovementEntity movement) {
        SyncQueueEntity q = new SyncQueueEntity(
                businessId,
                "STOCK_MOVEMENT",
                movement.getMovementId(),
                AppConstants.OP_CREATE,
                gson.toJson(toDto(movement)),
                "MOV_" + movement.getMovementId(),
                System.currentTimeMillis(),
                0,
                AppConstants.SYNC_PENDING,
                null
        );
        syncQueueDao.enqueue(q);
    }

    @NonNull
    private StockMovementDto toDto(@NonNull StockMovementEntity e) {
        StockMovementDto dto = new StockMovementDto();
        dto.setMovementId(e.getMovementId());
        dto.setBusinessId(e.getBusinessId());
        dto.setProductId(e.getProductId());
        dto.setProductNameSnapshot(e.getProductNameSnapshot());
        dto.setMovementType(e.getMovementType());
        dto.setQuantity(e.getQuantity().toPlainString());
        dto.setPreviousStock(e.getPreviousStock().toPlainString());
        dto.setNewStock(e.getNewStock().toPlainString());
        dto.setReferenceType(e.getReferenceType());
        dto.setReferenceId(e.getReferenceId());
        dto.setNotes(e.getNotes());
        dto.setCreatedBy(e.getCreatedBy());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }
}
