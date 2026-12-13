package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.ProductEntity;

import java.util.List;

@Dao
public interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(ProductEntity product);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<ProductEntity> products);

    @Query("SELECT * FROM products WHERE businessId = :businessId AND isActive = 1 ORDER BY productName ASC")
    LiveData<List<ProductEntity>> observeActiveProducts(String businessId);

    @Query("SELECT * FROM products WHERE businessId = :businessId AND isActive = 1 ORDER BY productName ASC")
    List<ProductEntity> getActiveProductsSync(String businessId);

    @Query("SELECT * FROM products WHERE businessId = :businessId AND productId = :productId LIMIT 1")
    ProductEntity getProductByIdSync(String businessId, String productId);

    @Query("SELECT * FROM products WHERE businessId = :businessId AND barcode = :barcode AND isActive = 1 LIMIT 1")
    ProductEntity findByBarcodeSync(String businessId, String barcode);

    @Query("SELECT COUNT(*) FROM products WHERE businessId = :businessId AND UPPER(sku) = UPPER(:sku) AND productId != :excludeProductId AND isActive = 1")
    int countDuplicateSku(String businessId, String sku, String excludeProductId);

    @Query("SELECT COUNT(*) FROM products WHERE businessId = :businessId AND barcode = :barcode AND productId != :excludeProductId AND isActive = 1")
    int countDuplicateBarcode(String businessId, String barcode, String excludeProductId);

    @Query("UPDATE products SET isActive = 0, updatedAt = :updatedAt WHERE businessId = :businessId AND productId = :productId")
    void archiveProduct(String businessId, String productId, long updatedAt);
}
