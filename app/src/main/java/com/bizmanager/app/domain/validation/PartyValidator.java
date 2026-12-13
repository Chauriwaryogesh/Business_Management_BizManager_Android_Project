package com.bizmanager.app.domain.validation;

import androidx.annotation.Nullable;

import com.bizmanager.app.utils.validation.ValidationUtils;

/**
 * Centralized validation for Customer and Supplier records.
 */
public final class PartyValidator {

    private PartyValidator() {
    }

    @Nullable
    public static String validateCustomer(
            @Nullable String name,
            @Nullable String mobile,
            @Nullable String email,
            @Nullable String gstin,
            long creditLimitMinor) {
        if (!ValidationUtils.isNotBlank(name)) {
            return "Customer name is required.";
        }
        if (!ValidationUtils.isValidPhone(mobile)) {
            return "Please enter a valid 10-digit mobile number.";
        }
        if (ValidationUtils.isNotBlank(email) && !ValidationUtils.isValidEmail(email)) {
            return "Please enter a valid email address.";
        }
        if (ValidationUtils.isNotBlank(gstin) && !ValidationUtils.isValidGstin(gstin)) {
            return "Please enter a valid 15-character GSTIN.";
        }
        if (!ValidationUtils.isNonNegative(creditLimitMinor)) {
            return "Credit limit cannot be negative.";
        }
        return null;
    }

    @Nullable
    public static String validateSupplier(
            @Nullable String name,
            @Nullable String mobile,
            @Nullable String email,
            @Nullable String gstin) {
        if (!ValidationUtils.isNotBlank(name)) {
            return "Supplier name is required.";
        }
        if (!ValidationUtils.isValidPhone(mobile)) {
            return "Please enter a valid 10-digit mobile number.";
        }
        if (ValidationUtils.isNotBlank(email) && !ValidationUtils.isValidEmail(email)) {
            return "Please enter a valid email address.";
        }
        if (ValidationUtils.isNotBlank(gstin) && !ValidationUtils.isValidGstin(gstin)) {
            return "Please enter a valid 15-character GSTIN.";
        }
        return null;
    }
}
