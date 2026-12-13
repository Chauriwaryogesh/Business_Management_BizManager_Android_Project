package com.bizmanager.app.domain.model;

import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.math.BigDecimal;

/**
 * Immutable input model for registering a new business via the Business Setup Wizard.
 */
public class BusinessRegistrationRequest {

    @NonNull
    public final String businessName;
    @NonNull
    public final String businessType;
    @NonNull
    public final String ownerName;
    @Nullable
    public final String email;
    @NonNull
    public final String phone;
    @NonNull
    public final String address;
    @NonNull
    public final String country;
    @NonNull
    public final String state;
    @NonNull
    public final String city;
    @NonNull
    public final String postalCode;
    @Nullable
    public final String gstin;
    @Nullable
    public final Uri logoUri;
    @NonNull
    public final String currencyCode;
    @NonNull
    public final String timeZone;
    @NonNull
    public final String financialYearStart;
    @NonNull
    public final String invoicePrefix;
    public final long startingInvoiceNumber;
    public final boolean gstRegistered;
    @NonNull
    public final BigDecimal defaultTaxRate;
    public final boolean taxInclusivePricing;

    public BusinessRegistrationRequest(
            @NonNull String businessName,
            @NonNull String businessType,
            @NonNull String ownerName,
            @Nullable String email,
            @NonNull String phone,
            @NonNull String address,
            @NonNull String country,
            @NonNull String state,
            @NonNull String city,
            @NonNull String postalCode,
            @Nullable String gstin,
            @Nullable Uri logoUri,
            @NonNull String currencyCode,
            @NonNull String timeZone,
            @NonNull String financialYearStart,
            @NonNull String invoicePrefix,
            long startingInvoiceNumber,
            boolean gstRegistered,
            @NonNull BigDecimal defaultTaxRate,
            boolean taxInclusivePricing) {
        this.businessName = businessName;
        this.businessType = businessType;
        this.ownerName = ownerName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.country = country;
        this.state = state;
        this.city = city;
        this.postalCode = postalCode;
        this.gstin = gstin;
        this.logoUri = logoUri;
        this.currencyCode = currencyCode;
        this.timeZone = timeZone;
        this.financialYearStart = financialYearStart;
        this.invoicePrefix = invoicePrefix;
        this.startingInvoiceNumber = startingInvoiceNumber;
        this.gstRegistered = gstRegistered;
        this.defaultTaxRate = defaultTaxRate;
        this.taxInclusivePricing = taxInclusivePricing;
    }
}
