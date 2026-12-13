package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

/**
 * Local Room entity representing a single line item on a PurchaseEntity.
 */
@Entity(
        tableName = "purchase_items",
        indices = {
                @Index(value = {"businessId", "purchaseId"}),
                @Index(value = {"businessId", "productId"})
        }
)
public class PurchaseItemEntity {

    @PrimaryKey
    @NonNull
    private String itemId;

    @NonNull
    private String purchaseId;

    @NonNull
    private String businessId;

    @NonNull
    private String productId;

    @NonNull
    private String productNameSnapshot;

    @NonNull
    private String unitSnapshot;

    @NonNull
    private BigDecimal quantity;

    private long unitCostMinor;
    private long taxableAmountMinor;

    @NonNull
    private BigDecimal taxRate;

    private long cgstMinor;
    private long sgstMinor;
    private long igstMinor;
    private long totalAmountMinor;

    public PurchaseItemEntity(
            @NonNull String itemId,
            @NonNull String purchaseId,
            @NonNull String businessId,
            @NonNull String productId,
            @NonNull String productNameSnapshot,
            @NonNull String unitSnapshot,
            @NonNull BigDecimal quantity,
            long unitCostMinor,
            long taxableAmountMinor,
            @NonNull BigDecimal taxRate,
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

    @NonNull public String getItemId() { return itemId; }
    @NonNull public String getPurchaseId() { return purchaseId; }
    @NonNull public String getBusinessId() { return businessId; }
    @NonNull public String getProductId() { return productId; }
    @NonNull public String getProductNameSnapshot() { return productNameSnapshot; }
    @NonNull public String getUnitSnapshot() { return unitSnapshot; }
    @NonNull public BigDecimal getQuantity() { return quantity; }
    public long getUnitCostMinor() { return unitCostMinor; }
    public long getTaxableAmountMinor() { return taxableAmountMinor; }
    @NonNull public BigDecimal getTaxRate() { return taxRate; }
    public long getCgstMinor() { return cgstMinor; }
    public long getSgstMinor() { return sgstMinor; }
    public long getIgstMinor() { return igstMinor; }
    public long getTotalAmountMinor() { return totalAmountMinor; }
}
