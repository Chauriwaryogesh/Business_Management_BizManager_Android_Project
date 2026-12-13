package com.bizmanager.app.data.remote.dto;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Firestore DTO for businesses/{businessId}/expenses/{expenseId}.
 */
public class ExpenseDto {

    public String expenseId;
    public String businessId;
    public String category;
    public String title;
    public long amountMinor;
    public String paymentMode;
    public long expenseDate;
    @Nullable public String notes;
    public boolean isActive;
    public String createdBy;
    public long createdAt;
    public long updatedAt;

    public ExpenseDto() {
        // Required for Firestore deserialization
    }

    public ExpenseDto(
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
}
