package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Local Room entity mirroring businesses/{businessId}/categories/{categoryId}.
 */
@Entity(
        tableName = "categories",
        indices = {@Index(value = {"businessId", "categoryName"})}
)
public class CategoryEntity {

    @PrimaryKey
    @NonNull
    private String categoryId;

    @NonNull
    private String businessId;

    @NonNull
    private String categoryName;

    @Nullable
    private String description;

    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    public CategoryEntity(
            @NonNull String categoryId,
            @NonNull String businessId,
            @NonNull String categoryName,
            @Nullable String description,
            boolean isActive,
            long createdAt,
            long updatedAt) {
        this.categoryId = categoryId;
        this.businessId = businessId;
        this.categoryName = categoryName;
        this.description = description;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @NonNull
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(@NonNull String categoryId) { this.categoryId = categoryId; }

    @NonNull
    public String getBusinessId() { return businessId; }
    public void setBusinessId(@NonNull String businessId) { this.businessId = businessId; }

    @NonNull
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(@NonNull String categoryName) { this.categoryName = categoryName; }

    @Nullable
    public String getDescription() { return description; }
    public void setDescription(@Nullable String description) { this.description = description; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
