package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.CustomerEntity;

import java.util.List;

@Dao
public interface CustomerDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(CustomerEntity customer);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<CustomerEntity> customers);

    @Query("SELECT * FROM customers WHERE businessId = :businessId AND isActive = 1 ORDER BY customerName ASC")
    LiveData<List<CustomerEntity>> observeActiveCustomers(String businessId);

    @Query("SELECT * FROM customers WHERE businessId = :businessId AND isActive = 1 ORDER BY customerName ASC")
    List<CustomerEntity> getActiveCustomersSync(String businessId);

    @Query("SELECT * FROM customers WHERE businessId = :businessId AND customerId = :customerId LIMIT 1")
    LiveData<CustomerEntity> observeCustomerById(String businessId, String customerId);

    @Query("SELECT * FROM customers WHERE businessId = :businessId AND isActive = 1 ORDER BY customerName ASC")
    List<CustomerEntity> getActiveCustomersSync(String businessId);

    @Query("SELECT * FROM customers WHERE businessId = :businessId AND customerId = :customerId LIMIT 1")
    CustomerEntity getCustomerByIdSync(String businessId, String customerId);

    @Query("UPDATE customers SET isActive = 0, updatedAt = :updatedAt WHERE businessId = :businessId AND customerId = :customerId")
    void archiveCustomer(String businessId, String customerId, long updatedAt);
}
