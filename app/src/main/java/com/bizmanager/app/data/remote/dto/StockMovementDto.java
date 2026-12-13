package com.bizmanager.app.data.remote.dto;

public class StockMovementDto {
    private String movementId;
    private String businessId;
    private String productId;
    private String productNameSnapshot;
    private String movementType;
    private String quantity;
    private String previousStock;
    private String newStock;
    private String referenceType;
    private String referenceId;
    private String notes;
    private String createdBy;
    private long createdAt;

    public StockMovementDto() {}

    public String getMovementId() { return movementId; }
    public void setMovementId(String movementId) { this.movementId = movementId; }

    public String getBusinessId() { return businessId; }
    public void setBusinessId(String businessId) { this.businessId = businessId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getProductNameSnapshot() { return productNameSnapshot; }
    public void setProductNameSnapshot(String productNameSnapshot) { this.productNameSnapshot = productNameSnapshot; }

    public String getMovementType() { return movementType; }
    public void setMovementType(String movementType) { this.movementType = movementType; }

    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }

    public String getPreviousStock() { return previousStock; }
    public void setPreviousStock(String previousStock) { this.previousStock = previousStock; }

    public String getNewStock() { return newStock; }
    public void setNewStock(String newStock) { this.newStock = newStock; }

    public String getReferenceType() { return referenceType; }
    public void setReferenceType(String referenceType) { this.referenceType = referenceType; }

    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
