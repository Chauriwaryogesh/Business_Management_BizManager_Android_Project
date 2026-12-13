package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

/**
 * Auditable inventory ledger entry mirroring businesses/{businessId}/stockMovements/{movementId}.
 */
@Entity(
        tableName = "stock_movements",
        indices = {
                @Index(value = {"businessId", "productId", "createdAt"}),
                @Index(value = {"businessId", "referenceType", "referenceId"})
        }
)
public class StockMovementEntity {

    @PrimaryKey
    @NonNull
    private String movementId;

    @NonNull
    private String businessId;

    @NonNull
    private String productId;

    @NonNull
    private String productNameSnapshot;

    @NonNull
    private String movementType;

    @NonNull
    private BigDecimal quantity;

    @NonNull
    private BigDecimal previousStock;

    @NonNull
    private BigDecimal newStock;

    @Nullable
    private String referenceType;

    @Nullable
    private String referenceId;

    @Nullable
    private String notes;

    @NonNull
    private String createdBy;

    private long createdAt;

    public StockMovementEntity(
            @NonNull String movementId,
            @NonNull String businessId,
            @NonNull String productId,
            @NonNull String productNameSnapshot,
            @NonNull String movementType,
            @NonNull BigDecimal quantity,
            @NonNull BigDecimal previousStock,
            @NonNull BigDecimal newStock,
            @Nullable String referenceType,
            @Nullable String referenceId,
            @Nullable String notes,
            @NonNull String createdBy,
            long createdAt) {
        this.movementId = movementId;
        this.businessId = businessId;
        this.productId = productId;
        this.productNameSnapshot = productNameSnapshot;
        this.movementType = movementType;
        this.quantity = quantity;
        this.previousStock = previousStock;
        this.newStock = newStock;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.notes = notes;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    @NonNull
    public String getMovementId() { return movementId; }
    public void setMovementId(@NonNull String movementId) { this.movementId = movementId; }

    @NonNull
    public String getBusinessId() { return businessId; }
    public void setBusinessId(@NonNull String businessId) { this.businessId = businessId; }

    @NonNull
    public String getProductId() { return productId; }
    public void setProductId(@NonNull String productId) { this.productId = productId; }

    @NonNull
    public String getProductNameSnapshot() { return productNameSnapshot; }
    public void setProductNameSnapshot(@NonNull String productNameSnapshot) { this.productNameSnapshot = productNameSnapshot; }

    @NonNull
    public String getMovementType() { return movementType; }
    public void setMovementType(@NonNull String movementType) { this.movementType = movementType; }

    @NonNull
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(@NonNull BigDecimal quantity) { this.quantity = quantity; }

    @NonNull
    public BigDecimal getPreviousStock() { return previousStock; }
    public void setPreviousStock(@NonNull BigDecimal previousStock) { this.previousStock = previousStock; }

    @NonNull
    public BigDecimal getNewStock() { return newStock; }
    public void setNewStock(@NonNull BigDecimal newStock) { this.newStock = newStock; }

    @Nullable
    public String getReferenceType() { return referenceType; }
    public void setReferenceType(@Nullable String referenceType) { this.referenceType = referenceType; }

    @Nullable
    public String getReferenceId() { return referenceId; }
    public void setReferenceId(@Nullable String referenceId) { this.referenceId = referenceId; }

    @Nullable
    public String getNotes() { return notes; }
    public void setNotes(@Nullable String notes) { this.notes = notes; }

    @NonNull
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(@NonNull String createdBy) { this.createdBy = createdBy; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
