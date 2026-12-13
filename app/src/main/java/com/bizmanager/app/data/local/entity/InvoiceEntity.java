package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Local Room entity mirroring businesses/{businessId}/invoices/{invoiceId}.
 * All monetary amounts are stored in integer minor units (long).
 */
@Entity(
        tableName = "invoices",
        indices = {
                @Index(value = {"businessId", "invoiceDate"}),
                @Index(value = {"businessId", "invoiceNumber"}),
                @Index(value = {"businessId", "customerId"})
        }
)
public class InvoiceEntity {

    @PrimaryKey
    @NonNull
    private String invoiceId;

    @NonNull
    private String businessId;

    @NonNull
    private String invoiceNumber;

    @Nullable
    private String customerId;

    @NonNull
    private String customerNameSnapshot;

    @Nullable
    private String customerGstinSnapshot;

    @Nullable
    private String placeOfSupplyState;

    @Nullable
    private String businessStateSnapshot;

    private boolean isInterState;
    private boolean isTaxInclusive;
    private long invoiceDate;
    private long dueDate;

    private long subtotalMinor;
    private long discountMinor;
    private long taxableAmountMinor;
    private long cgstMinor;
    private long sgstMinor;
    private long igstMinor;
    private long totalTaxMinor;
    private long roundOffMinor;
    private long grandTotalMinor;
    private long paidAmountMinor;
    private long balanceDueMinor;

    @NonNull
    private String paymentStatus;

    @NonNull
    private String paymentMode;

    @Nullable
    private String notes;

    @Nullable
    private String pdfLocalPath;

    @NonNull
    private String createdBy;

    private long createdAt;
    private long updatedAt;

    public InvoiceEntity(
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
            @Nullable String pdfLocalPath,
            @NonNull String createdBy,
            long createdAt,
            long updatedAt) {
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
        this.pdfLocalPath = pdfLocalPath;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @NonNull public String getInvoiceId() { return invoiceId; }
    @NonNull public String getBusinessId() { return businessId; }
    @NonNull public String getInvoiceNumber() { return invoiceNumber; }
    @Nullable public String getCustomerId() { return customerId; }
    @NonNull public String getCustomerNameSnapshot() { return customerNameSnapshot; }
    @Nullable public String getCustomerGstinSnapshot() { return customerGstinSnapshot; }
    @Nullable public String getPlaceOfSupplyState() { return placeOfSupplyState; }
    @Nullable public String getBusinessStateSnapshot() { return businessStateSnapshot; }
    public boolean isInterState() { return isInterState; }
    public boolean isTaxInclusive() { return isTaxInclusive; }
    public long getInvoiceDate() { return invoiceDate; }
    public long getDueDate() { return dueDate; }
    public long getSubtotalMinor() { return subtotalMinor; }
    public long getDiscountMinor() { return discountMinor; }
    public long getTaxableAmountMinor() { return taxableAmountMinor; }
    public long getCgstMinor() { return cgstMinor; }
    public long getSgstMinor() { return sgstMinor; }
    public long getIgstMinor() { return igstMinor; }
    public long getTotalTaxMinor() { return totalTaxMinor; }
    public long getRoundOffMinor() { return roundOffMinor; }
    public long getGrandTotalMinor() { return grandTotalMinor; }
    public long getPaidAmountMinor() { return paidAmountMinor; }
    public long getBalanceDueMinor() { return balanceDueMinor; }
    @NonNull public String getPaymentStatus() { return paymentStatus; }
    @NonNull public String getPaymentMode() { return paymentMode; }
    @Nullable public String getNotes() { return notes; }
    @Nullable public String getPdfLocalPath() { return pdfLocalPath; }
    @NonNull public String getCreatedBy() { return createdBy; }
    public long getCreatedAt() { return createdAt; }
    public long getUpdatedAt() { return updatedAt; }

    public void setPaymentStatus(@NonNull String paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setPaidAmountMinor(long paidAmountMinor) { this.paidAmountMinor = paidAmountMinor; }
    public void setBalanceDueMinor(long balanceDueMinor) { this.balanceDueMinor = balanceDueMinor; }
    public void setPdfLocalPath(@Nullable String pdfLocalPath) { this.pdfLocalPath = pdfLocalPath; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
