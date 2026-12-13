package com.bizmanager.app.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.bizmanager.app.data.local.dao.CategoryDao;
import com.bizmanager.app.data.local.dao.ProductDao;
import com.bizmanager.app.data.local.dao.StockMovementDao;
import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.entity.CategoryEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.StockMovementEntity;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.data.remote.dto.CategoryDto;
import com.bizmanager.app.data.remote.dto.ProductDto;
import com.bizmanager.app.domain.validation.ProductValidator;
import com.bizmanager.app.utils.AppError;
import com.bizmanager.app.utils.AppExecutors;
import com.bizmanager.app.utils.NetworkMonitor;
import com.bizmanager.app.utils.Resource;
import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.csv.CsvProductParser;
import com.google.firebase.auth.FirebaseAuth;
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
 * Offline-first repository for Product and Category CRUD, duplicate SKU/barcode checks,
 * and CSV bulk import.
 */
@Singleton
public class ProductRepository {

    private final FirebaseFirestore firestore;
    private final FirebaseAuth firebaseAuth;
    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final StockMovementDao stockMovementDao;
    private final SyncQueueDao syncQueueDao;
    private final NetworkMonitor networkMonitor;
    private final Gson gson;
    private final AppExecutors executors;

    @Inject
    public ProductRepository(
            @NonNull FirebaseFirestore firestore,
            @NonNull FirebaseAuth firebaseAuth,
            @NonNull ProductDao productDao,
            @NonNull CategoryDao categoryDao,
            @NonNull StockMovementDao stockMovementDao,
            @NonNull SyncQueueDao syncQueueDao,
            @NonNull NetworkMonitor networkMonitor,
            @NonNull Gson gson,
            @NonNull AppExecutors executors) {
        this.firestore = firestore;
        this.firebaseAuth = firebaseAuth;
        this.productDao = productDao;
        this.categoryDao = categoryDao;
        this.stockMovementDao = stockMovementDao;
        this.syncQueueDao = syncQueueDao;
        this.networkMonitor = networkMonitor;
        this.gson = gson;
        this.executors = executors;
    }

    @NonNull
    public LiveData<List<ProductEntity>> observeProducts(@NonNull String businessId) {
        return productDao.observeActiveProducts(businessId);
    }

    @NonNull
    public LiveData<List<CategoryEntity>> observeCategories(@NonNull String businessId) {
        return categoryDao.observeActiveCategories(businessId);
    }

