package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.PurchaseItemEntity;

import java.util.List;

@Dao
public interface PurchaseItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<PurchaseItemEntity> items);

    @Query("SELECT * FROM purchase_items WHERE businessId = :businessId AND purchaseId = :purchaseId")
    LiveData<List<PurchaseItemEntity>> observeItemsForPurchase(String businessId, String purchaseId);

    @Query("SELECT * FROM purchase_items WHERE businessId = :businessId AND purchaseId = :purchaseId")
    List<PurchaseItemEntity> getItemsForPurchaseSync(String businessId, String purchaseId);
}
