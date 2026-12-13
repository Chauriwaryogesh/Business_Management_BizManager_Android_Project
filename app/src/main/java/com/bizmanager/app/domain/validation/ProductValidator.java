package com.bizmanager.app.domain.validation;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bizmanager.app.utils.validation.ValidationUtils;

import java.math.BigDecimal;

/**
 * Centralized validation for Product creation and editing.
 */
public final class ProductValidator {

    private ProductValidator() {
    }

    @Nullable
    public static String validate(
            @Nullable String productName,
            @Nullable String sku,
            @Nullable String unit,
            long purchasePriceMinor,
            long sellingPriceMinor,
            @Nullable BigDecimal taxRate,
            @Nullable BigDecimal currentStock,
            @Nullable BigDecimal minimumStock) {

        if (!ValidationUtils.isNotBlank(productName)) {
            return "Product name is required.";
        }
        if (ValidationUtils.isNotBlank(sku) && !ValidationUtils.isValidSku(sku)) {
            return "SKU must be 2–32 alphanumeric characters (., _, - allowed).";
        }
        if (!ValidationUtils.isNotBlank(unit)) {
            return "Unit is required (e.g., pcs, kg, box).";
        }
        if (!ValidationUtils.isNonNegative(purchasePriceMinor)) {
            return "Purchase price cannot be negative.";
        }
        if (!ValidationUtils.isNonNegative(sellingPriceMinor)) {
            return "Selling price cannot be negative.";
        }
        if (!ValidationUtils.isValidTaxRate(taxRate)) {
            return "Tax rate must be between 0% and 100%.";
        }
        if (currentStock == null || currentStock.compareTo(BigDecimal.ZERO) < 0) {
            return "Stock quantity cannot be negative.";
        }
        if (minimumStock == null || minimumStock.compareTo(BigDecimal.ZERO) < 0) {
            return "Minimum stock cannot be negative.";
        }
        return null;
    }
}
