package com.bizmanager.app.data.local.database;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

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
import com.bizmanager.app.data.local.entity.AuditLogEntity;
import com.bizmanager.app.data.local.entity.BusinessEntity;
import com.bizmanager.app.data.local.entity.CategoryEntity;
import com.bizmanager.app.data.local.entity.CustomerEntity;
import com.bizmanager.app.data.local.entity.ExpenseEntity;
import com.bizmanager.app.data.local.entity.InvitationEntity;
import com.bizmanager.app.data.local.entity.InvoiceEntity;
import com.bizmanager.app.data.local.entity.InvoiceItemEntity;
import com.bizmanager.app.data.local.entity.LedgerEntryEntity;
import com.bizmanager.app.data.local.entity.MemberEntity;
import com.bizmanager.app.data.local.entity.PaymentEntity;
import com.bizmanager.app.data.local.entity.ProductEntity;
import com.bizmanager.app.data.local.entity.PurchaseEntity;
import com.bizmanager.app.data.local.entity.PurchaseItemEntity;
import com.bizmanager.app.data.local.entity.StockMovementEntity;
import com.bizmanager.app.data.local.entity.SupplierEntity;
import com.bizmanager.app.data.local.entity.SyncQueueEntity;
import com.bizmanager.app.data.local.entity.UserEntity;
import com.bizmanager.app.utils.constants.AppConstants;

/**
 * Primary Room Database for BizManager offline-first persistence.
 */
