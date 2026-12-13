package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

/**
 * Local Room entity mirroring businesses/{businessId}/products/{productId}.
 * Monetary prices stored in integer minor units (long); stock and tax rates in BigDecimal.
 */
@Entity(
        tableName = "products",
        indices = {
                @Index(value = {"businessId", "isActive"}),
                @Index(value = {"businessId", "sku"}),
                @Index(value = {"businessId", "barcode"})
        }
)
public class ProductEntity {

    @PrimaryKey
    @NonNull
    private String productId;

    @NonNull
    private String businessId;

    @NonNull
    private String productName;

    @Nullable
    private String sku;

    @Nullable
    private String barcode;

    @Nullable
    private String categoryId;

    @Nullable
    private String description;

    @Nullable
    private String brand;

    @NonNull
    private String unit;

    private long purchasePriceMinor;
    private long sellingPriceMinor;

    @NonNull
    private BigDecimal taxRate;

    @Nullable
    private String hsnSacCode;

    @NonNull
    private BigDecimal openingStock;

    @NonNull
    private BigDecimal currentStock;

    @NonNull
    private BigDecimal minimumStock;

    @NonNull
    private BigDecimal reorderQuantity;

    @Nullable
    private String imageUrl;

    private boolean trackInventory;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    public ProductEntity(
            @NonNull String productId,
            @NonNull String businessId,
            @NonNull String productName,
            @Nullable String sku,
            @Nullable String barcode,
            @Nullable String categoryId,
            @Nullable String description,
            @Nullable String brand,
            @NonNull String unit,
            long purchasePriceMinor,
            long sellingPriceMinor,
            @NonNull BigDecimal taxRate,
            @Nullable String hsnSacCode,
            @NonNull BigDecimal openingStock,
            @NonNull BigDecimal currentStock,
            @NonNull BigDecimal minimumStock,
            @NonNull BigDecimal reorderQuantity,
            @Nullable String imageUrl,
            boolean trackInventory,
            boolean isActive,
            long createdAt,
            long updatedAt) {
        this.productId = productId;
        this.businessId = businessId;
        this.productName = productName;
        this.sku = sku;
        this.barcode = barcode;
        this.categoryId = categoryId;
        this.description = description;
        this.brand = brand;
        this.unit = unit;
        this.purchasePriceMinor = purchasePriceMinor;
        this.sellingPriceMinor = sellingPriceMinor;
        this.taxRate = taxRate;
        this.hsnSacCode = hsnSacCode;
        this.openingStock = openingStock;
        this.currentStock = currentStock;
        this.minimumStock = minimumStock;
        this.reorderQuantity = reorderQuantity;
        this.imageUrl = imageUrl;
        this.trackInventory = trackInventory;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @NonNull
    public String getProductId() { return productId; }
    public void setProductId(@NonNull String productId) { this.productId = productId; }

    @NonNull
    public String getBusinessId() { return businessId; }
    public void setBusinessId(@NonNull String businessId) { this.businessId = businessId; }

    @NonNull
    public String getProductName() { return productName; }
    public void setProductName(@NonNull String productName) { this.productName = productName; }

    @Nullable
    public String getSku() { return sku; }
    public void setSku(@Nullable String sku) { this.sku = sku; }

    @Nullable
    public String getBarcode() { return barcode; }
    public void setBarcode(@Nullable String barcode) { this.barcode = barcode; }

    @Nullable
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(@Nullable String categoryId) { this.categoryId = categoryId; }

    @Nullable
    public String getDescription() { return description; }
    public void setDescription(@Nullable String description) { this.description = description; }

    @Nullable
    public String getBrand() { return brand; }
    public void setBrand(@Nullable String brand) { this.brand = brand; }

    @NonNull
    public String getUnit() { return unit; }
    public void setUnit(@NonNull String unit) { this.unit = unit; }

    public long getPurchasePriceMinor() { return purchasePriceMinor; }
    public void setPurchasePriceMinor(long purchasePriceMinor) { this.purchasePriceMinor = purchasePriceMinor; }

    public long getSellingPriceMinor() { return sellingPriceMinor; }
    public void setSellingPriceMinor(long sellingPriceMinor) { this.sellingPriceMinor = sellingPriceMinor; }

    @NonNull
    public BigDecimal getTaxRate() { return taxRate; }
    public void setTaxRate(@NonNull BigDecimal taxRate) { this.taxRate = taxRate; }

    @Nullable
    public String getHsnSacCode() { return hsnSacCode; }
    public void setHsnSacCode(@Nullable String hsnSacCode) { this.hsnSacCode = hsnSacCode; }

    @NonNull
    public BigDecimal getOpeningStock() { return openingStock; }
    public void setOpeningStock(@NonNull BigDecimal openingStock) { this.openingStock = openingStock; }

    @NonNull
    public BigDecimal getCurrentStock() { return currentStock; }
    public void setCurrentStock(@NonNull BigDecimal currentStock) { this.currentStock = currentStock; }

    @NonNull
    public BigDecimal getMinimumStock() { return minimumStock; }
    public void setMinimumStock(@NonNull BigDecimal minimumStock) { this.minimumStock = minimumStock; }

    @NonNull
    public BigDecimal getReorderQuantity() { return reorderQuantity; }
    public void setReorderQuantity(@NonNull BigDecimal reorderQuantity) { this.reorderQuantity = reorderQuantity; }

    @Nullable
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(@Nullable String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isTrackInventory() { return trackInventory; }
    public void setTrackInventory(boolean trackInventory) { this.trackInventory = trackInventory; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public boolean isLowStock() {
        return trackInventory && currentStock.compareTo(minimumStock) <= 0;
    }
}
