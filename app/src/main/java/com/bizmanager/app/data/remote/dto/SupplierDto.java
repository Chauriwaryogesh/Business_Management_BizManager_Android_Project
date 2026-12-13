package com.bizmanager.app.data.remote.dto;

import com.google.firebase.firestore.PropertyName;

public class SupplierDto {
    private String supplierId;
    private String businessId;
    private String supplierName;
    private String contactPerson;
    private String mobileNumber;
    private String email;
    private String address;
    private String gstin;
    private long openingBalanceMinor;
    private long currentBalanceMinor;
    private long totalPurchasesMinor;
    private long totalPaidMinor;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    public SupplierDto() {}

    public String getSupplierId() { return supplierId; }
    public void setSupplierId(String supplierId) { this.supplierId = supplierId; }

    public String getBusinessId() { return businessId; }
    public void setBusinessId(String businessId) { this.businessId = businessId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getGstin() { return gstin; }
    public void setGstin(String gstin) { this.gstin = gstin; }

    public long getOpeningBalanceMinor() { return openingBalanceMinor; }
    public void setOpeningBalanceMinor(long openingBalanceMinor) { this.openingBalanceMinor = openingBalanceMinor; }

    public long getCurrentBalanceMinor() { return currentBalanceMinor; }
    public void setCurrentBalanceMinor(long currentBalanceMinor) { this.currentBalanceMinor = currentBalanceMinor; }

    public long getTotalPurchasesMinor() { return totalPurchasesMinor; }
    public void setTotalPurchasesMinor(long totalPurchasesMinor) { this.totalPurchasesMinor = totalPurchasesMinor; }

    public long getTotalPaidMinor() { return totalPaidMinor; }
    public void setTotalPaidMinor(long totalPaidMinor) { this.totalPaidMinor = totalPaidMinor; }

    @PropertyName("isActive")
    public boolean isActive() { return isActive; }
    @PropertyName("isActive")
    public void setActive(boolean active) { isActive = active; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
