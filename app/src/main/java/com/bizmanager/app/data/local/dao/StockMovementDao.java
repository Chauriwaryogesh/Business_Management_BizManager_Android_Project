package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.StockMovementEntity;

import java.util.List;

@Dao
public interface StockMovementDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(StockMovementEntity movement);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<StockMovementEntity> movements);

    @Query("SELECT * FROM stock_movements WHERE businessId = :businessId ORDER BY createdAt DESC LIMIT 200")
    LiveData<List<StockMovementEntity>> observeMovements(String businessId);

    @Query("SELECT * FROM stock_movements WHERE businessId = :businessId AND productId = :productId ORDER BY createdAt DESC")
    LiveData<List<StockMovementEntity>> observeProductMovements(String businessId, String productId);

    @Query("SELECT COUNT(*) FROM stock_movements WHERE businessId = :businessId AND referenceType = :refType AND referenceId = :refId AND movementType = :movementType")
    int countByReference(String businessId, String refType, String refId, String movementType);
}