    public void refreshProducts(@NonNull String businessId) {
        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_PRODUCTS)
                .whereEqualTo("isActive", true)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<ProductEntity> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        ProductDto dto = doc.toObject(ProductDto.class);
                        if (dto != null) {
                            list.add(toProductEntity(dto));
                        }
                    }
                    executors.diskIO().execute(() -> productDao.upsertAll(list));
                });
    }

    public void refreshCategories(@NonNull String businessId) {
        firestore.collection(AppConstants.COL_BUSINESSES)
                .document(businessId)
                .collection(AppConstants.SUB_CATEGORIES)
                .whereEqualTo("isActive", true)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<CategoryEntity> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        CategoryDto dto = doc.toObject(CategoryDto.class);
                        if (dto != null) {
                            list.add(toCategoryEntity(dto));
                        }
                    }
                    executors.diskIO().execute(() -> categoryDao.upsertAll(list));
                });
    }

    @NonNull
    public LiveData<Resource<ProductEntity>> findByBarcode(@NonNull String businessId, @NonNull String barcode) {
        MutableLiveData<Resource<ProductEntity>> result = new MutableLiveData<>();
        executors.diskIO().execute(() -> {
            ProductEntity found = productDao.findByBarcodeSync(businessId, barcode.trim());
            if (found != null) {
                result.postValue(Resource.success(found));
            } else {
                result.postValue(Resource.error(new AppError(AppError.ErrorType.NOT_FOUND, "No product found for barcode " + barcode), null));
            }
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<ProductEntity>> saveProduct(@NonNull ProductEntity product, boolean isNew) {
        MutableLiveData<Resource<ProductEntity>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        String validationError = ProductValidator.validate(
                product.getProductName(),
                product.getSku(),
                product.getUnit(),
                product.getPurchasePriceMinor(),
                product.getSellingPriceMinor(),
                product.getTaxRate(),
                product.getCurrentStock(),
                product.getMinimumStock()
        );
        if (validationError != null) {
            result.setValue(Resource.error(AppError.validation(validationError), null));
            return result;
        }

        executors.diskIO().execute(() -> {
            String businessId = product.getBusinessId();
            if (product.getSku() != null && !product.getSku().trim().isEmpty()) {
                int dupSku = productDao.countDuplicateSku(businessId, product.getSku().trim(), product.getProductId());
                if (dupSku > 0) {
                    result.postValue(Resource.error(AppError.validation("Duplicate SKU already exists in this business."), null));
                    return;
                }
            }
            if (product.getBarcode() != null && !product.getBarcode().trim().isEmpty()) {
                int dupBarcode = productDao.countDuplicateBarcode(businessId, product.getBarcode().trim(), product.getProductId());
                if (dupBarcode > 0) {
                    result.postValue(Resource.error(AppError.validation("Duplicate barcode already exists in this business."), null));
                    return;
                }
            }

            productDao.upsert(product);

            if (isNew && product.isTrackInventory() && product.getOpeningStock().compareTo(BigDecimal.ZERO) > 0) {
                String uid = firebaseAuth.getCurrentUser() != null ? firebaseAuth.getCurrentUser().getUid() : "local";
                StockMovementEntity opening = new StockMovementEntity(
                        UUID.randomUUID().toString(),
                        businessId,
                        product.getProductId(),
                        product.getProductName(),
                        AppConstants.MOVEMENT_OPENING,
                        product.getOpeningStock(),
                        BigDecimal.ZERO,
                        product.getOpeningStock(),
                        "PRODUCT_OPENING",
                        product.getProductId(),
                        "Opening stock",
                        uid,
                        System.currentTimeMillis()
                );
                stockMovementDao.insert(opening);
            }

            ProductDto dto = toProductDto(product);
            if (networkMonitor.checkCurrentConnectivity()) {
                firestore.collection(AppConstants.COL_BUSINESSES)
                        .document(businessId)
                        .collection(AppConstants.SUB_PRODUCTS)
                        .document(product.getProductId())
                        .set(dto)
                        .addOnSuccessListener(unused -> result.postValue(Resource.success(product)))
                        .addOnFailureListener(e -> {
                            enqueueSync(businessId, "PRODUCT", product.getProductId(),
                                    isNew ? AppConstants.OP_CREATE : AppConstants.OP_UPDATE, dto);
                            result.postValue(Resource.offlineCached(product));
                        });
            } else {
                enqueueSync(businessId, "PRODUCT", product.getProductId(),
                        isNew ? AppConstants.OP_CREATE : AppConstants.OP_UPDATE, dto);
                result.postValue(Resource.offlineCached(product));
            }
        });

        return result;
    }

    @NonNull
    public LiveData<Resource<Void>> archiveProduct(@NonNull String businessId, @NonNull String productId) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        long now = System.currentTimeMillis();
        executors.diskIO().execute(() -> {
            productDao.archiveProduct(businessId, productId, now);
            firestore.collection(AppConstants.COL_BUSINESSES)
                    .document(businessId)
                    .collection(AppConstants.SUB_PRODUCTS)
                    .document(productId)
                    .update("isActive", false, "updatedAt", now)
                    .addOnSuccessListener(unused -> result.postValue(Resource.success(null)))
                    .addOnFailureListener(e -> result.postValue(Resource.offlineCached(null)));
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<CategoryEntity>> saveCategory(
            @NonNull String businessId,
            @NonNull String categoryName,
            @Nullable String description) {
        MutableLiveData<Resource<CategoryEntity>> result = new MutableLiveData<>();
        if (categoryName.trim().isEmpty()) {
            result.setValue(Resource.error(AppError.validation("Category name is required."), null));
            return result;
        }
        long now = System.currentTimeMillis();
        String id = UUID.randomUUID().toString();
        CategoryEntity entity = new CategoryEntity(id, businessId, categoryName.trim(), description, true, now, now);
        CategoryDto dto = new CategoryDto();
        dto.setCategoryId(id);
        dto.setBusinessId(businessId);
        dto.setCategoryName(entity.getCategoryName());
        dto.setDescription(description);
        dto.setActive(true);
        dto.setCreatedAt(now);
        dto.setUpdatedAt(now);

        executors.diskIO().execute(() -> {
            categoryDao.upsert(entity);
            firestore.collection(AppConstants.COL_BUSINESSES)
                    .document(businessId)
                    .collection(AppConstants.SUB_CATEGORIES)
                    .document(id)
                    .set(dto)
                    .addOnSuccessListener(unused -> result.postValue(Resource.success(entity)))
                    .addOnFailureListener(e -> {
                        enqueueSync(businessId, "CATEGORY", id, AppConstants.OP_CREATE, dto);
                        result.postValue(Resource.offlineCached(entity));
                    });
        });
        return result;
    }

    @NonNull
    public LiveData<Resource<Integer>> importCsvRows(
            @NonNull String businessId,
            @NonNull List<CsvProductParser.CsvImportRow> validRows) {
        MutableLiveData<Resource<Integer>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(0));
        executors.diskIO().execute(() -> {
            int imported = 0;
            long now = System.currentTimeMillis();
            for (CsvProductParser.CsvImportRow row : validRows) {
                if (!row.isValid()) {
                    continue;
                }
                if (!row.sku.isEmpty() && productDao.countDuplicateSku(businessId, row.sku, "") > 0) {
                    continue;
                }
                if (!row.barcode.isEmpty() && productDao.countDuplicateBarcode(businessId, row.barcode, "") > 0) {
                    continue;
                }
                String id = UUID.randomUUID().toString();
                ProductEntity entity = new ProductEntity(
                        id, businessId, row.productName,
                        row.sku.isEmpty() ? null : row.sku,
                        row.barcode.isEmpty() ? null : row.barcode,
                        null, null,
                        row.brand.isEmpty() ? null : row.brand,
                        row.unit,
                        row.purchasePriceMinor, row.sellingPriceMinor,
                        row.taxRate,
                        row.hsnSacCode.isEmpty() ? null : row.hsnSacCode,
                        row.openingStock, row.openingStock, row.minimumStock,
                        BigDecimal.ZERO, null, true, true, now, now
                );
                productDao.upsert(entity);
                enqueueSync(businessId, "PRODUCT", id, AppConstants.OP_CREATE, toProductDto(entity));
                imported++;
            }
            result.postValue(Resource.success(imported));
        });
        return result;
    }

    private void enqueueSync(
            @NonNull String businessId,
            @NonNull String entityType,
            @NonNull String entityId,
            @NonNull String opType,
            @NonNull Object payloadObj) {
        SyncQueueEntity queueItem = new SyncQueueEntity(
                businessId,
                entityType,
                entityId,
                opType,
                gson.toJson(payloadObj),
                entityType + "_" + entityId + "_" + opType + "_" + System.currentTimeMillis(),
                System.currentTimeMillis(),
                0,
                AppConstants.SYNC_PENDING,
                null
        );
        syncQueueDao.enqueue(queueItem);
    }

    @NonNull
    private ProductEntity toProductEntity(@NonNull ProductDto dto) {
        return new ProductEntity(
                dto.getProductId(),
                dto.getBusinessId(),
                dto.getProductName(),
                dto.getSku(),
                dto.getBarcode(),
                dto.getCategoryId(),
                dto.getDescription(),
                dto.getBrand(),
                dto.getUnit() != null ? dto.getUnit() : "pcs",
                dto.getPurchasePriceMinor(),
                dto.getSellingPriceMinor(),
                dto.getTaxRate() != null ? new BigDecimal(dto.getTaxRate()) : BigDecimal.ZERO,
                dto.getHsnSacCode(),
                dto.getOpeningStock() != null ? new BigDecimal(dto.getOpeningStock()) : BigDecimal.ZERO,
                dto.getCurrentStock() != null ? new BigDecimal(dto.getCurrentStock()) : BigDecimal.ZERO,
                dto.getMinimumStock() != null ? new BigDecimal(dto.getMinimumStock()) : BigDecimal.ZERO,
                dto.getReorderQuantity() != null ? new BigDecimal(dto.getReorderQuantity()) : BigDecimal.ZERO,
                dto.getImageUrl(),
                dto.isTrackInventory(),
                dto.isActive(),
                dto.getCreatedAt(),
                dto.getUpdatedAt()
        );
    }

    @NonNull
    private ProductDto toProductDto(@NonNull ProductEntity entity) {
        ProductDto dto = new ProductDto();
        dto.setProductId(entity.getProductId());
        dto.setBusinessId(entity.getBusinessId());
        dto.setProductName(entity.getProductName());
        dto.setSku(entity.getSku());
        dto.setBarcode(entity.getBarcode());
        dto.setCategoryId(entity.getCategoryId());
        dto.setDescription(entity.getDescription());
        dto.setBrand(entity.getBrand());
        dto.setUnit(entity.getUnit());
        dto.setPurchasePriceMinor(entity.getPurchasePriceMinor());
        dto.setSellingPriceMinor(entity.getSellingPriceMinor());
        dto.setTaxRate(entity.getTaxRate().toPlainString());
        dto.setHsnSacCode(entity.getHsnSacCode());
        dto.setOpeningStock(entity.getOpeningStock().toPlainString());
        dto.setCurrentStock(entity.getCurrentStock().toPlainString());
        dto.setMinimumStock(entity.getMinimumStock().toPlainString());
        dto.setReorderQuantity(entity.getReorderQuantity().toPlainString());
        dto.setImageUrl(entity.getImageUrl());
        dto.setTrackInventory(entity.isTrackInventory());
        dto.setActive(entity.isActive());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    @NonNull
    private CategoryEntity toCategoryEntity(@NonNull CategoryDto dto) {
        return new CategoryEntity(
                dto.getCategoryId(),
                dto.getBusinessId(),
                dto.getCategoryName(),
                dto.getDescription(),
                dto.isActive(),
                dto.getCreatedAt(),
                dto.getUpdatedAt()
        );
    }
}
