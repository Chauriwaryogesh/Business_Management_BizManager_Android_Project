package com.bizmanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Local Room entity mirroring businesses/{businessId} in Firestore.
 * Supports multi-business switching and offline configuration access.
 */
@Entity(
        tableName = "businesses",
        indices = {@Index(value = {"ownerUid"})}
)
public class BusinessEntity {

    @PrimaryKey
    @NonNull
    private String businessId;

    @NonNull
    private String ownerUid;

    @NonNull
    private String businessName;

    @NonNull
    private String businessType;

    @Nullable
    private String email;

    @Nullable
    private String phone;

    @Nullable
    private String address;

    @Nullable
    private String city;

    @Nullable
    private String state;

    @Nullable
    private String country;

    @Nullable
    private String postalCode;

    @Nullable
    private String gstin;

    @NonNull
    private String currencyCode;

    @NonNull
    private String baseCurrency;

    @NonNull
    private String timeZone;

    @NonNull
    private String financialYearStart;

    @NonNull
    private String invoicePrefix;

    private long nextInvoiceNumber;

    @Nullable
    private String logoUrl;

    private boolean isActive;
    private long createdAt;
    private long updatedAt;

    public BusinessEntity(
            @NonNull String businessId,
            @NonNull String ownerUid,
            @NonNull String businessName,
            @NonNull String businessType,
            @Nullable String email,
            @Nullable String phone,
            @Nullable String address,
            @Nullable String city,
            @Nullable String state,
            @Nullable String country,
            @Nullable String postalCode,
            @Nullable String gstin,
            @NonNull String currencyCode,
            @NonNull String baseCurrency,
            @NonNull String timeZone,
            @NonNull String financialYearStart,
            @NonNull String invoicePrefix,
            long nextInvoiceNumber,
            @Nullable String logoUrl,
            boolean isActive,
            long createdAt,
            long updatedAt) {
        this.businessId = businessId;
        this.ownerUid = ownerUid;
        this.businessName = businessName;
        this.businessType = businessType;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.city = city;
        this.state = state;
        this.country = country;
        this.postalCode = postalCode;
        this.gstin = gstin;
        this.currencyCode = currencyCode;
        this.baseCurrency = baseCurrency;
        this.timeZone = timeZone;
        this.financialYearStart = financialYearStart;
        this.invoicePrefix = invoicePrefix;
        this.nextInvoiceNumber = nextInvoiceNumber;
        this.logoUrl = logoUrl;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @NonNull
    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(@NonNull String businessId) {
        this.businessId = businessId;
    }

    @NonNull
    public String getOwnerUid() {
        return ownerUid;
    }

    public void setOwnerUid(@NonNull String ownerUid) {
        this.ownerUid = ownerUid;
    }

    @NonNull
    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(@NonNull String businessName) {
        this.businessName = businessName;
    }

    @NonNull
    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(@NonNull String businessType) {
        this.businessType = businessType;
    }

    @Nullable
    public String getEmail() {
        return email;
    }

    public void setEmail(@Nullable String email) {
        this.email = email;
    }

    @Nullable
    public String getPhone() {
        return phone;
    }

    public void setPhone(@Nullable String phone) {
        this.phone = phone;
    }

    @Nullable
    public String getAddress() {
        return address;
    }

    public void setAddress(@Nullable String address) {
        this.address = address;
    }

    @Nullable
    public String getCity() {
        return city;
    }

    public void setCity(@Nullable String city) {
        this.city = city;
    }

    @Nullable
    public String getState() {
        return state;
    }

    public void setState(@Nullable String state) {
        this.state = state;
    }

    @Nullable
    public String getCountry() {
        return country;
    }

    public void setCountry(@Nullable String country) {
        this.country = country;
    }

    @Nullable
    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(@Nullable String postalCode) {
        this.postalCode = postalCode;
    }

    @Nullable
    public String getGstin() {
        return gstin;
    }

    public void setGstin(@Nullable String gstin) {
        this.gstin = gstin;
    }

    @NonNull
    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(@NonNull String currencyCode) {
        this.currencyCode = currencyCode;
    }

    @NonNull
    public String getBaseCurrency() {
        return baseCurrency;
    }

    public void setBaseCurrency(@NonNull String baseCurrency) {
        this.baseCurrency = baseCurrency;
    }

    @NonNull
    public String getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(@NonNull String timeZone) {
        this.timeZone = timeZone;
    }

    @NonNull
    public String getFinancialYearStart() {
        return financialYearStart;
    }

    public void setFinancialYearStart(@NonNull String financialYearStart) {
        this.financialYearStart = financialYearStart;
    }

    @NonNull
    public String getInvoicePrefix() {
        return invoicePrefix;
    }

    public void setInvoicePrefix(@NonNull String invoicePrefix) {
        this.invoicePrefix = invoicePrefix;
    }

    public long getNextInvoiceNumber() {
        return nextInvoiceNumber;
    }

    public void setNextInvoiceNumber(long nextInvoiceNumber) {
        this.nextInvoiceNumber = nextInvoiceNumber;
    }

    @Nullable
    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(@Nullable String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
