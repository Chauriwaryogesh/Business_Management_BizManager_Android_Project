package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

/**
 * Local Room entity representing a single line item on an InvoiceEntity.
 */
@Entity(
        tableName = "invoice_items",
        indices = {
                @Index(value = {"businessId", "invoiceId"}),
                @Index(value = {"businessId", "productId"})
        }
)
public class InvoiceItemEntity {

    @PrimaryKey
    @NonNull
    private String itemId;

    @NonNull
    private String invoiceId;

    @NonNull
    private String businessId;

    @NonNull
    private String productId;

    @NonNull
    private String productNameSnapshot;

    @Nullable
    private String hsnSacCode;

    @NonNull
    private String unitSnapshot;

    @NonNull
    private BigDecimal quantity;

    private long unitPriceMinor;
    private long discountMinor;
    private long taxableAmountMinor;

    @NonNull
    private BigDecimal taxRate;

    private long cgstMinor;
    private long sgstMinor;
    private long igstMinor;
    private long totalAmountMinor;

    public InvoiceItemEntity(
            @NonNull String itemId,
            @NonNull String invoiceId,
            @NonNull String businessId,
            @NonNull String productId,
            @NonNull String productNameSnapshot,
            @Nullable String hsnSacCode,
            @NonNull String unitSnapshot,
            @NonNull BigDecimal quantity,
            long unitPriceMinor,
            long discountMinor,
            long taxableAmountMinor,
            @NonNull BigDecimal taxRate,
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

    @NonNull public String getItemId() { return itemId; }
    @NonNull public String getInvoiceId() { return invoiceId; }
    @NonNull public String getBusinessId() { return businessId; }
    @NonNull public String getProductId() { return productId; }
    @NonNull public String getProductNameSnapshot() { return productNameSnapshot; }
    @Nullable public String getHsnSacCode() { return hsnSacCode; }
    @NonNull public String getUnitSnapshot() { return unitSnapshot; }
    @NonNull public BigDecimal getQuantity() { return quantity; }
    public long getUnitPriceMinor() { return unitPriceMinor; }
    public long getDiscountMinor() { return discountMinor; }
    public long getTaxableAmountMinor() { return taxableAmountMinor; }
    @NonNull public BigDecimal getTaxRate() { return taxRate; }
    public long getCgstMinor() { return cgstMinor; }
    public long getSgstMinor() { return sgstMinor; }
    public long getIgstMinor() { return igstMinor; }
    public long getTotalAmountMinor() { return totalAmountMinor; }
}
