package com.bizmanager.app.security;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bizmanager.app.utils.constants.AppConstants;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Client-side Role-Based Access Control (RBAC) helper for UI and ViewModel gating.
 * Authoritative enforcement is always performed server-side by Firestore Security Rules
 * and Firebase Cloud Functions.
 */
@Singleton
public class PermissionManager {

    public enum Permission {
        MANAGE_BUSINESS("Manage Business"),
        MANAGE_STAFF("Manage Staff"),
        MANAGE_SETTINGS("Manage Settings"),
        BACKUP_RESTORE("Backup & Restore"),
        VIEW_FINANCIAL_REPORTS("View Reports & Analytics"),
        MANAGE_PRODUCTS("Manage Products"),
        MANAGE_INVENTORY("Manage Inventory"),
        MANAGE_CUSTOMERS("Manage Customers"),
        MANAGE_SUPPLIERS("Manage Suppliers"),
        CREATE_INVOICE("Create Invoices"),
        CANCEL_INVOICE("Cancel Invoices"),
        CREATE_PURCHASE("Record Purchases"),
        RECORD_PAYMENT("Record Payments");

        private final String displayLabel;

        Permission(@NonNull String displayLabel) {
            this.displayLabel = displayLabel;
        }

        @NonNull
        public String getDisplayLabel() {
            return displayLabel;
        }
    }

    @Inject
    public PermissionManager() {
    }

    @NonNull
    public Set<Permission> getDefaultPermissionsForRole(@Nullable String role) {
        if (AppConstants.ROLE_OWNER.equalsIgnoreCase(role)) {
            return EnumSet.allOf(Permission.class);
        }
        if (AppConstants.ROLE_MANAGER.equalsIgnoreCase(role)) {
            return EnumSet.of(
                    Permission.VIEW_FINANCIAL_REPORTS,
                    Permission.MANAGE_PRODUCTS,
                    Permission.MANAGE_INVENTORY,
                    Permission.MANAGE_CUSTOMERS,
                    Permission.MANAGE_SUPPLIERS,
                    Permission.CREATE_INVOICE,
                    Permission.CREATE_PURCHASE,
                    Permission.RECORD_PAYMENT
            );
        }
        if (AppConstants.ROLE_STAFF.equalsIgnoreCase(role)) {
            return EnumSet.of(
                    Permission.CREATE_INVOICE,
                    Permission.RECORD_PAYMENT
            );
        }
        return Collections.emptySet();
    }

    public boolean hasPermission(
            @Nullable String role,
            @Nullable Set<Permission> customPermissions,
            @NonNull Permission required) {
        if (AppConstants.ROLE_OWNER.equalsIgnoreCase(role)) {
            return true;
        }
        if (customPermissions != null && !customPermissions.isEmpty()) {
            return customPermissions.contains(required);
        }
        return getDefaultPermissionsForRole(role).contains(required);
    }

    public boolean hasPermissionFromJson(
            @Nullable String role,
            @Nullable String permissionsJson,
            @NonNull Permission required) {
        return hasPermission(role, parsePermissionsJson(permissionsJson), required);
    }

    @NonNull
    public Set<Permission> parsePermissionsJson(@Nullable String permissionsJson) {
        if (permissionsJson == null || permissionsJson.trim().isEmpty() || "[]".equals(permissionsJson.trim())) {
            return Collections.emptySet();
        }
        Set<Permission> result = EnumSet.noneOf(Permission.class);
        try {
            JSONArray array = new JSONArray(permissionsJson);
            for (int i = 0; i < array.length(); i++) {
                String name = array.optString(i, "");
                if (!name.isEmpty()) {
                    try {
                        result.add(Permission.valueOf(name));
                    } catch (IllegalArgumentException ignored) {
                        // Ignore unknown permission keys from future versions
                    }
                }
            }
        } catch (Exception ignored) {
            return Collections.emptySet();
        }
        return result;
    }

    @NonNull
    public String toPermissionsJson(@Nullable Set<Permission> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return "[]";
        }
        JSONArray array = new JSONArray();
        for (Permission p : permissions) {
            array.put(p.name());
        }
        return array.toString();
    }

    @NonNull
    public List<String> toPermissionNames(@Nullable Set<Permission> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> names = new ArrayList<>();
        for (Permission p : permissions) {
            names.add(p.name());
        }
        return names;
    }
}
