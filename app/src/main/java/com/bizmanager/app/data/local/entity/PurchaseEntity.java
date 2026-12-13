package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Local Room entity mirroring businesses/{businessId}/purchases/{purchaseId}.
 */
@Entity(
        tableName = "purchases",
        indices = {
                @Index(value = {"businessId", "purchaseDate"}),
                @Index(value = {"businessId", "supplierId"})
        }
)
public class PurchaseEntity {

    @PrimaryKey
    @NonNull
    private String purchaseId;

    @NonNull
    private String businessId;

    @NonNull
    private String purchaseNumber;

    @NonNull
    private String supplierId;

    @NonNull
    private String supplierNameSnapshot;

    @Nullable
    private String supplierGstinSnapshot;

    private boolean isInterState;
    private long purchaseDate;
    private long subtotalMinor;
    private long taxableAmountMinor;
    private long cgstMinor;
    private long sgstMinor;
    private long igstMinor;
    private long totalTaxMinor;
    private long grandTotalMinor;
    private long paidAmountMinor;
    private long balanceDueMinor;

    @NonNull
    private String paymentStatus;

    @NonNull
    private String paymentMode;

    @Nullable
    private String notes;

    @NonNull
    private String createdBy;

    private long createdAt;
    private long updatedAt;

    public PurchaseEntity(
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
            long updatedAt) {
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
    }

    @NonNull public String getPurchaseId() { return purchaseId; }
    @NonNull public String getBusinessId() { return businessId; }
    @NonNull public String getPurchaseNumber() { return purchaseNumber; }
    @NonNull public String getSupplierId() { return supplierId; }
    @NonNull public String getSupplierNameSnapshot() { return supplierNameSnapshot; }
    @Nullable public String getSupplierGstinSnapshot() { return supplierGstinSnapshot; }
    public boolean isInterState() { return isInterState; }
    public long getPurchaseDate() { return purchaseDate; }
    public long getSubtotalMinor() { return subtotalMinor; }
    public long getTaxableAmountMinor() { return taxableAmountMinor; }
    public long getCgstMinor() { return cgstMinor; }
    public long getSgstMinor() { return sgstMinor; }
    public long getIgstMinor() { return igstMinor; }
    public long getTotalTaxMinor() { return totalTaxMinor; }
    public long getGrandTotalMinor() { return grandTotalMinor; }
    public long getPaidAmountMinor() { return paidAmountMinor; }
    public long getBalanceDueMinor() { return balanceDueMinor; }
    @NonNull public String getPaymentStatus() { return paymentStatus; }
    @NonNull public String getPaymentMode() { return paymentMode; }
    @Nullable public String getNotes() { return notes; }
    @NonNull public String getCreatedBy() { return createdBy; }
    public long getCreatedAt() { return createdAt; }
    public long getUpdatedAt() { return updatedAt; }

    public void setPaidAmountMinor(long paidAmountMinor) { this.paidAmountMinor = paidAmountMinor; }
    public void setBalanceDueMinor(long balanceDueMinor) { this.balanceDueMinor = balanceDueMinor; }
    public void setPaymentStatus(@NonNull String paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