@Database(
        entities = {
                UserEntity.class,
                BusinessEntity.class,
                MemberEntity.class,
                SyncQueueEntity.class,
                CategoryEntity.class,
                ProductEntity.class,
                StockMovementEntity.class,
                CustomerEntity.class,
                SupplierEntity.class,
                LedgerEntryEntity.class,
                InvoiceEntity.class,
                InvoiceItemEntity.class,
                PurchaseEntity.class,
                PurchaseItemEntity.class,
                PaymentEntity.class,
                ExpenseEntity.class,
                InvitationEntity.class,
                AuditLogEntity.class
        },
        version = AppConstants.DATABASE_VERSION,
        exportSchema = true
)
@TypeConverters({Converters.class})
public abstract class BizManagerDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract BusinessDao businessDao();
    public abstract MemberDao memberDao();
    public abstract SyncQueueDao syncQueueDao();
    public abstract CategoryDao categoryDao();
    public abstract ProductDao productDao();
    public abstract StockMovementDao stockMovementDao();
    public abstract CustomerDao customerDao();
    public abstract SupplierDao supplierDao();
    public abstract LedgerEntryDao ledgerEntryDao();
    public abstract InvoiceDao invoiceDao();
    public abstract InvoiceItemDao invoiceItemDao();
    public abstract PurchaseDao purchaseDao();
    public abstract PurchaseItemDao purchaseItemDao();
    public abstract PaymentDao paymentDao();
    public abstract ExpenseDao expenseDao();
    public abstract InvitationDao invitationDao();
    public abstract AuditLogDao auditLogDao();

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `members` (" +
                            "`businessId` TEXT NOT NULL, " +
                            "`uid` TEXT NOT NULL, " +
                            "`role` TEXT NOT NULL, " +
                            "`permissionsJson` TEXT, " +
                            "`displayName` TEXT, " +
                            "`email` TEXT, " +
                            "`isActive` INTEGER NOT NULL, " +
                            "`joinedAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`businessId`, `uid`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_members_uid` ON `members` (`uid`)");
        }
    };

    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `categories` (" +
                            "`categoryId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`categoryName` TEXT NOT NULL, " +
                            "`description` TEXT, " +
                            "`isActive` INTEGER NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`categoryId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_businessId_categoryName` ON `categories` (`businessId`, `categoryName`)");

            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `products` (" +
                            "`productId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`productName` TEXT NOT NULL, " +
                            "`sku` TEXT, " +
                            "`barcode` TEXT, " +
                            "`categoryId` TEXT, " +
                            "`description` TEXT, " +
                            "`brand` TEXT, " +
                            "`unit` TEXT NOT NULL, " +
                            "`purchasePriceMinor` INTEGER NOT NULL, " +
                            "`sellingPriceMinor` INTEGER NOT NULL, " +
                            "`taxRate` TEXT NOT NULL, " +
                            "`hsnSacCode` TEXT, " +
                            "`openingStock` TEXT NOT NULL, " +
                            "`currentStock` TEXT NOT NULL, " +
                            "`minimumStock` TEXT NOT NULL, " +
                            "`reorderQuantity` TEXT NOT NULL, " +
                            "`imageUrl` TEXT, " +
                            "`trackInventory` INTEGER NOT NULL, " +
                            "`isActive` INTEGER NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`productId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_products_businessId_isActive` ON `products` (`businessId`, `isActive`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_products_businessId_sku` ON `products` (`businessId`, `sku`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_products_businessId_barcode` ON `products` (`businessId`, `barcode`)");

            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `stock_movements` (" +
                            "`movementId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`productId` TEXT NOT NULL, " +
                            "`productNameSnapshot` TEXT NOT NULL, " +
                            "`movementType` TEXT NOT NULL, " +
                            "`quantity` TEXT NOT NULL, " +
                            "`previousStock` TEXT NOT NULL, " +
                            "`newStock` TEXT NOT NULL, " +
                            "`referenceType` TEXT, " +
                            "`referenceId` TEXT, " +
                            "`notes` TEXT, " +
                            "`createdBy` TEXT NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`movementId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_businessId_productId_createdAt` ON `stock_movements` (`businessId`, `productId`, `createdAt`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_movements_businessId_referenceType_referenceId` ON `stock_movements` (`businessId`, `referenceType`, `referenceId`)");
        }
    };

    public static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `customers` (" +
                            "`customerId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`customerName` TEXT NOT NULL, " +
                            "`mobileNumber` TEXT NOT NULL, " +
                            "`email` TEXT, " +
                            "`billingAddress` TEXT, " +
                            "`shippingAddress` TEXT, " +
                            "`gstin` TEXT, " +
                            "`customerType` TEXT NOT NULL, " +
                            "`creditLimitMinor` INTEGER NOT NULL, " +
                            "`openingBalanceMinor` INTEGER NOT NULL, " +
                            "`currentBalanceMinor` INTEGER NOT NULL, " +
                            "`totalSalesMinor` INTEGER NOT NULL, " +
                            "`totalPaidMinor` INTEGER NOT NULL, " +
                            "`isActive` INTEGER NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`customerId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_customers_businessId_isActive` ON `customers` (`businessId`, `isActive`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_customers_businessId_mobileNumber` ON `customers` (`businessId`, `mobileNumber`)");

            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `suppliers` (" +
                            "`supplierId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`supplierName` TEXT NOT NULL, " +
                            "`contactPerson` TEXT, " +
                            "`mobileNumber` TEXT NOT NULL, " +
                            "`email` TEXT, " +
                            "`address` TEXT, " +
                            "`gstin` TEXT, " +
                            "`openingBalanceMinor` INTEGER NOT NULL, " +
                            "`currentBalanceMinor` INTEGER NOT NULL, " +
                            "`totalPurchasesMinor` INTEGER NOT NULL, " +
                            "`totalPaidMinor` INTEGER NOT NULL, " +
                            "`isActive` INTEGER NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`supplierId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_suppliers_businessId_isActive` ON `suppliers` (`businessId`, `isActive`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_suppliers_businessId_mobileNumber` ON `suppliers` (`businessId`, `mobileNumber`)");

            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `ledger_entries` (" +
                            "`entryId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`partyType` TEXT NOT NULL, " +
                            "`partyId` TEXT NOT NULL, " +
                            "`entryType` TEXT NOT NULL, " +
                            "`referenceId` TEXT, " +
                            "`description` TEXT, " +
                            "`debitMinor` INTEGER NOT NULL, " +
                            "`creditMinor` INTEGER NOT NULL, " +
                            "`balanceAfterMinor` INTEGER NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`entryId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_ledger_entries_businessId_partyType_partyId_createdAt` ON `ledger_entries` (`businessId`, `partyType`, `partyId`, `createdAt`)");
        }
    };

    public static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `invoices` (" +
                            "`invoiceId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`invoiceNumber` TEXT NOT NULL, " +
                            "`customerId` TEXT, " +
                            "`customerNameSnapshot` TEXT NOT NULL, " +
                            "`customerGstinSnapshot` TEXT, " +
                            "`placeOfSupplyState` TEXT, " +
                            "`businessStateSnapshot` TEXT, " +
                            "`isInterState` INTEGER NOT NULL, " +
                            "`isTaxInclusive` INTEGER NOT NULL, " +
                            "`invoiceDate` INTEGER NOT NULL, " +
                            "`dueDate` INTEGER NOT NULL, " +
                            "`subtotalMinor` INTEGER NOT NULL, " +
                            "`discountMinor` INTEGER NOT NULL, " +
                            "`taxableAmountMinor` INTEGER NOT NULL, " +
                            "`cgstMinor` INTEGER NOT NULL, " +
                            "`sgstMinor` INTEGER NOT NULL, " +
                            "`igstMinor` INTEGER NOT NULL, " +
                            "`totalTaxMinor` INTEGER NOT NULL, " +
                            "`roundOffMinor` INTEGER NOT NULL, " +
                            "`grandTotalMinor` INTEGER NOT NULL, " +
                            "`paidAmountMinor` INTEGER NOT NULL, " +
                            "`balanceDueMinor` INTEGER NOT NULL, " +
                            "`paymentStatus` TEXT NOT NULL, " +
                            "`paymentMode` TEXT NOT NULL, " +
                            "`notes` TEXT, " +
                            "`pdfLocalPath` TEXT, " +
                            "`createdBy` TEXT NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`invoiceId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_businessId_invoiceDate` ON `invoices` (`businessId`, `invoiceDate`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_businessId_invoiceNumber` ON `invoices` (`businessId`, `invoiceNumber`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoices_businessId_customerId` ON `invoices` (`businessId`, `customerId`)");

            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `invoice_items` (" +
                            "`itemId` TEXT NOT NULL, " +
                            "`invoiceId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`productId` TEXT NOT NULL, " +
                            "`productNameSnapshot` TEXT NOT NULL, " +
                            "`hsnSacCode` TEXT, " +
                            "`unitSnapshot` TEXT NOT NULL, " +
                            "`quantity` TEXT NOT NULL, " +
                            "`unitPriceMinor` INTEGER NOT NULL, " +
                            "`discountMinor` INTEGER NOT NULL, " +
                            "`taxableAmountMinor` INTEGER NOT NULL, " +
                            "`taxRate` TEXT NOT NULL, " +
                            "`cgstMinor` INTEGER NOT NULL, " +
                            "`sgstMinor` INTEGER NOT NULL, " +
                            "`igstMinor` INTEGER NOT NULL, " +
                            "`totalAmountMinor` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`itemId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoice_items_businessId_invoiceId` ON `invoice_items` (`businessId`, `invoiceId`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invoice_items_businessId_productId` ON `invoice_items` (`businessId`, `productId`)");
        }
    };

    public static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `purchases` (" +
                            "`purchaseId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`purchaseNumber` TEXT NOT NULL, " +
                            "`supplierId` TEXT NOT NULL, " +
                            "`supplierNameSnapshot` TEXT NOT NULL, " +
                            "`supplierGstinSnapshot` TEXT, " +
                            "`isInterState` INTEGER NOT NULL, " +
                            "`purchaseDate` INTEGER NOT NULL, " +
                            "`subtotalMinor` INTEGER NOT NULL, " +
                            "`taxableAmountMinor` INTEGER NOT NULL, " +
                            "`cgstMinor` INTEGER NOT NULL, " +
                            "`sgstMinor` INTEGER NOT NULL, " +
                            "`igstMinor` INTEGER NOT NULL, " +
                            "`totalTaxMinor` INTEGER NOT NULL, " +
                            "`grandTotalMinor` INTEGER NOT NULL, " +
                            "`paidAmountMinor` INTEGER NOT NULL, " +
                            "`balanceDueMinor` INTEGER NOT NULL, " +
                            "`paymentStatus` TEXT NOT NULL, " +
                            "`paymentMode` TEXT NOT NULL, " +
                            "`notes` TEXT, " +
                            "`createdBy` TEXT NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`purchaseId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchases_businessId_purchaseDate` ON `purchases` (`businessId`, `purchaseDate`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchases_businessId_supplierId` ON `purchases` (`businessId`, `supplierId`)");

            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `purchase_items` (" +
                            "`itemId` TEXT NOT NULL, " +
                            "`purchaseId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`productId` TEXT NOT NULL, " +
                            "`productNameSnapshot` TEXT NOT NULL, " +
                            "`unitSnapshot` TEXT NOT NULL, " +
                            "`quantity` TEXT NOT NULL, " +
                            "`unitCostMinor` INTEGER NOT NULL, " +
                            "`taxableAmountMinor` INTEGER NOT NULL, " +
                            "`taxRate` TEXT NOT NULL, " +
                            "`cgstMinor` INTEGER NOT NULL, " +
                            "`sgstMinor` INTEGER NOT NULL, " +
                            "`igstMinor` INTEGER NOT NULL, " +
                            "`totalAmountMinor` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`itemId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_items_businessId_purchaseId` ON `purchase_items` (`businessId`, `purchaseId`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_purchase_items_businessId_productId` ON `purchase_items` (`businessId`, `productId`)");

            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `payments` (" +
                            "`paymentId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`direction` TEXT NOT NULL, " +
                            "`partyType` TEXT NOT NULL, " +
                            "`partyId` TEXT NOT NULL, " +
                            "`partyNameSnapshot` TEXT NOT NULL, " +
                            "`referenceType` TEXT NOT NULL, " +
                            "`referenceId` TEXT, " +
                            "`amountMinor` INTEGER NOT NULL, " +
                            "`paymentMode` TEXT NOT NULL, " +
                            "`referenceNumber` TEXT, " +
                            "`paymentDate` INTEGER NOT NULL, " +
                            "`notes` TEXT, " +
                            "`createdBy` TEXT NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`paymentId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_businessId_paymentDate` ON `payments` (`businessId`, `paymentDate`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_payments_businessId_partyType_partyId` ON `payments` (`businessId`, `partyType`, `partyId`)");
        }
    };

    public static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `expenses` (" +
                            "`expenseId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`category` TEXT NOT NULL, " +
                            "`title` TEXT NOT NULL, " +
                            "`amountMinor` INTEGER NOT NULL, " +
                            "`paymentMode` TEXT NOT NULL, " +
                            "`expenseDate` INTEGER NOT NULL, " +
                            "`notes` TEXT, " +
                            "`isActive` INTEGER NOT NULL, " +
                            "`createdBy` TEXT NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`expenseId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_expenses_businessId_expenseDate` ON `expenses` (`businessId`, `expenseDate`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_expenses_businessId_isActive` ON `expenses` (`businessId`, `isActive`)");
        }
    };

    public static final Migration MIGRATION_7_8 = new Migration(7, 8) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `invitations` (" +
                            "`invitationId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`email` TEXT NOT NULL, " +
                            "`inviteeName` TEXT NOT NULL, " +
                            "`role` TEXT NOT NULL, " +
                            "`inviteCode` TEXT NOT NULL, " +
                            "`status` TEXT NOT NULL, " +
                            "`invitedByUid` TEXT NOT NULL, " +
                            "`invitedByName` TEXT, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "`expiresAt` INTEGER NOT NULL, " +
                            "`updatedAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`invitationId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invitations_businessId_status` ON `invitations` (`businessId`, `status`)");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_invitations_email_status` ON `invitations` (`email`, `status`)");

            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `audit_logs` (" +
                            "`logId` TEXT NOT NULL, " +
                            "`businessId` TEXT NOT NULL, " +
                            "`actorUid` TEXT NOT NULL, " +
                            "`actorName` TEXT NOT NULL, " +
                            "`action` TEXT NOT NULL, " +
                            "`targetType` TEXT NOT NULL, " +
                            "`targetId` TEXT, " +
                            "`summary` TEXT NOT NULL, " +
                            "`createdAt` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`logId`))"
            );
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_businessId_createdAt` ON `audit_logs` (`businessId`, `createdAt`)");
        }
    };
}
