package com.bizmanager.app.security;

import com.bizmanager.app.utils.constants.AppConstants;

import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for RBAC role permissions in PermissionManager.
 */
public class PermissionManagerTest {

    private final PermissionManager permissionManager = new PermissionManager();

    @Test
    public void owner_hasAllPermissions() {
        for (PermissionManager.Permission p : PermissionManager.Permission.values()) {
            assertTrue(permissionManager.hasPermission(AppConstants.ROLE_OWNER, Collections.emptySet(), p));
        }
    }

    @Test
    public void staff_cannotManageBusinessOrSettingsOrCancelInvoice() {
        assertFalse(permissionManager.hasPermission(
                AppConstants.ROLE_STAFF, Collections.emptySet(), PermissionManager.Permission.MANAGE_BUSINESS));
        assertFalse(permissionManager.hasPermission(
                AppConstants.ROLE_STAFF, Collections.emptySet(), PermissionManager.Permission.MANAGE_SETTINGS));
        assertFalse(permissionManager.hasPermission(
                AppConstants.ROLE_STAFF, Collections.emptySet(), PermissionManager.Permission.CANCEL_INVOICE));
        assertTrue(permissionManager.hasPermission(
                AppConstants.ROLE_STAFF, Collections.emptySet(), PermissionManager.Permission.CREATE_INVOICE));
    }
}
