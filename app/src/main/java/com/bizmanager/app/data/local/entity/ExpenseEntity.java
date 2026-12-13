package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Local Room entity mirroring businesses/{businessId}/expenses/{expenseId}.
 */
@Entity(
        tableName = "expenses",
        indices = {
                @Index(value = {"businessId", "expenseDate"}),
                @Index(value = {"businessId", "isActive"})
        }
)
public class ExpenseEntity {

    @PrimaryKey
    @NonNull
    private String expenseId;

    @NonNull
    private String businessId;

    @NonNull
    private String category;

    @NonNull
    private String title;

    private long amountMinor;

    @NonNull
    private String paymentMode;

    private long expenseDate;

    @Nullable
    private String notes;

    private boolean isActive;

    @NonNull
    private String createdBy;

    private long createdAt;
    private long updatedAt;

    public ExpenseEntity(
            @NonNull String expenseId,
            @NonNull String businessId,
            @NonNull String category,
            @NonNull String title,
            long amountMinor,
            @NonNull String paymentMode,
            long expenseDate,
            @Nullable String notes,
            boolean isActive,
            @NonNull String createdBy,
            long createdAt,
            long updatedAt) {
        this.expenseId = expenseId;
        this.businessId = businessId;
        this.category = category;
        this.title = title;
        this.amountMinor = amountMinor;
        this.paymentMode = paymentMode;
        this.expenseDate = expenseDate;
        this.notes = notes;
        this.isActive = isActive;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @NonNull public String getExpenseId() { return expenseId; }
    @NonNull public String getBusinessId() { return businessId; }
    @NonNull public String getCategory() { return category; }
    @NonNull public String getTitle() { return title; }
    public long getAmountMinor() { return amountMinor; }
    @NonNull public String getPaymentMode() { return paymentMode; }
    public long getExpenseDate() { return expenseDate; }
    @Nullable public String getNotes() { return notes; }
    public boolean isActive() { return isActive; }
    @NonNull public String getCreatedBy() { return createdBy; }
    public long getCreatedAt() { return createdAt; }
    public long getUpdatedAt() { return updatedAt; }
}
