package com.bizmanager.app.domain.validation;

import androidx.annotation.Nullable;

import com.bizmanager.app.domain.model.BackupPayload;

/**
 * Validates imported business backup payloads before restoring into Room.
 */
public final class BackupPayloadValidator {

    private BackupPayloadValidator() {
        // Prevent instantiation
    }

    @Nullable
    public static String validate(@Nullable BackupPayload payload, @Nullable String activeBusinessId) {
        if (payload == null) {
            return "Invalid or unreadable backup JSON.";
        }
        if (payload.schemaVersion <= 0 || payload.schemaVersion > BackupPayload.CURRENT_SCHEMA_VERSION) {
            return "Unsupported backup schema version: " + payload.schemaVersion;
        }
        if (payload.businessId == null || payload.businessId.trim().isEmpty()) {
            return "Backup file is missing businessId.";
        }
        if (activeBusinessId != null && !activeBusinessId.isEmpty()
                && !activeBusinessId.equals(payload.businessId)) {
            return "This backup belongs to a different business (" + payload.businessId + ").";
        }
        return null;
    }
}
