package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Local Room entity mirroring businesses/{businessId}/suppliers/{supplierId}.
 */
@Entity(
        tableName = "suppliers",
        indices = {
                @Index(value = {"businessId", "isActive"}),
                @Index(value = {"businessId", "mobileNumber"})
        }
)
public class SupplierEntity {

    @PrimaryKey
    @NonNull
    private String supplierId;

    @NonNull
    private String businessId;

    @NonNull
    private String supplierName;

    @Nullable
    private String contactPerson;

    @NonNull
    private String mobileNumber;

    @Nullable
    private String email;

    @Nullable
    private String address;

    @Nullable
    private String gstin;

    private long openingBalanceMinor;
    private long currentBalanceMinor;
    private long totalPurchasesMinor;
    private long totalPaidMinor;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    public SupplierEntity(
            @NonNull String supplierId,
            @NonNull String businessId,
            @NonNull String supplierName,
            @Nullable String contactPerson,
            @NonNull String mobileNumber,
            @Nullable String email,
            @Nullable String address,
            @Nullable String gstin,
            long openingBalanceMinor,
            long currentBalanceMinor,
            long totalPurchasesMinor,
            long totalPaidMinor,
            boolean isActive,
            long createdAt,
            long updatedAt) {
        this.supplierId = supplierId;
        this.businessId = businessId;
        this.supplierName = supplierName;
        this.contactPerson = contactPerson;
        this.mobileNumber = mobileNumber;
        this.email = email;
        this.address = address;
        this.gstin = gstin;
        this.openingBalanceMinor = openingBalanceMinor;
        this.currentBalanceMinor = currentBalanceMinor;
        this.totalPurchasesMinor = totalPurchasesMinor;
        this.totalPaidMinor = totalPaidMinor;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @NonNull public String getSupplierId() { return supplierId; }
    public void setSupplierId(@NonNull String supplierId) { this.supplierId = supplierId; }

    @NonNull public String getBusinessId() { return businessId; }
    public void setBusinessId(@NonNull String businessId) { this.businessId = businessId; }

    @NonNull public String getSupplierName() { return supplierName; }
    public void setSupplierName(@NonNull String supplierName) { this.supplierName = supplierName; }

    @Nullable public String getContactPerson() { return contactPerson; }
    public void setContactPerson(@Nullable String contactPerson) { this.contactPerson = contactPerson; }

    @NonNull public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(@NonNull String mobileNumber) { this.mobileNumber = mobileNumber; }

    @Nullable public String getEmail() { return email; }
    public void setEmail(@Nullable String email) { this.email = email; }

    @Nullable public String getAddress() { return address; }
    public void setAddress(@Nullable String address) { this.address = address; }

    @Nullable public String getGstin() { return gstin; }
    public void setGstin(@Nullable String gstin) { this.gstin = gstin; }

    public long getOpeningBalanceMinor() { return openingBalanceMinor; }
    public void setOpeningBalanceMinor(long openingBalanceMinor) { this.openingBalanceMinor = openingBalanceMinor; }

    public long getCurrentBalanceMinor() { return currentBalanceMinor; }
    public void setCurrentBalanceMinor(long currentBalanceMinor) { this.currentBalanceMinor = currentBalanceMinor; }

    public long getTotalPurchasesMinor() { return totalPurchasesMinor; }
    public void setTotalPurchasesMinor(long totalPurchasesMinor) { this.totalPurchasesMinor = totalPurchasesMinor; }

    public long getTotalPaidMinor() { return totalPaidMinor; }
    public void setTotalPaidMinor(long totalPaidMinor) { this.totalPaidMinor = totalPaidMinor; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
