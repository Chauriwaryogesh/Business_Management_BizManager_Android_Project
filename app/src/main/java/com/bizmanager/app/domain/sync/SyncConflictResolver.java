package com.bizmanager.app.domain.sync;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bizmanager.app.utils.constants.AppConstants;

import org.json.JSONObject;

/**
 * Pure domain helper for mapping sync queue entity types to Firestore subcollections,
 * detecting timestamp conflicts, and computing exponential retry backoff delays.
 */
public final class SyncConflictResolver {

    private static final long BASE_BACKOFF_MS = 10_000L;
    private static final long MAX_BACKOFF_MS = 15L * 60L * 1000L;

    private SyncConflictResolver() {
        // Prevent instantiation
    }

    @NonNull
    public static String resolveSubcollection(@Nullable String entityType) {
        if (entityType == null) {
            return "";
        }
        switch (entityType) {
            case "PRODUCT":
            case AppConstants.SUB_PRODUCTS:
                return AppConstants.SUB_PRODUCTS;
            case "CATEGORY":
            case AppConstants.SUB_CATEGORIES:
                return AppConstants.SUB_CATEGORIES;
            case "STOCK_MOVEMENT":
            case AppConstants.SUB_STOCK_MOVEMENTS:
                return AppConstants.SUB_STOCK_MOVEMENTS;
            case "CUSTOMER":
            case AppConstants.SUB_CUSTOMERS:
                return AppConstants.SUB_CUSTOMERS;
            case "SUPPLIER":
            case AppConstants.SUB_SUPPLIERS:
                return AppConstants.SUB_SUPPLIERS;
            case AppConstants.SUB_INVOICES:
                return AppConstants.SUB_INVOICES;
            case AppConstants.SUB_PURCHASES:
                return AppConstants.SUB_PURCHASES;
            case AppConstants.SUB_PAYMENTS:
                return AppConstants.SUB_PAYMENTS;
            case AppConstants.SUB_EXPENSES:
                return AppConstants.SUB_EXPENSES;
            case AppConstants.SUB_MEMBERS:
                return AppConstants.SUB_MEMBERS;
            case AppConstants.SUB_INVITATIONS:
                return AppConstants.SUB_INVITATIONS;
            case AppConstants.SUB_AUDIT_LOGS:
                return AppConstants.SUB_AUDIT_LOGS;
            default:
                return entityType;
        }
    }

    public static boolean isConflict(long localUpdatedAt, long remoteUpdatedAt, @Nullable String operationType) {
        if (!AppConstants.OP_UPDATE.equals(operationType)) {
            return false;
        }
        return localUpdatedAt > 0 && remoteUpdatedAt > localUpdatedAt;
    }

    public static long extractUpdatedAt(@Nullable String payloadJson) {
        if (payloadJson == null || payloadJson.trim().isEmpty()) {
            return 0L;
        }
        try {
            JSONObject obj = new JSONObject(payloadJson);
            if (obj.has("updatedAt")) {
                return obj.optLong("updatedAt", 0L);
            }
            return obj.optLong("createdAt", 0L);
        } catch (Exception ignored) {
            return 0L;
        }
    }

    @NonNull
    public static String bumpUpdatedAt(@Nullable String payloadJson, long newTimestamp) {
        if (payloadJson == null || payloadJson.trim().isEmpty()) {
            return "{}";
        }
        try {
            JSONObject obj = new JSONObject(payloadJson);
            obj.put("updatedAt", newTimestamp);
            return obj.toString();
        } catch (Exception ignored) {
            return payloadJson;
        }
    }

    public static long computeBackoffDelayMillis(int retryCount) {
        if (retryCount <= 0) {
            return BASE_BACKOFF_MS;
        }
        int clamped = Math.min(retryCount, 10);
        long delay = BASE_BACKOFF_MS * (1L << clamped);
        return Math.min(delay, MAX_BACKOFF_MS);
    }
}
