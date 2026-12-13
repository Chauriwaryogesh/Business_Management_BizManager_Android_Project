package com.bizmanager.app.domain.sync;

import com.bizmanager.app.utils.constants.AppConstants;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SyncConflictResolverTest {

    @Test
    public void resolveSubcollection_mapsAllKnownEntityTypes() {
        assertEquals(AppConstants.SUB_PRODUCTS, SyncConflictResolver.resolveSubcollection("PRODUCT"));
        assertEquals(AppConstants.SUB_CATEGORIES, SyncConflictResolver.resolveSubcollection("CATEGORY"));
        assertEquals(AppConstants.SUB_STOCK_MOVEMENTS, SyncConflictResolver.resolveSubcollection("STOCK_MOVEMENT"));
        assertEquals(AppConstants.SUB_CUSTOMERS, SyncConflictResolver.resolveSubcollection("CUSTOMER"));
        assertEquals(AppConstants.SUB_SUPPLIERS, SyncConflictResolver.resolveSubcollection("SUPPLIER"));
        assertEquals(AppConstants.SUB_INVOICES, SyncConflictResolver.resolveSubcollection(AppConstants.SUB_INVOICES));
        assertEquals(AppConstants.SUB_PURCHASES, SyncConflictResolver.resolveSubcollection(AppConstants.SUB_PURCHASES));
        assertEquals(AppConstants.SUB_PAYMENTS, SyncConflictResolver.resolveSubcollection(AppConstants.SUB_PAYMENTS));
        assertEquals(AppConstants.SUB_EXPENSES, SyncConflictResolver.resolveSubcollection(AppConstants.SUB_EXPENSES));
        assertEquals(AppConstants.SUB_MEMBERS, SyncConflictResolver.resolveSubcollection(AppConstants.SUB_MEMBERS));
        assertEquals(AppConstants.SUB_INVITATIONS, SyncConflictResolver.resolveSubcollection(AppConstants.SUB_INVITATIONS));
        assertEquals(AppConstants.SUB_AUDIT_LOGS, SyncConflictResolver.resolveSubcollection(AppConstants.SUB_AUDIT_LOGS));
    }

    @Test
    public void isConflict_detectsNewerRemoteOnUpdateOnly() {
        assertTrue(SyncConflictResolver.isConflict(1000L, 2000L, AppConstants.OP_UPDATE));
        assertFalse(SyncConflictResolver.isConflict(2000L, 1000L, AppConstants.OP_UPDATE));
        assertFalse(SyncConflictResolver.isConflict(1000L, 2000L, AppConstants.OP_CREATE));
        assertFalse(SyncConflictResolver.isConflict(1000L, 2000L, AppConstants.OP_DELETE));
    }

    @Test
    public void extractAndBumpUpdatedAt_parsesJsonProperly() {
        String json = "{\"id\":\"1\",\"updatedAt\":1500}";
        assertEquals(1500L, SyncConflictResolver.extractUpdatedAt(json));
        String bumped = SyncConflictResolver.bumpUpdatedAt(json, 9999L);
        assertEquals(9999L, SyncConflictResolver.extractUpdatedAt(bumped));
    }

    @Test
    public void computeBackoffDelayMillis_increasesExponentiallyWithCap() {
        assertEquals(10_000L, SyncConflictResolver.computeBackoffDelayMillis(0));
        assertEquals(20_000L, SyncConflictResolver.computeBackoffDelayMillis(1));
        assertEquals(40_000L, SyncConflictResolver.computeBackoffDelayMillis(2));
        assertEquals(15L * 60L * 1000L, SyncConflictResolver.computeBackoffDelayMillis(20));
    }
}
