package com.bizmanager.app.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

/**
 * Firestore DTO for businesses/{businessId}/invoices/{invoiceId}.
 */
public class InvoiceDto {

    public String invoiceId;
    public String businessId;
    public String invoiceNumber;
    @Nullable public String customerId;
    public String customerNameSnapshot;
    @Nullable public String customerGstinSnapshot;
    @Nullable public String placeOfSupplyState;
    @Nullable public String businessStateSnapshot;
    public boolean isInterState;
    public boolean isTaxInclusive;
    public long invoiceDate;
    public long dueDate;
    public long subtotalMinor;
    public long discountMinor;
    public long taxableAmountMinor;
    public long cgstMinor;
    public long sgstMinor;
    public long igstMinor;
    public long totalTaxMinor;
    public long roundOffMinor;
    public long grandTotalMinor;
    public long paidAmountMinor;
    public long balanceDueMinor;
    public String paymentStatus;
    public String paymentMode;
    @Nullable public String notes;
    public String createdBy;
    public long createdAt;
    public long updatedAt;
    @Nullable public List<InvoiceItemDto> items;

    public InvoiceDto() {
        // Required for Firestore deserialization
    }

    public InvoiceDto(
            @NonNull String invoiceId,
            @NonNull String businessId,
            @NonNull String invoiceNumber,
            @Nullable String customerId,
            @NonNull String customerNameSnapshot,
            @Nullable String customerGstinSnapshot,
            @Nullable String placeOfSupplyState,
            @Nullable String businessStateSnapshot,
            boolean isInterState,
            boolean isTaxInclusive,
            long invoiceDate,
            long dueDate,
            long subtotalMinor,
            long discountMinor,
            long taxableAmountMinor,
            long cgstMinor,
            long sgstMinor,
            long igstMinor,
            long totalTaxMinor,
            long roundOffMinor,
            long grandTotalMinor,
            long paidAmountMinor,
            long balanceDueMinor,
            @NonNull String paymentStatus,
            @NonNull String paymentMode,
            @Nullable String notes,
            @NonNull String createdBy,
            long createdAt,
            long updatedAt,
            @Nullable List<InvoiceItemDto> items) {
        this.invoiceId = invoiceId;
        this.businessId = businessId;
        this.invoiceNumber = invoiceNumber;
        this.customerId = customerId;
        this.customerNameSnapshot = customerNameSnapshot;
        this.customerGstinSnapshot = customerGstinSnapshot;
        this.placeOfSupplyState = placeOfSupplyState;
        this.businessStateSnapshot = businessStateSnapshot;
        this.isInterState = isInterState;
        this.isTaxInclusive = isTaxInclusive;
        this.invoiceDate = invoiceDate;
        this.dueDate = dueDate;
        this.subtotalMinor = subtotalMinor;
        this.discountMinor = discountMinor;
        this.taxableAmountMinor = taxableAmountMinor;
        this.cgstMinor = cgstMinor;
        this.sgstMinor = sgstMinor;
        this.igstMinor = igstMinor;
        this.totalTaxMinor = totalTaxMinor;
        this.roundOffMinor = roundOffMinor;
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
