package com.bizmanager.app.data.remote.dto;

import com.google.firebase.firestore.PropertyName;

public class CustomerDto {
    private String customerId;
    private String businessId;
    private String customerName;
    private String mobileNumber;
    private String email;
    private String billingAddress;
    private String shippingAddress;
    private String gstin;
    private String customerType;
    private long creditLimitMinor;
    private long openingBalanceMinor;
    private long currentBalanceMinor;
    private long totalSalesMinor;
    private long totalPaidMinor;
    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    public CustomerDto() {}

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getBusinessId() { return businessId; }
    public void setBusinessId(String businessId) { this.businessId = businessId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getBillingAddress() { return billingAddress; }
    public void setBillingAddress(String billingAddress) { this.billingAddress = billingAddress; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public String getGstin() { return gstin; }
    public void setGstin(String gstin) { this.gstin = gstin; }

    public String getCustomerType() { return customerType; }
    public void setCustomerType(String customerType) { this.customerType = customerType; }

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

    @PropertyName("isActive")
    public boolean isActive() { return isActive; }
    @PropertyName("isActive")
    public void setActive(boolean active) { isActive = active; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
