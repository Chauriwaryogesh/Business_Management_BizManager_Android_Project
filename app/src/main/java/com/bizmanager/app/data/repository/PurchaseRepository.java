package com.bizmanager.app.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.BusinessDao;
import com.bizmanager.app.data.local.dao.LedgerEntryDao;
import com.bizmanager.app.data.local.dao.ProductDao;
import com.bizmanager.app.data.local.dao.PurchaseDao;
import com.bizmanager.app.data.local.dao.PurchaseItemDao;
import com.bizmanager.app.data.local.dao.StockMovementDao;
import com.bizmanager.app.data.local.dao.SupplierDao;
import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.database.BizManagerDatabase;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.LedgerEntryEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.PurchaseEntity;
import com.bizmanager.app.data.local.entity.PurchaseItemEntity;
import com.bizmanager.app.data.local.entity.StockMovementEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.data.remote.dto.PurchaseDto;
import com.bizmanager.app.data.remote.dto.PurchaseItemDto;
import com.bizmanager.app.domain.billing.GstCalculator;
import com.bizmanager.app.utils.AppError;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.NetworkMonitor;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Offline-first transactional repository for supplier purchases, stock inward movements,
 * supplier payable ledger updates, and purchase returns.
 */
@Singleton
public class PurchaseRepository {

    public static final class DraftPurchaseLine {
        @NonNull public final ProductEntity product;
        @NonNull public final BigDecimal quantity;
        public final long unitCostMinor;

        public DraftPurchaseLine(
                @NonNull ProductEntity product,
                @NonNull BigDecimal quantity,
                long unitCostMinor) {
            this.product = product;
            this.quantity = quantity;
            this.unitCostMinor = unitCostMinor;
        }
    }

    private final BizManagerDatabase database;
    private final FirebaseFirestore firestore;
    private final PurchaseDao purchaseDao;
    private final PurchaseItemDao purchaseItemDao;
    private final BusinessDao businessDao;
    private final ProductDao productDao;
    private final StockMovementDao stockMovementDao;
    private final SupplierDao supplierDao;
    private final LedgerEntryDao ledgerEntryDao;
    private final SyncQueueDao syncQueueDao;
    private final NetworkMonitor networkMonitor;
    private final Gson gson;
    private final AppExecutors executors;

    @Inject
    public PurchaseRepository(
            @NonNull BizManagerDatabase database,
            @NonNull FirebaseFirestore firestore,
            @NonNull PurchaseDao purchaseDao,
            @NonNull PurchaseItemDao purchaseItemDao,
            @NonNull BusinessDao businessDao,
            @NonNull ProductDao productDao,
            @NonNull StockMovementDao stockMovementDao,
            @NonNull SupplierDao supplierDao,
            @NonNull LedgerEntryDao ledgerEntryDao,
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull NetworkMonitor networkMonitor,
            @NonNull Gson gson,
            @NonNull AppExecutors executors) {
        this.database = database;
        this.firestore = firestore;
        this.purchaseDao = purchaseDao;
        this.purchaseItemDao = purchaseItemDao;
        this.businessDao = businessDao;
        this.productDao = productDao;
        this.stockMovementDao = stockMovementDao;
        this.supplierDao = supplierDao;
        this.ledgerEntryDao = ledgerEntryDao;
        this.syncQueueDao = syncQueueDao;
        this.networkMonitor = networkMonitor;
        this.gson = gson;
        this.executors = executors;
    }

    @NonNull
    public LiveData<List<PurchaseEntity>> observePurchases(@NonNull String businessId) {
        return purchaseDao.observePurchases(businessId);
    }

    @NonNull
    public LiveData<PurchaseEntity> observePurchase(@NonNull String businessId, @NonNull String purchaseId) {
        return purchaseDao.observePurchaseById(businessId, purchaseId);
    }

    @NonNull
    public LiveData<List<PurchaseItemEntity>> observePurchaseItems(@NonNull String businessId, @NonNull String purchaseId) {
        return purchaseItemDao.observeItemsForPurchase(businessId, purchaseId);
    }

