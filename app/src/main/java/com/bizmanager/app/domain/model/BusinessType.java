package com.bizmanager.app.domain.model;

import androidx.annotation.NonNull;

/**
 * Supported configurable business models in BizManager.
 */
public enum BusinessType {
    GROCERY_KIRANA("GROCERY_KIRANA", "Grocery & Kirana Store"),
    RETAIL("RETAIL", "Retail Shop"),
    WHOLESALE("WHOLESALE", "Wholesale Business"),
    CLOTHING_FASHION("CLOTHING_FASHION", "Clothing & Fashion Store"),
    ELECTRONICS("ELECTRONICS", "Electronics Shop"),
    MEDICAL_GENERAL("MEDICAL_GENERAL", "Medical & General Merchandise"),
    DISTRIBUTOR("DISTRIBUTOR", "Distributor"),
    SMALL_MANUFACTURING("SMALL_MANUFACTURING", "Small Manufacturing Business"),
    OTHER("OTHER", "Other Small Business");

    private final String code;
    private final String displayName;

    BusinessType(@NonNull String code, @NonNull String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    @NonNull
    public String getCode() {
        return code;
    }

    @NonNull
    public String getDisplayName() {
        return displayName;
    }

    @NonNull
    public static BusinessType fromCode(@NonNull String code) {
        for (BusinessType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return OTHER;
    }
}
