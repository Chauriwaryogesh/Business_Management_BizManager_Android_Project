package com.bizmanager.app.utils.validation;

import androidx.annotation.Nullable;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Centralized input validation rules for business entities, tax IDs, and financials.
 */
public final class ValidationUtils {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    // 10-digit Indian mobile number or E.164 international format
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^(\\+?\\d{1,3}[- ]?)?\\d{10}$"
    );

    // Standard 15-character Indian GSTIN format: 2 digits state + 5 alpha + 4 digits + 1 alpha + 1 alphanumeric + Z + 1 alphanumeric
    private static final Pattern GSTIN_PATTERN = Pattern.compile(
            "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$"
    );

    private static final Pattern SKU_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._-]{2,32}$"
    );

    private ValidationUtils() {
        // Prevent instantiation
    }

    public static boolean isNotBlank(@Nullable String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidEmail(@Nullable String email) {
        return isNotBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(@Nullable String phone) {
        if (!isNotBlank(phone)) {
            return false;
        }
        String normalized = phone.trim().replaceAll("\\s+", "");
        return PHONE_PATTERN.matcher(normalized).matches();
    }

    public static boolean isValidGstin(@Nullable String gstin) {
        if (!isNotBlank(gstin)) {
            return false;
        }
        return GSTIN_PATTERN.matcher(gstin.trim().toUpperCase()).matches();
    }

    public static boolean isValidSku(@Nullable String sku) {
        return isNotBlank(sku) && SKU_PATTERN.matcher(sku.trim()).matches();
    }

    public static boolean isNonNegative(long minorUnits) {
        return minorUnits >= 0L;
    }

    public static boolean isPositive(@Nullable BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    public static boolean isValidTaxRate(@Nullable BigDecimal taxRate) {
        return taxRate != null
                && taxRate.compareTo(BigDecimal.ZERO) >= 0
                && taxRate.compareTo(new BigDecimal("100")) <= 0;
    }
}
