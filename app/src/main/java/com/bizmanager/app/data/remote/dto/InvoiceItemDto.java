package com.bizmanager.app.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Firestore DTO for invoice line items.
 */
public class InvoiceItemDto {

    public String itemId;
    public String invoiceId;
    public String businessId;
    public String productId;
    public String productNameSnapshot;
    @Nullable public String hsnSacCode;
    public String unitSnapshot;
    public String quantity;
    public long unitPriceMinor;
    public long discountMinor;
    public long taxableAmountMinor;
    public String taxRate;
    public long cgstMinor;
    public long sgstMinor;
    public long igstMinor;
    public long totalAmountMinor;

    public InvoiceItemDto() {
        // Required for Firestore deserialization
    }

    public InvoiceItemDto(
            @NonNull String itemId,
            @NonNull String invoiceId,
            @NonNull String businessId,
            @NonNull String productId,
            @NonNull String productNameSnapshot,
            @Nullable String hsnSacCode,
            @NonNull String unitSnapshot,
            @NonNull String quantity,
            long unitPriceMinor,
            long discountMinor,
            long taxableAmountMinor,
            @NonNull String taxRate,
            long cgstMinor,
            long sgstMinor,
            long igstMinor,
            long totalAmountMinor) {
        this.itemId = itemId;
        this.invoiceId = invoiceId;
        this.businessId = businessId;
        this.productId = productId;
        this.productNameSnapshot = productNameSnapshot;
        this.hsnSacCode = hsnSacCode;
        this.unitSnapshot = unitSnapshot;
        this.quantity = quantity;
        this.unitPriceMinor = unitPriceMinor;
        this.discountMinor = discountMinor;
        this.taxableAmountMinor = taxableAmountMinor;
        this.taxRate = taxRate;
        this.cgstMinor = cgstMinor;
        this.sgstMinor = sgstMinor;
        this.igstMinor = igstMinor;
        this.totalAmountMinor = totalAmountMinor;
    }
}
