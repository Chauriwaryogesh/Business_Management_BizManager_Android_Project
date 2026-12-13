package com.bizmanager.app.domain.validation;

import androidx.annotation.Nullable;

import com.bizmanager.app.utils.constants.AppConstants;
import com.bizmanager.app.utils.validation.ValidationUtils;

/**
 * Validates staff invitations, role transitions, and member status modifications.
 */
public final class StaffValidator {

    private StaffValidator() {
        // Prevent instantiation
    }

    @Nullable
    public static String validateInvite(@Nullable String name, @Nullable String email, @Nullable String role) {
        if (!ValidationUtils.isNotBlank(name) || name.trim().length() < 2) {
            return "Staff name must be at least 2 characters.";
        }
        if (!ValidationUtils.isValidEmail(email)) {
            return "Enter a valid staff email address.";
        }
        if (!AppConstants.ROLE_MANAGER.equals(role) && !AppConstants.ROLE_STAFF.equals(role)) {
            return "Invited role must be Manager or Staff.";
        }
        return null;
    }

    @Nullable
    public static String validateRoleChange(
            @Nullable String actorRole,
            @Nullable String actorUid,
            @Nullable String targetUid,
            @Nullable String targetCurrentRole,
            @Nullable String newRole) {
        if (!AppConstants.ROLE_OWNER.equals(actorRole) && !AppConstants.ROLE_MANAGER.equals(actorRole)) {
            return "You do not have permission to change staff roles.";
        }
        if (actorUid != null && actorUid.equals(targetUid)) {
            return "You cannot change your own role.";
        }
        if (AppConstants.ROLE_OWNER.equals(targetCurrentRole)) {
            return "Business owner role cannot be modified.";
        }
        if (!AppConstants.ROLE_MANAGER.equals(newRole) && !AppConstants.ROLE_STAFF.equals(newRole)) {
            return "Target role must be Manager or Staff.";
        }
        if (AppConstants.ROLE_MANAGER.equals(actorRole) && AppConstants.ROLE_MANAGER.equals(targetCurrentRole)) {
            return "Only the business owner can modify another Manager.";
        }
        return null;
    }

    @Nullable
    public static String validateStatusChange(
            @Nullable String actorRole,
            @Nullable String actorUid,
            @Nullable String targetUid,
            @Nullable String targetRole) {
        if (!AppConstants.ROLE_OWNER.equals(actorRole) && !AppConstants.ROLE_MANAGER.equals(actorRole)) {
            return "You do not have permission to manage staff members.";
        }
        if (actorUid != null && actorUid.equals(targetUid)) {
            return "You cannot suspend or remove yourself.";
        }
        if (AppConstants.ROLE_OWNER.equals(targetRole)) {
            return "Business owner cannot be suspended or removed.";
        }
        if (AppConstants.ROLE_MANAGER.equals(actorRole) && AppConstants.ROLE_MANAGER.equals(targetRole)) {
            return "Only the business owner can suspend or remove a Manager.";
        }
        return null;
    }
}
