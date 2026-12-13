package com.bizmanager.app.domain.validation;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bizmanager.app.domain.model.BusinessRegistrationRequest;
import com.bizmanager.app.utils.validation.ValidationUtils;

/**
 * Centralized validation for Business Setup Wizard inputs.
 */
public final class BusinessValidator {

    private BusinessValidator() {
    }

    @Nullable
    public static String validate(@NonNull BusinessRegistrationRequest req) {
        if (!ValidationUtils.isNotBlank(req.businessName)) {
            return "Business name is required.";
        }
        if (!ValidationUtils.isNotBlank(req.ownerName)) {
            return "Owner name is required.";
        }
        if (ValidationUtils.isNotBlank(req.email) && !ValidationUtils.isValidEmail(req.email)) {
            return "Please enter a valid business email address.";
        }
        if (!ValidationUtils.isValidPhone(req.phone)) {
            return "Please enter a valid 10-digit mobile number.";
        }
        if (!ValidationUtils.isNotBlank(req.address)
                || !ValidationUtils.isNotBlank(req.city)
                || !ValidationUtils.isNotBlank(req.state)
                || !ValidationUtils.isNotBlank(req.country)
                || !ValidationUtils.isNotBlank(req.postalCode)) {
            return "Complete business address (address, city, state, country, postal code) is required.";
        }
        if (req.gstRegistered && !ValidationUtils.isValidGstin(req.gstin)) {
            return "Please enter a valid 15-character GSTIN (e.g., 27ABCDE1234F1Z5).";
        }
        if (!ValidationUtils.isNotBlank(req.invoicePrefix)) {
            return "Invoice prefix is required (e.g., INV).";
        }
        if (req.startingInvoiceNumber < 1) {
            return "Starting invoice number must be at least 1.";
        }
        if (!ValidationUtils.isValidTaxRate(req.defaultTaxRate)) {
            return "Default tax rate must be between 0% and 100%.";
        }
        return null;
    }
}
