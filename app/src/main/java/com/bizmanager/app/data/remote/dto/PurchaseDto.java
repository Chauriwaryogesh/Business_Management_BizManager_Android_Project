package com.bizmanager.app.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/**
 * Firestore DTO for businesses/{businessId}/purchases/{purchaseId}.
 */
public class PurchaseDto {

    public String purchaseId;
    public String businessId;
    public String purchaseNumber;
    public String supplierId;
    public String supplierNameSnapshot;
    @Nullable public String supplierGstinSnapshot;
    public boolean isInterState;
    public long purchaseDate;
    public long subtotalMinor;
    public long taxableAmountMinor;
    public long cgstMinor;
    public long sgstMinor;
    public long igstMinor;
    public long totalTaxMinor;
    public long grandTotalMinor;
    public long paidAmountMinor;
    public long balanceDueMinor;
    public String paymentStatus;
    public String paymentMode;
    @Nullable public String notes;
    public String createdBy;
    public long createdAt;
    public long updatedAt;
    @Nullable public List<PurchaseItemDto> items;

    public PurchaseDto() {
        // Required for Firestore deserialization
    }

    public PurchaseDto(
            @NonNull String purchaseId,
            @NonNull String businessId,
            @NonNull String purchaseNumber,
            @NonNull String supplierId,
            @NonNull String supplierNameSnapshot,
            @Nullable String supplierGstinSnapshot,
            boolean isInterState,
            long purchaseDate,
            long subtotalMinor,
            long taxableAmountMinor,
            long cgstMinor,
            long sgstMinor,
            long igstMinor,
            long totalTaxMinor,
            long grandTotalMinor,
            long paidAmountMinor,
            long balanceDueMinor,
            @NonNull String paymentStatus,
            @NonNull String paymentMode,
            @Nullable String notes,
            @NonNull String createdBy,
            long createdAt,
            long updatedAt,
            @Nullable List<PurchaseItemDto> items) {
        this.purchaseId = purchaseId;
        this.businessId = businessId;
        this.purchaseNumber = purchaseNumber;
        this.supplierId = supplierId;
        this.supplierNameSnapshot = supplierNameSnapshot;
        this.supplierGstinSnapshot = supplierGstinSnapshot;
        this.isInterState = isInterState;
        this.purchaseDate = purchaseDate;
        this.subtotalMinor = subtotalMinor;
        this.taxableAmountMinor = taxableAmountMinor;
        this.cgstMinor = cgstMinor;
        this.sgstMinor = sgstMinor;
        this.igstMinor = igstMinor;
        this.totalTaxMinor = totalTaxMinor;
        this.grandTotalMinor = grandTotalMinor;
        this.paidAmountMinor = paidAmountMinor;
        this.balanceDueMinor = balanceDueMinor;
        this.paymentStatus = paymentStatus;
        this.paymentMode = paymentMode;
        this.notes = notes;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.items = items;
    }
}