    public void refreshPurchases(@NonNull String businessId) {
        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_PURCHASES)
                .get()
                .addOnSuccessListener(snapshot -> executors.diskIO().execute(() -> {
                    List<PurchaseEntity> purchases = new ArrayList<>();
                    List<PurchaseItemEntity> allItems = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        PurchaseDto dto = doc.toObject(PurchaseDto.class);
                        if (dto != null) {
                            purchases.add(toEntity(dto));
                            if (dto.items != null) {
                                for (PurchaseItemDto itemDto : dto.items) {
                                    allItems.add(toItemEntity(itemDto));
                                }
                            }
                        }
                    }
                    database.runInTransaction(() -> {
                        purchaseDao.upsertAll(purchases);
                        if (!allItems.isEmpty()) {
                            purchaseItemDao.insertAll(allItems);
                        }
                    });
                }));
    }

    @NonNull
    public LiveData<Resource<PurchaseEntity>> createPurchase(
            @NonNull String businessId,
            @NonNull SupplierEntity supplier,
            @Nullable String supplierBillNumber,
            @NonNull List<DraftPurchaseLine> draftLines,
            @NonNull String paymentMode,
            long paidAmountMinor,
            @Nullable String notes,
            @NonNull String userId) {
        MutableLiveData<Resource<PurchaseEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        if (draftLines.isEmpty()) {
            result.setValue(Resource.error(AppError.validation("Add at least one product to record a purchase."), null));
            return result;
        }

        executors.diskIO().execute(() -> {
            try {
                BusinessEntity business = businessDao.getBusinessByIdSync(businessId);
                boolean isInterState = GstCalculator.isInterStateSupply(
                        business != null ? business.getState() : null,
                        business != null ? business.getGstin() : null,
                        null,
                        supplier.getGstin()
                );

                List<GstCalculator.LineTaxResult> taxResults = new ArrayList<>();
                for (DraftPurchaseLine dl : draftLines) {
                    if (dl.quantity.compareTo(BigDecimal.ZERO) <= 0) {
                        result.postValue(Resource.error(AppError.validation("Quantity must be positive."), null));
                        return;
                    }
                    taxResults.add(GstCalculator.calculateLine(
                            dl.quantity,
                            dl.unitCostMinor,
                            0L,
                            dl.product.getTaxRate(),
                            false,
                            isInterState
                    ));
                }

                GstCalculator.InvoiceTaxSummary summary = GstCalculator.summarizeInvoice(taxResults, false);
                if (paidAmountMinor < 0L || paidAmountMinor > summary.grandTotalMinor) {
                    result.postValue(Resource.error(AppError.validation(
                            "Paid amount must be between 0 and the purchase grand total."), null));
                    return;
                }

                long now = System.currentTimeMillis();
                String purchaseId = UUID.randomUUID().toString();
                final PurchaseEntity[] createdHolder = new PurchaseEntity[1];
                final List<PurchaseItemEntity> itemEntities = new ArrayList<>();

                database.runInTransaction(() -> {
                    int count = purchaseDao.countPurchasesSync(businessId) + 1;
                    String purNumber = (supplierBillNumber != null && !supplierBillNumber.trim().isEmpty())
                            ? supplierBillNumber.trim()
                            : "PUR-" + String.format("%04d", count);

                    for (int i = 0; i < draftLines.size(); i++) {
                        DraftPurchaseLine dl = draftLines.get(i);
                        GstCalculator.LineTaxResult tr = taxResults.get(i);
                        ProductEntity prod = productDao.getProductByIdSync(businessId, dl.product.getProductId());
                        if (prod == null) {
                            throw new IllegalStateException("Product not found: " + dl.product.getProductName());
                        }
                        if (prod.isTrackInventory()) {
                            BigDecimal prevStock = prod.getCurrentStock();
                            BigDecimal newStock = prevStock.add(dl.quantity);
                            prod.setCurrentStock(newStock);
                            prod.setPurchasePriceMinor(dl.unitCostMinor);
                            prod.setUpdatedAt(now);
                            productDao.upsert(prod);

                            if (stockMovementDao.countByReference(businessId, "PURCHASE", purchaseId, prod.getProductId()) == 0) {
                                stockMovementDao.insert(new StockMovementEntity(
                                        UUID.randomUUID().toString(),
                                        businessId,
                                        prod.getProductId(),
                                        prod.getProductName(),
                                        AppConstants.MOVEMENT_PURCHASE,
                                        dl.quantity,
                                        prevStock,
                                        newStock,
                                        "PURCHASE",
                                        purchaseId,
                                        "Purchase " + purNumber,
                                        userId,
                                        now
                                ));
                            }
                        }

                        itemEntities.add(new PurchaseItemEntity(
                                UUID.randomUUID().toString(),
                                purchaseId,
                                businessId,
                                prod.getProductId(),
                                prod.getProductName(),
                                prod.getUnit(),
                                dl.quantity,
                                dl.unitCostMinor,
                                tr.taxableAmountMinor,
                                prod.getTaxRate(),
                                tr.cgstMinor,
                                tr.sgstMinor,
                                tr.igstMinor,
                                tr.lineTotalMinor
                        ));
                    }

                    long balanceDue = summary.grandTotalMinor - paidAmountMinor;
                    String status;
                    if (balanceDue == 0L) {
                        status = AppConstants.PURCHASE_STATUS_PAID;
                    } else if (paidAmountMinor > 0L) {
                        status = AppConstants.PURCHASE_STATUS_PARTIAL;
                    } else {
                        status = AppConstants.PURCHASE_STATUS_UNPAID;
                    }

                    PurchaseEntity purchase = new PurchaseEntity(
                            purchaseId,
                            businessId,
                            purNumber,
                            supplier.getSupplierId(),
                            supplier.getSupplierName(),
                            supplier.getGstin(),
                            isInterState,
                            now,
                            summary.subtotalMinor,
                            summary.taxableAmountMinor,
                            summary.cgstMinor,
                            summary.sgstMinor,
                            summary.igstMinor,
                            summary.totalTaxMinor,
                            summary.grandTotalMinor,
                            paidAmountMinor,
                            balanceDue,
                            status,
                            paymentMode,
                            notes,
                            userId,
                            now,
                            now
                    );
                    purchaseDao.upsert(purchase);
                    purchaseItemDao.insertAll(itemEntities);
                    createdHolder[0] = purchase;

                    SupplierEntity txSup = supplierDao.getSupplierByIdSync(businessId, supplier.getSupplierId());
                    if (txSup != null) {
                        long newPurchases = txSup.getTotalPurchasesMinor() + summary.grandTotalMinor;
                        long newPaid = txSup.getTotalPaidMinor() + paidAmountMinor;
                        long balanceAfterPurchase = SupplierRepository.computeSupplierBalanceMinor(
                                txSup.getOpeningBalanceMinor(), newPurchases, txSup.getTotalPaidMinor());
                        long finalBalance = SupplierRepository.computeSupplierBalanceMinor(
                                txSup.getOpeningBalanceMinor(), newPurchases, newPaid);

                        txSup.setTotalPurchasesMinor(newPurchases);
                        txSup.setTotalPaidMinor(newPaid);
                        txSup.setCurrentBalanceMinor(finalBalance);
                        txSup.setUpdatedAt(now);
                        supplierDao.upsert(txSup);

                        ledgerEntryDao.insert(new LedgerEntryEntity(
                                UUID.randomUUID().toString(),
                                businessId,
                                AppConstants.PARTY_SUPPLIER,
                                txSup.getSupplierId(),
                                "PURCHASE",
                                purchaseId,
                                "Purchase " + purNumber,
                                summary.grandTotalMinor,
                                0L,
                                balanceAfterPurchase,
                                now
                        ));

                        if (paidAmountMinor > 0L) {
                            ledgerEntryDao.insert(new LedgerEntryEntity(
                                    UUID.randomUUID().toString(),
                                    businessId,
                                    AppConstants.PARTY_SUPPLIER,
                                    txSup.getSupplierId(),
                                    "PAYMENT",
                                    purchaseId,
                                    "Payout (" + paymentMode + ") for " + purNumber,
                                    0L,
                                    paidAmountMinor,
                                    finalBalance,
                                    now + 1L
                            ));
                        }
                    }
                });

                PurchaseEntity created = createdHolder[0];
                PurchaseDto dto = toDto(created, itemEntities);
                if (networkMonitor.checkCurrentConnectivity()) {
                    firestore.collection(AppConstants.COL_BUSINESSES)
                            .document(businessId)
                            .collection(AppConstants.SUB_PURCHASES)
                            .document(created.getPurchaseId())
                            .set(dto)
                            .addOnSuccessListener(unused -> result.postValue(Resource.success(created)))
                            .addOnFailureListener(e -> {
                                enqueueSync(businessId, created.getPurchaseId(), AppConstants.OP_CREATE, dto);
                                result.postValue(Resource.offlineCached(created));
                            });
                } else {
                    enqueueSync(businessId, created.getPurchaseId(), AppConstants.OP_CREATE, dto);
                    result.postValue(Resource.offlineCached(created));
                }
            } catch (Exception e) {
                result.postValue(Resource.error(AppError.validation(
                        e.getMessage() != null ? e.getMessage() : "Could not record purchase."), null));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<PurchaseEntity>> returnPurchase(
            @NonNull String businessId,
            @NonNull String purchaseId,
            @NonNull String userId) {
        MutableLiveData<Resource<PurchaseEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        executors.diskIO().execute(() -> {
            try {
                long now = System.currentTimeMillis();
                final PurchaseEntity[] updatedHolder = new PurchaseEntity[1];
                final List<PurchaseItemEntity> items = purchaseItemDao.getItemsForPurchaseSync(businessId, purchaseId);

                database.runInTransaction(() -> {
                    PurchaseEntity pur = purchaseDao.getPurchaseByIdSync(businessId, purchaseId);
                    if (pur == null) {
                        throw new IllegalStateException("Purchase record not found.");
                    }
                    if (AppConstants.PURCHASE_STATUS_RETURNED.equals(pur.getPaymentStatus())) {
                        throw new IllegalStateException("Purchase is already returned.");
                    }

                    for (PurchaseItemEntity item : items) {
                        ProductEntity prod = productDao.getProductByIdSync(businessId, item.getProductId());
                        if (prod != null && prod.isTrackInventory()) {
                            BigDecimal prev = prod.getCurrentStock();
                            BigDecimal next = prev.subtract(item.getQuantity());
                            if (next.compareTo(BigDecimal.ZERO) < 0) {
                                throw new IllegalStateException("Insufficient stock to return " + prod.getProductName());
                            }
                            prod.setCurrentStock(next);
                            prod.setUpdatedAt(now);
                            productDao.upsert(prod);

                            stockMovementDao.insert(new StockMovementEntity(
                                    UUID.randomUUID().toString(),
                                    businessId,
                                    prod.getProductId(),
                                    prod.getProductName(),
                                    AppConstants.MOVEMENT_PURCHASE_RETURN,
                                    item.getQuantity().negate(),
                                    prev,
                                    next,
                                    "PURCHASE_RETURN",
                                    purchaseId,
                                    "Returned " + pur.getPurchaseNumber(),
                                    userId,
                                    now
                            ));
                        }
                    }

                    SupplierEntity sup = supplierDao.getSupplierByIdSync(businessId, pur.getSupplierId());
                    if (sup != null) {
                        long newPurchases = Math.max(0L, sup.getTotalPurchasesMinor() - pur.getGrandTotalMinor());
                        long newPaid = Math.max(0L, sup.getTotalPaidMinor() - pur.getPaidAmountMinor());
                        long newBalance = SupplierRepository.computeSupplierBalanceMinor(
                                sup.getOpeningBalanceMinor(), newPurchases, newPaid);
                        sup.setTotalPurchasesMinor(newPurchases);
                        sup.setTotalPaidMinor(newPaid);
                        sup.setCurrentBalanceMinor(newBalance);
                        sup.setUpdatedAt(now);
                        supplierDao.upsert(sup);

                        ledgerEntryDao.insert(new LedgerEntryEntity(
                                UUID.randomUUID().toString(),
                                businessId,
                                AppConstants.PARTY_SUPPLIER,
                                sup.getSupplierId(),
                                "PURCHASE_RETURN",
                                purchaseId,
                                "Returned Purchase " + pur.getPurchaseNumber(),
                                0L,
                                pur.getBalanceDueMinor(),
                                newBalance,
                                now
                        ));
                    }

                    pur.setPaymentStatus(AppConstants.PURCHASE_STATUS_RETURNED);
                    pur.setBalanceDueMinor(0L);
                    pur.setUpdatedAt(now);
                    purchaseDao.upsert(pur);
                    updatedHolder[0] = pur;
                });

                PurchaseEntity returned = updatedHolder[0];
                PurchaseDto dto = toDto(returned, items);
                if (networkMonitor.checkCurrentConnectivity()) {
                    firestore.collection(AppConstants.COL_BUSINESSES)
                            .document(businessId)
                            .collection(AppConstants.SUB_PURCHASES)
                            .document(returned.getPurchaseId())
                            .set(dto)
                            .addOnSuccessListener(unused -> result.postValue(Resource.success(returned)))
                            .addOnFailureListener(e -> {
                                enqueueSync(businessId, returned.getPurchaseId(), AppConstants.OP_UPDATE, dto);
                                result.postValue(Resource.offlineCached(returned));
                            });
                } else {
                    enqueueSync(businessId, returned.getPurchaseId(), AppConstants.OP_UPDATE, dto);
                    result.postValue(Resource.offlineCached(returned));
                }
            } catch (Exception e) {
                result.postValue(Resource.error(AppError.validation(
                        e.getMessage() != null ? e.getMessage() : "Could not return purchase."), null));
            }
        });
        return result;
    }

    private void enqueueSync(String businessId, String docId, String op, PurchaseDto dto) {
        long now = System.currentTimeMillis();
        syncQueueDao.enqueue(new SyncQueueEntity(
                businessId,
                AppConstants.SUB_PURCHASES,
                docId,
                op,
                gson.toJson(dto),
                AppConstants.SUB_PURCHASES + "_" + docId + "_" + op + "_" + now,
                now,
                0,
                AppConstants.SYNC_PENDING,
                null
        ));
    }

    private static PurchaseDto toDto(PurchaseEntity e, List<PurchaseItemEntity> items) {
        List<PurchaseItemDto> itemDtos = new ArrayList<>();
        for (PurchaseItemEntity it : items) {
            itemDtos.add(new PurchaseItemDto(
                    it.getItemId(), it.getPurchaseId(), it.getBusinessId(),
                    it.getProductId(), it.getProductNameSnapshot(), it.getUnitSnapshot(),
                    it.getQuantity().toPlainString(), it.getUnitCostMinor(), it.getTaxableAmountMinor(),
                    it.getTaxRate().toPlainString(), it.getCgstMinor(), it.getSgstMinor(),
                    it.getIgstMinor(), it.getTotalAmountMinor()
            ));
        }
        return new PurchaseDto(
                e.getPurchaseId(), e.getBusinessId(), e.getPurchaseNumber(), e.getSupplierId(),
                e.getSupplierNameSnapshot(), e.getSupplierGstinSnapshot(), e.isInterState(),
                e.getPurchaseDate(), e.getSubtotalMinor(), e.getTaxableAmountMinor(),
                e.getCgstMinor(), e.getSgstMinor(), e.getIgstMinor(), e.getTotalTaxMinor(),
                e.getGrandTotalMinor(), e.getPaidAmountMinor(), e.getBalanceDueMinor(),
                e.getPaymentStatus(), e.getPaymentMode(), e.getNotes(), e.getCreatedBy(),
                e.getCreatedAt(), e.getUpdatedAt(), itemDtos
        );
    }

    private static PurchaseEntity toEntity(PurchaseDto d) {
        return new PurchaseEntity(
                d.purchaseId, d.businessId, d.purchaseNumber, d.supplierId,
                d.supplierNameSnapshot, d.supplierGstinSnapshot, d.isInterState,
                d.purchaseDate, d.subtotalMinor, d.taxableAmountMinor,
                d.cgstMinor, d.sgstMinor, d.igstMinor, d.totalTaxMinor,
                d.grandTotalMinor, d.paidAmountMinor, d.balanceDueMinor,
                d.paymentStatus, d.paymentMode, d.notes, d.createdBy,
                d.createdAt, d.updatedAt
        );
    }

    private static PurchaseItemEntity toItemEntity(PurchaseItemDto d) {
        return new PurchaseItemEntity(
                d.itemId, d.purchaseId, d.businessId, d.productId,
                d.productNameSnapshot, d.unitSnapshot,
                new BigDecimal(d.quantity != null ? d.quantity : "1"),
                d.unitCostMinor, d.taxableAmountMinor,
                new BigDecimal(d.taxRate != null ? d.taxRate : "0"),
                d.cgstMinor, d.sgstMinor, d.igstMinor, d.totalAmountMinor
        );
    }
}
