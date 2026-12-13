package com.bizmanager.app.data.remote.dto;

import androidx.annotation.NonNull;

/**
 * Firestore DTO for purchase line items.
 */
public class PurchaseItemDto {

    public String itemId;
    public String purchaseId;
    public String businessId;
    public String productId;
    public String productNameSnapshot;
    public String unitSnapshot;
    public String quantity;
    public long unitCostMinor;
    public long taxableAmountMinor;
    public String taxRate;
    public long cgstMinor;
    public long sgstMinor;
    public long igstMinor;
    public long totalAmountMinor;

    public PurchaseItemDto() {
        // Required for Firestore deserialization
    }

    public PurchaseItemDto(
            @NonNull String itemId,
            @NonNull String purchaseId,
            @NonNull String businessId,
            @NonNull String productId,
            @NonNull String productNameSnapshot,
            @NonNull String unitSnapshot,
            @NonNull String quantity,
            long unitCostMinor,
            long taxableAmountMinor,
            @NonNull String taxRate,
            long cgstMinor,
            long sgstMinor,
            long igstMinor,
            long totalAmountMinor) {
        this.itemId = itemId;
        this.purchaseId = purchaseId;
        this.businessId = businessId;
        this.productId = productId;
        this.productNameSnapshot = productNameSnapshot;
        this.unitSnapshot = unitSnapshot;
        this.quantity = quantity;
        this.unitCostMinor = unitCostMinor;
        this.taxableAmountMinor = taxableAmountMinor;
        this.taxRate = taxRate;
        this.cgstMinor = cgstMinor;
        this.sgstMinor = sgstMinor;
        this.igstMinor = igstMinor;
        this.totalAmountMinor = totalAmountMinor;
    }
}
