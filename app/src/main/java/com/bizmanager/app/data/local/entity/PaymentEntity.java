package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Local Room entity mirroring businesses/{businessId}/payments/{paymentId}.
 * Covers both Customer Receipts (IN) and Supplier Payouts (OUT).
 */
@Entity(
        tableName = "payments",
        indices = {
                @Index(value = {"businessId", "paymentDate"}),
                @Index(value = {"businessId", "partyType", "partyId"})
        }
)
public class PaymentEntity {

    @PrimaryKey
    @NonNull
    private String paymentId;

    @NonNull
    private String businessId;

    @NonNull
    private String direction; // IN or OUT

    @NonNull
    private String partyType; // CUSTOMER or SUPPLIER

    @NonNull
    private String partyId;

    @NonNull
    private String partyNameSnapshot;

    @NonNull
    private String referenceType; // INVOICE, PURCHASE, ON_ACCOUNT

    @Nullable
    private String referenceId;

    private long amountMinor;

    @NonNull
    private String paymentMode;

    @Nullable
    private String referenceNumber;

    private long paymentDate;

    @Nullable
    private String notes;

    @NonNull
    private String createdBy;

    private long createdAt;
    private long updatedAt;

    public PaymentEntity(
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

    @NonNull public String getPaymentId() { return paymentId; }
    @NonNull public String getBusinessId() { return businessId; }
    @NonNull public String getDirection() { return direction; }
    @NonNull public String getPartyType() { return partyType; }
    @NonNull public String getPartyId() { return partyId; }
    @NonNull public String getPartyNameSnapshot() { return partyNameSnapshot; }
    @NonNull public String getReferenceType() { return referenceType; }
    @Nullable public String getReferenceId() { return referenceId; }
    public long getAmountMinor() { return amountMinor; }
    @NonNull public String getPaymentMode() { return paymentMode; }
    @Nullable public String getReferenceNumber() { return referenceNumber; }
    public long getPaymentDate() { return paymentDate; }
    @Nullable public String getNotes() { return notes; }
    @NonNull public String getCreatedBy() { return createdBy; }
    public long getCreatedAt() { return createdAt; }
    public long getUpdatedAt() { return updatedAt; }
}
