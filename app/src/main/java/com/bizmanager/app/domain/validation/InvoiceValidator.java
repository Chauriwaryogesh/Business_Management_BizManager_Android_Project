package com.bizmanager.app.domain.validation;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bizmanager.app.utils.constants.AppConstants;

import java.math.BigDecimal;
import java.util.List;

/**
 * Validates invoice drafts before atomic persistence.
 */
public final class InvoiceValidator {

    private InvoiceValidator() {
    }

    public static final class LineInput {
        @NonNull public final String productId;
        @NonNull public final String productName;
        @NonNull public final BigDecimal quantity;
        public final long unitPriceMinor;
        public final long discountMinor;

        public LineInput(
                @NonNull String productId,
                @NonNull String productName,
                @NonNull BigDecimal quantity,
                long unitPriceMinor,
                long discountMinor) {
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPriceMinor = unitPriceMinor;
            this.discountMinor = discountMinor;
        }
    }

    @Nullable
    public static String validateInvoice(
            @NonNull List<LineInput> lines,
            @Nullable String customerId,
            @NonNull String paymentMode,
            long paidAmountMinor,
            long grandTotalMinor) {
        if (lines.isEmpty()) {
            return "Add at least one product to create an invoice.";
        }
        for (LineInput line : lines) {
            if (line.quantity.compareTo(BigDecimal.ZERO) <= 0) {
                return "Quantity must be greater than zero for " + line.productName + ".";
            }
            if (line.unitPriceMinor < 0L) {
                return "Unit price cannot be negative for " + line.productName + ".";
            }
            if (line.discountMinor < 0L) {
                return "Discount cannot be negative for " + line.productName + ".";
            }
        }
        if (paidAmountMinor < 0L) {
            return "Paid amount cannot be negative.";
        }
        if (paidAmountMinor > grandTotalMinor) {
            return "Paid amount cannot exceed the invoice grand total.";
        }
        boolean hasBalanceDue = paidAmountMinor < grandTotalMinor;
        if ((AppConstants.PAY_CREDIT.equals(paymentMode) || hasBalanceDue)
                && (customerId == null || customerId.trim().isEmpty())) {
            return "Select a customer for credit or partial-payment invoices.";
        }
        return null;
    }
}
