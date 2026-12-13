package com.bizmanager.app.data.remote.dto;

import com.google.firebase.firestore.PropertyName;

public class ProductDto {
    private String productId;
    private String businessId;
    private String productName;
    private String sku;
    private String barcode;
    private String categoryId;
    private String description;
    private String brand;
    private String unit;
    private long purchasePriceMinor;
    private long sellingPriceMinor;
    private String taxRate;
    private String hsnSacCode;
    private String openingStock;
    private String currentStock;
    private String minimumStock;
    private String reorderQuantity;
    private String imageUrl;
    private boolean trackInventory;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    public ProductDto() {}

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getBusinessId() { return businessId; }
    public void setBusinessId(String businessId) { this.businessId = businessId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public long getPurchasePriceMinor() { return purchasePriceMinor; }
    public void setPurchasePriceMinor(long purchasePriceMinor) { this.purchasePriceMinor = purchasePriceMinor; }

    public long getSellingPriceMinor() { return sellingPriceMinor; }
    public void setSellingPriceMinor(long sellingPriceMinor) { this.sellingPriceMinor = sellingPriceMinor; }

    public String getTaxRate() { return taxRate; }
    public void setTaxRate(String taxRate) { this.taxRate = taxRate; }

    public String getHsnSacCode() { return hsnSacCode; }
    public void setHsnSacCode(String hsnSacCode) { this.hsnSacCode = hsnSacCode; }

    public String getOpeningStock() { return openingStock; }
    public void setOpeningStock(String openingStock) { this.openingStock = openingStock; }

    public String getCurrentStock() { return currentStock; }
    public void setCurrentStock(String currentStock) { this.currentStock = currentStock; }

    public String getMinimumStock() { return minimumStock; }
    public void setMinimumStock(String minimumStock) { this.minimumStock = minimumStock; }

    public String getReorderQuantity() { return reorderQuantity; }
    public void setReorderQuantity(String reorderQuantity) { this.reorderQuantity = reorderQuantity; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isTrackInventory() { return trackInventory; }
    public void setTrackInventory(boolean trackInventory) { this.trackInventory = trackInventory; }

    @PropertyName("isActive")
    public boolean isActive() { return isActive; }
    @PropertyName("isActive")
    public void setActive(boolean active) { isActive = active; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
