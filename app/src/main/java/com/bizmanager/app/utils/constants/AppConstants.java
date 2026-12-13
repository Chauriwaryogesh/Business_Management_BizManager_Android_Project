package com.bizmanager.app.utils.constants;

/**
 * Application-wide constants for Firestore collections, Room database,
 * notification channels, roles, stock movements, billing, purchases, payments,
 * staff invitations, audit logs, and sync states.
 */
public final class AppConstants {

    private AppConstants() {
        // Prevent instantiation
    }

    // Room Database
    public static final String DATABASE_NAME = "bizmanager_db";
    public static final int DATABASE_VERSION = 8;

    // SharedPreferences (UI & Session Preferences ONLY - never financial data)
    public static final String PREFS_NAME = "bizmanager_ui_prefs";
    public static final String PREF_ACTIVE_BUSINESS_ID = "active_business_id";
    public static final String PREF_DARK_MODE = "dark_mode_enabled";

    // Notification Channels
    public static final String CHANNEL_ALERTS = "bizmanager_alerts";
    public static final String CHANNEL_SYNC = "bizmanager_sync";
    public static final String CHANNEL_REMINDERS = "bizmanager_reminders";

    // Firestore Top-Level Collections
    public static final String COL_USERS = "users";
    public static final String COL_BUSINESSES = "businesses";

    // Firestore Business Subcollections
    public static final String SUB_MEMBERS = "members";
    public static final String SUB_INVITATIONS = "invitations";
    public static final String SUB_PRODUCTS = "products";
    public static final String SUB_CATEGORIES = "categories";
    public static final String SUB_CUSTOMERS = "customers";
    public static final String SUB_SUPPLIERS = "suppliers";
    public static final String SUB_INVOICES = "invoices";
    public static final String SUB_INVOICE_ITEMS = "invoiceItems";
    public static final String SUB_PURCHASES = "purchases";
    public static final String SUB_PAYMENTS = "payments";
    public static final String SUB_EXPENSES = "expenses";
    public static final String SUB_STOCK_MOVEMENTS = "stockMovements";
    public static final String SUB_SALES_RETURNS = "salesReturns";
    public static final String SUB_PURCHASE_RETURNS = "purchaseReturns";
    public static final String SUB_NOTIFICATIONS = "notifications";
    public static final String SUB_AUDIT_LOGS = "auditLogs";
    public static final String SUB_SETTINGS = "settings";
    public static final String SUB_DAILY_SUMMARIES = "dailySummaries";
    public static final String SUB_BACKUP_JOBS = "backupJobs";

    // Settings Document IDs
    public static final String SETTING_TAX = "taxConfig";

    // Account Status
    public static final String ACCOUNT_ACTIVE = "ACTIVE";
    public static final String ACCOUNT_SUSPENDED = "SUSPENDED";

    // Roles
    public static final String ROLE_OWNER = "OWNER";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_STAFF = "STAFF";

    // Staff Invitation Statuses
    public static final String INVITE_PENDING = "PENDING";
    public static final String INVITE_ACCEPTED = "ACCEPTED";
    public static final String INVITE_REVOKED = "REVOKED";
    public static final String INVITE_EXPIRED = "EXPIRED";

    // Audit Log Actions
    public static final String AUDIT_STAFF_INVITED = "STAFF_INVITED";
    public static final String AUDIT_STAFF_ROLE_UPDATED = "STAFF_ROLE_UPDATED";
    public static final String AUDIT_STAFF_SUSPENDED = "STAFF_SUSPENDED";
    public static final String AUDIT_STAFF_REACTIVATED = "STAFF_REACTIVATED";
    public static final String AUDIT_STAFF_REMOVED = "STAFF_REMOVED";
    public static final String AUDIT_INVITE_REVOKED = "INVITE_REVOKED";
    public static final String AUDIT_INVITE_ACCEPTED = "INVITE_ACCEPTED";

    // Stock Movement Types
    public static final String MOVEMENT_OPENING = "OPENING";
    public static final String MOVEMENT_PURCHASE = "PURCHASE";
    public static final String MOVEMENT_SALE = "SALE";
    public static final String MOVEMENT_SALES_RETURN = "SALES_RETURN";
    public static final String MOVEMENT_PURCHASE_RETURN = "PURCHASE_RETURN";
    public static final String MOVEMENT_ADJUSTMENT = "ADJUSTMENT";
    public static final String MOVEMENT_DAMAGE = "DAMAGE";
    public static final String MOVEMENT_EXPIRY = "EXPIRY";

    // Party Types
    public static final String PARTY_CUSTOMER = "CUSTOMER";
    public static final String PARTY_SUPPLIER = "SUPPLIER";

    // Invoice Payment Statuses
    public static final String INVOICE_STATUS_PAID = "PAID";
    public static final String INVOICE_STATUS_PARTIAL = "PARTIAL";
    public static final String INVOICE_STATUS_UNPAID = "UNPAID";
    public static final String INVOICE_STATUS_CANCELLED = "CANCELLED";

    // Purchase Statuses
    public static final String PURCHASE_STATUS_PAID = "PAID";
    public static final String PURCHASE_STATUS_PARTIAL = "PARTIAL";
    public static final String PURCHASE_STATUS_UNPAID = "UNPAID";
    public static final String PURCHASE_STATUS_RETURNED = "RETURNED";

    // Payment Directions & Modes
    public static final String PAYMENT_IN = "IN";
    public static final String PAYMENT_OUT = "OUT";
    public static final String PAY_CASH = "CASH";
    public static final String PAY_UPI = "UPI";
    public static final String PAY_CARD = "CARD";
    public static final String PAY_BANK = "BANK";
    public static final String PAY_CREDIT = "CREDIT";

    // Sync Status
    public static final String SYNC_PENDING = "PENDING";
    public static final String SYNC_IN_PROGRESS = "IN_PROGRESS";
    public static final String SYNC_SYNCED = "SYNCED";
    public static final String SYNC_FAILED = "FAILED";
    public static final String SYNC_CONFLICT = "CONFLICT";

    // Sync Operations
    public static final String OP_CREATE = "CREATE";
    public static final String OP_UPDATE = "UPDATE";
    public static final String OP_DELETE = "DELETE";

    // Default Currency & Locale
    public static final String DEFAULT_CURRENCY_CODE = "INR";
    public static final String DEFAULT_CURRENCY_SYMBOL = "₹";
    public static final String DEFAULT_TIMEZONE = "Asia/Kolkata";

    // WorkManager
    public static final String WORK_SYNC_NAME = "bizmanager_periodic_sync";
    public static final int MAX_SYNC_RETRIES = 5;
}
