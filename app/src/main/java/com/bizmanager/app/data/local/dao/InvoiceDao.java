package com.bizmanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.bizmanager.app.data.local.entity.InvoiceEntity;

import java.util.List;

@Dao
public interface InvoiceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(InvoiceEntity invoice);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<InvoiceEntity> invoices);

    @Query("SELECT * FROM invoices WHERE businessId = :businessId ORDER BY invoiceDate DESC")
    LiveData<List<InvoiceEntity>> observeInvoices(String businessId);

    @Query("SELECT * FROM invoices WHERE businessId = :businessId AND invoiceId = :invoiceId LIMIT 1")
    LiveData<InvoiceEntity> observeInvoiceById(String businessId, String invoiceId);

    @Query("SELECT * FROM invoices WHERE businessId = :businessId AND invoiceId = :invoiceId LIMIT 1")
    InvoiceEntity getInvoiceByIdSync(String businessId, String invoiceId);

    @Query("SELECT * FROM invoices WHERE businessId = :businessId AND customerId = :customerId AND balanceDueMinor > 0 AND paymentStatus != 'CANCELLED' ORDER BY invoiceDate ASC")
    List<InvoiceEntity> getOpenInvoicesForCustomerSync(String businessId, String customerId);

    @Query("SELECT * FROM invoices WHERE businessId = :businessId AND paymentStatus != 'CANCELLED' AND invoiceDate BETWEEN :startMs AND :endMs ORDER BY invoiceDate DESC")
    List<InvoiceEntity> getActiveInvoicesInRangeSync(String businessId, long startMs, long endMs);

    @Query("UPDATE invoices SET pdfLocalPath = :pdfPath, updatedAt = :updatedAt WHERE businessId = :businessId AND invoiceId = :invoiceId")
    void updatePdfPath(String businessId, String invoiceId, String pdfPath, long updatedAt);
}
