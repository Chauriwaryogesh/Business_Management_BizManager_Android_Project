package com.bizmanager.app.domain.validation;

import androidx.annotation.Nullable;

import com.bizmanager.app.utils.validation.ValidationUtils;

/**
 * Validates customer receipts and supplier payouts, including allocation bounds.
 */
public final class PaymentValidator {

    private PaymentValidator() {
    }

    @Nullable
    public static String validatePayment(
            @Nullable String partyId,
            long amountMinor,
            @Nullable String referenceId,
            long targetBalanceDueMinor) {
        if (!ValidationUtils.isNotBlank(partyId)) {
            return "Please select a party.";
        }
        if (amountMinor <= 0L) {
            return "Payment amount must be greater than zero.";
        }
        if (ValidationUtils.isNotBlank(referenceId) && amountMinor > targetBalanceDueMinor) {
            return "Payment amount cannot exceed the selected document's balance due.";
        }
        return null;
    }
}
