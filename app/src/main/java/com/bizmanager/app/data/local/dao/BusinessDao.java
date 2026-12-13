package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.BusinessEntity;

import java.util.List;

/**
 * Data Access Object for BusinessEntity.
 */
@Dao
public interface BusinessDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(BusinessEntity business);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<BusinessEntity> businesses);

    @Query("SELECT * FROM businesses WHERE isActive = 1 ORDER BY businessName ASC")
    LiveData<List<BusinessEntity>> observeActiveBusinesses();

    @Query("SELECT * FROM businesses WHERE businessId = :businessId LIMIT 1")
    LiveData<BusinessEntity> observeBusinessById(String businessId);

    @Query("SELECT * FROM businesses WHERE businessId = :businessId LIMIT 1")
    BusinessEntity getBusinessByIdSync(String businessId);

    @Query("DELETE FROM businesses")
    void clearAll();
}
