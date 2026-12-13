package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.InvoiceItemEntity;

import java.util.List;

@Dao
public interface InvoiceItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<InvoiceItemEntity> items);

    @Query("SELECT * FROM invoice_items WHERE businessId = :businessId AND invoiceId = :invoiceId")
    LiveData<List<InvoiceItemEntity>> observeItemsForInvoice(String businessId, String invoiceId);

    @Query("SELECT * FROM invoice_items WHERE businessId = :businessId AND invoiceId = :invoiceId")
    List<InvoiceItemEntity> getItemsForInvoiceSync(String businessId, String invoiceId);
}
