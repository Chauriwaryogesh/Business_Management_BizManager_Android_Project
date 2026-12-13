package com.bizmanager.app.di;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Room;

import com.bizmanager.app.data.local.dao.AuditLogDao;
import com.bizmanager.app.data.local.dao.BusinessDao;
import com.bizmanager.app.data.local.dao.CategoryDao;
import com.bizmanager.app.data.local.dao.CustomerDao;
import com.bizmanager.app.data.local.dao.ExpenseDao;
import com.bizmanager.app.data.local.dao.InvitationDao;
import com.bizmanager.app.data.local.dao.InvoiceDao;
import com.bizmanager.app.data.local.dao.InvoiceItemDao;
import com.bizmanager.app.data.local.dao.LedgerEntryDao;
import com.bizmanager.app.data.local.dao.MemberDao;
import com.bizmanager.app.data.local.dao.PaymentDao;
import com.bizmanager.app.data.local.dao.ProductDao;
import com.bizmanager.app.data.local.dao.PurchaseDao;
import com.bizmanager.app.data.local.dao.PurchaseItemDao;
import com.bizmanager.app.data.local.dao.StockMovementDao;
import com.bizmanager.app.data.local.dao.SupplierDao;
import com.bizmanager.app.data.local.dao.SyncQueueDao;
import com.bizmanager.app.data.local.dao.UserDao;
import com.bizmanager.app.data.local.database.BizManagerDatabase;
import com.bizmanager.app.utils.constants.AppConstants;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public final class DatabaseModule {

    @Provides
    @Singleton
    @NonNull
    public BizManagerDatabase provideDatabase(@ApplicationContext @NonNull Context context) {
        return Room.databaseBuilder(
                        context,
                        BizManagerDatabase.class,
                        AppConstants.DATABASE_NAME
                )
                .addMigrations(
                        BizManagerDatabase.MIGRATION_1_2,
                        BizManagerDatabase.MIGRATION_2_3,
                        BizManagerDatabase.MIGRATION_3_4,
                        BizManagerDatabase.MIGRATION_4_5,
                        BizManagerDatabase.MIGRATION_5_6,
                        BizManagerDatabase.MIGRATION_6_7,
                        BizManagerDatabase.MIGRATION_7_8
                )
                .build();
    }

    @Provides @NonNull public UserDao provideUserDao(@NonNull BizManagerDatabase db) { return db.userDao(); }
    @Provides @NonNull public BusinessDao provideBusinessDao(@NonNull BizManagerDatabase db) { return db.businessDao(); }
    @Provides @NonNull public MemberDao provideMemberDao(@NonNull BizManagerDatabase db) { return db.memberDao(); }
    @Provides @NonNull public SyncQueueDao provideSyncQueueDao(@NonNull BizManagerDatabase db) { return db.syncQueueDao(); }
    @Provides @NonNull public CategoryDao provideCategoryDao(@NonNull BizManagerDatabase db) { return db.categoryDao(); }
    @Provides @NonNull public ProductDao provideProductDao(@NonNull BizManagerDatabase db) { return db.productDao(); }
    @Provides @NonNull public StockMovementDao provideStockMovementDao(@NonNull BizManagerDatabase db) { return db.stockMovementDao(); }
    @Provides @NonNull public CustomerDao provideCustomerDao(@NonNull BizManagerDatabase db) { return db.customerDao(); }
    @Provides @NonNull public SupplierDao provideSupplierDao(@NonNull BizManagerDatabase db) { return db.supplierDao(); }
    @Provides @NonNull public LedgerEntryDao provideLedgerEntryDao(@NonNull BizManagerDatabase db) { return db.ledgerEntryDao(); }
    @Provides @NonNull public InvoiceDao provideInvoiceDao(@NonNull BizManagerDatabase db) { return db.invoiceDao(); }
    @Provides @NonNull public InvoiceItemDao provideInvoiceItemDao(@NonNull BizManagerDatabase db) { return db.invoiceItemDao(); }
    @Provides @NonNull public PurchaseDao providePurchaseDao(@NonNull BizManagerDatabase db) { return db.purchaseDao(); }
    @Provides @NonNull public PurchaseItemDao providePurchaseItemDao(@NonNull BizManagerDatabase db) { return db.purchaseItemDao(); }
    @Provides @NonNull public PaymentDao providePaymentDao(@NonNull BizManagerDatabase db) { return db.paymentDao(); }
    @Provides @NonNull public ExpenseDao provideExpenseDao(@NonNull BizManagerDatabase db) { return db.expenseDao(); }
    @Provides @NonNull public InvitationDao provideInvitationDao(@NonNull BizManagerDatabase db) { return db.invitationDao(); }
    @Provides @NonNull public AuditLogDao provideAuditLogDao(@NonNull BizManagerDatabase db) { return db.auditLogDao(); }
}
