package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.PaymentEntity;

import java.util.List;

@Dao
public interface PaymentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(PaymentEntity payment);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<PaymentEntity> payments);

    @Query("SELECT * FROM payments WHERE businessId = :businessId ORDER BY paymentDate DESC")
    List<PaymentEntity> getAllPaymentsSync(String businessId);

    @Query("SELECT * FROM payments WHERE businessId = :businessId ORDER BY paymentDate DESC")
    LiveData<List<PaymentEntity>> observePayments(String businessId);
}
