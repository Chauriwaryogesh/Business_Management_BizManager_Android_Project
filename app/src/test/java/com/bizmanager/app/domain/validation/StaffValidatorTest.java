package com.bizmanager.app.domain.validation;

import com.bizmanager.app.utils.constants.AppConstants;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class StaffValidatorTest {

    @Test
    public void validateInvite_validInput_returnsNull() {
        assertNull(StaffValidator.validateInvite("Anita Sharma", "anita@example.com", AppConstants.ROLE_MANAGER));
        assertNull(StaffValidator.validateInvite("Ravi Kumar", "ravi@store.in", AppConstants.ROLE_STAFF));
    }

    @Test
    public void validateInvite_invalidInputs_returnsError() {
        assertNotNull(StaffValidator.validateInvite("A", "anita@example.com", AppConstants.ROLE_STAFF));
        assertNotNull(StaffValidator.validateInvite("Anita", "invalid-email", AppConstants.ROLE_STAFF));
        assertNotNull(StaffValidator.validateInvite("Anita", "anita@example.com", AppConstants.ROLE_OWNER));
    }

    @Test
    public void validateRoleChange_preventsSelfAndOwnerModification() {
        assertNotNull(StaffValidator.validateRoleChange(
                AppConstants.ROLE_OWNER, "u1", "u1", AppConstants.ROLE_OWNER, AppConstants.ROLE_MANAGER));
        assertNotNull(StaffValidator.validateRoleChange(
                AppConstants.ROLE_MANAGER, "u2", "u1", AppConstants.ROLE_OWNER, AppConstants.ROLE_STAFF));
        assertNotNull(StaffValidator.validateRoleChange(
                AppConstants.ROLE_MANAGER, "u2", "u3", AppConstants.ROLE_MANAGER, AppConstants.ROLE_STAFF));
        assertNotNull(StaffValidator.validateRoleChange(
                AppConstants.ROLE_STAFF, "u3", "u4", AppConstants.ROLE_STAFF, AppConstants.ROLE_MANAGER));
        assertNull(StaffValidator.validateRoleChange(
                AppConstants.ROLE_OWNER, "u1", "u3", AppConstants.ROLE_STAFF, AppConstants.ROLE_MANAGER));
    }

    @Test
    public void validateStatusChange_preventsSelfAndOwnerSuspension() {
        assertNotNull(StaffValidator.validateStatusChange(
                AppConstants.ROLE_OWNER, "u1", "u1", AppConstants.ROLE_OWNER));
        assertNotNull(StaffValidator.validateStatusChange(
                AppConstants.ROLE_MANAGER, "u2", "u1", AppConstants.ROLE_OWNER));
        assertNotNull(StaffValidator.validateStatusChange(
                AppConstants.ROLE_STAFF, "u3", "u4", AppConstants.ROLE_STAFF));
        assertNull(StaffValidator.validateStatusChange(
                AppConstants.ROLE_OWNER, "u1", "u3", AppConstants.ROLE_STAFF));
    }
}
