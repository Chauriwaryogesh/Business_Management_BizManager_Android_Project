package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.SupplierEntity;

import java.util.List;

@Dao
public interface SupplierDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(SupplierEntity supplier);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<SupplierEntity> suppliers);

    @Query("SELECT * FROM suppliers WHERE businessId = :businessId AND isActive = 1 ORDER BY supplierName ASC")
    LiveData<List<SupplierEntity>> observeActiveSuppliers(String businessId);

    @Query("SELECT * FROM suppliers WHERE businessId = :businessId AND isActive = 1 ORDER BY supplierName ASC")
    List<SupplierEntity> getActiveSuppliersSync(String businessId);

    @Query("SELECT * FROM suppliers WHERE businessId = :businessId AND supplierId = :supplierId LIMIT 1")
    LiveData<SupplierEntity> observeSupplierById(String businessId, String supplierId);

    @Query("SELECT * FROM suppliers WHERE businessId = :businessId AND isActive = 1 ORDER BY supplierName ASC")
    List<SupplierEntity> getActiveSuppliersSync(String businessId);

    @Query("SELECT * FROM suppliers WHERE businessId = :businessId AND supplierId = :supplierId LIMIT 1")
    SupplierEntity getSupplierByIdSync(String businessId, String supplierId);

    @Query("UPDATE suppliers SET isActive = 0, updatedAt = :updatedAt WHERE businessId = :businessId AND supplierId = :supplierId")
    void archiveSupplier(String businessId, String supplierId, long updatedAt);
}
