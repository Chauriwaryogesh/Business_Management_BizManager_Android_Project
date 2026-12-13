package com.bizmanager.app.domain.validation;

import androidx.annotation.Nullable;

import com.bizmanager.app.utils.validation.ValidationUtils;

/**
 * Validates operating expense records.
 */
public final class ExpenseValidator {

    private ExpenseValidator() {
    }

    @Nullable
    public static String validateExpense(
            @Nullable String title,
            @Nullable String category,
            long amountMinor) {
        if (!ValidationUtils.isNotBlank(title)) {
            return "Expense title is required.";
        }
        if (!ValidationUtils.isNotBlank(category)) {
            return "Expense category is required.";
        }
        if (amountMinor <= 0L) {
            return "Expense amount must be greater than zero.";
        }
        return null;
    }
}
