package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.PurchaseEntity;

import java.util.List;

@Dao
public interface PurchaseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(PurchaseEntity purchase);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<PurchaseEntity> purchases);

    @Query("SELECT * FROM purchases WHERE businessId = :businessId ORDER BY purchaseDate DESC")
    LiveData<List<PurchaseEntity>> observePurchases(String businessId);

    @Query("SELECT * FROM purchases WHERE businessId = :businessId AND purchaseId = :purchaseId LIMIT 1")
    LiveData<PurchaseEntity> observePurchaseById(String businessId, String purchaseId);

    @Query("SELECT * FROM purchases WHERE businessId = :businessId AND purchaseId = :purchaseId LIMIT 1")
    PurchaseEntity getPurchaseByIdSync(String businessId, String purchaseId);

    @Query("SELECT * FROM purchases WHERE businessId = :businessId AND supplierId = :supplierId AND balanceDueMinor > 0 AND paymentStatus != 'RETURNED' ORDER BY purchaseDate ASC")
    List<PurchaseEntity> getOpenPurchasesForSupplierSync(String businessId, String supplierId);

    @Query("SELECT * FROM purchases WHERE businessId = :businessId AND paymentStatus != 'RETURNED' AND purchaseDate BETWEEN :startMs AND :endMs ORDER BY purchaseDate DESC")
    List<PurchaseEntity> getActivePurchasesInRangeSync(String businessId, long startMs, long endMs);

    @Query("SELECT COUNT(*) FROM purchases WHERE businessId = :businessId")
    int countPurchasesSync(String businessId);
}
