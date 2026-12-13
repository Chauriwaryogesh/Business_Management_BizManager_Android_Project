package com.bizmanager.app.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Firestore DTO for businesses/{businessId}/payments/{paymentId}.
 */
public class PaymentDto {

    public String paymentId;
    public String businessId;
    public String direction;
    public String partyType;
    public String partyId;
    public String partyNameSnapshot;
    public String referenceType;
    @Nullable public String referenceId;
    public long amountMinor;
    public String paymentMode;
    @Nullable public String referenceNumber;
    public long paymentDate;
    @Nullable public String notes;
    public String createdBy;
    public long createdAt;
    public long updatedAt;

    public PaymentDto() {
        // Required for Firestore deserialization
    }

    public PaymentDto(
            @NonNull String paymentId,
            @NonNull String businessId,
            @NonNull String direction,
            @NonNull String partyType,
            @NonNull String partyId,
            @NonNull String partyNameSnapshot,
            @NonNull String referenceType,
            @Nullable String referenceId,
            long amountMinor,
            @NonNull String paymentMode,
            @Nullable String referenceNumber,
            long paymentDate,
            @Nullable String notes,
            @NonNull String createdBy,
            long createdAt,
            long updatedAt) {
        this.paymentId = paymentId;
        this.businessId = businessId;
        this.direction = direction;
        this.partyType = partyType;
        this.partyId = partyId;
        this.partyNameSnapshot = partyNameSnapshot;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.amountMinor = amountMinor;
        this.paymentMode = paymentMode;
        this.referenceNumber = referenceNumber;
        this.paymentDate = paymentDate;
        this.notes = notes;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
