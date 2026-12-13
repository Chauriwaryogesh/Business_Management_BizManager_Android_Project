package com.bizmanager.app.domain.model;

import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.CategoryEntity;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.ExpenseEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.PaymentEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.PurchaseEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;

import java.util.List;

/**
 * Portable JSON backup snapshot for a single business tenant.
 */
public class BackupPayload {

    public static final int CURRENT_SCHEMA_VERSION = 1;

    public int schemaVersion = CURRENT_SCHEMA_VERSION;
    public String businessId;
    public long exportedAt;
    public BusinessEntity business;
    public List<CategoryEntity> categories;
    public List<ProductEntity> products;
    public List<CustomerEntity> customers;
    public List<SupplierEntity> suppliers;
    public List<InvoiceEntity> invoices;
    public List<PurchaseEntity> purchases;
    public List<PaymentEntity> payments;
    public List<ExpenseEntity> expenses;
}
