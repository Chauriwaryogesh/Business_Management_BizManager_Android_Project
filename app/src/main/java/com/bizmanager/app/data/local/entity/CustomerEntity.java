package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Local Room entity mirroring businesses/{businessId}/customers/{customerId}.
 */
@Entity(
        tableName = "customers",
        indices = {
                @Index(value = {"businessId", "isActive"}),
                @Index(value = {"businessId", "mobileNumber"})
        }
)
public class CustomerEntity {

    @PrimaryKey
    @NonNull
    private String customerId;

    @NonNull
    private String businessId;

    @NonNull
    private String customerName;

    @NonNull
    private String mobileNumber;

    @Nullable
    private String email;

    @Nullable
    private String billingAddress;

    @Nullable
    private String shippingAddress;

    @Nullable
    private String gstin;

    @NonNull
    private String customerType;

    private long creditLimitMinor;
    private long openingBalanceMinor;
    private long currentBalanceMinor;
    private long totalSalesMinor;
    private long totalPaidMinor;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    public CustomerEntity(
            @NonNull String customerId,
            @NonNull String businessId,
            @NonNull String customerName,
            @NonNull String mobileNumber,
            @Nullable String email,
            @Nullable String billingAddress,
            @Nullable String shippingAddress,
            @Nullable String gstin,
            @NonNull String customerType,
            long creditLimitMinor,
            long openingBalanceMinor,
            long currentBalanceMinor,
            long totalSalesMinor,
            long totalPaidMinor,
            boolean isActive,
            long createdAt,
            long updatedAt) {
        this.customerId = customerId;
        this.businessId = businessId;
        this.customerName = customerName;
        this.mobileNumber = mobileNumber;
        this.email = email;
        this.billingAddress = billingAddress;
        this.shippingAddress = shippingAddress;
        this.gstin = gstin;
        this.customerType = customerType;
        this.creditLimitMinor = creditLimitMinor;
        this.openingBalanceMinor = openingBalanceMinor;
        this.currentBalanceMinor = currentBalanceMinor;
        this.totalSalesMinor = totalSalesMinor;
        this.totalPaidMinor = totalPaidMinor;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @NonNull public String getCustomerId() { return customerId; }
    public void setCustomerId(@NonNull String customerId) { this.customerId = customerId; }

    @NonNull public String getBusinessId() { return businessId; }
    public void setBusinessId(@NonNull String businessId) { this.businessId = businessId; }

    @NonNull public String getCustomerName() { return customerName; }
    public void setCustomerName(@NonNull String customerName) { this.customerName = customerName; }

    @NonNull public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(@NonNull String mobileNumber) { this.mobileNumber = mobileNumber; }

    @Nullable public String getEmail() { return email; }
    public void setEmail(@Nullable String email) { this.email = email; }

    @Nullable public String getBillingAddress() { return billingAddress; }
    public void setBillingAddress(@Nullable String billingAddress) { this.billingAddress = billingAddress; }

    @Nullable public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(@Nullable String shippingAddress) { this.shippingAddress = shippingAddress; }

    @Nullable public String getGstin() { return gstin; }
    public void setGstin(@Nullable String gstin) { this.gstin = gstin; }

    @NonNull public String getCustomerType() { return customerType; }
    public void setCustomerType(@NonNull String customerType) { this.customerType = customerType; }

    public long getCreditLimitMinor() { return creditLimitMinor; }
    public void setCreditLimitMinor(long creditLimitMinor) { this.creditLimitMinor = creditLimitMinor; }

    public long getOpeningBalanceMinor() { return openingBalanceMinor; }
    public void setOpeningBalanceMinor(long openingBalanceMinor) { this.openingBalanceMinor = openingBalanceMinor; }

    public long getCurrentBalanceMinor() { return currentBalanceMinor; }
    public void setCurrentBalanceMinor(long currentBalanceMinor) { this.currentBalanceMinor = currentBalanceMinor; }

    public long getTotalSalesMinor() { return totalSalesMinor; }
    public void setTotalSalesMinor(long totalSalesMinor) { this.totalSalesMinor = totalSalesMinor; }

    public long getTotalPaidMinor() { return totalPaidMinor; }
    public void setTotalPaidMinor(long totalPaidMinor) { this.totalPaidMinor = totalPaidMinor; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
