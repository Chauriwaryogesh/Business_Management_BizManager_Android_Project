package com.bizmanager.app.domain.validation;

import com.bizmanager.app.domain.model.BusinessRegistrationRequest;
import com.bizmanager.app.domain.model.BusinessType;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/**
 * Unit tests for BusinessValidator covering GST-registered and non-GST businesses.
 */
public class BusinessValidatorTest {

    @Test
    public void validate_validGstBusiness_returnsNull() {
        BusinessRegistrationRequest req = new BusinessRegistrationRequest(
                "Shree Ganesh Kirana",
                BusinessType.GROCERY_KIRANA.getCode(),
                "Ramesh Patil",
                "store@ganeshkirana.in",
                "9876543210",
                "12 MG Road",
                "India",
                "Maharashtra",
                "Pune",
                "411001",
                "27ABCDE1234F1Z5",
                null,
                "INR",
                "Asia/Kolkata",
                "04-01",
                "INV",
                1L,
                true,
                new BigDecimal("18"),
                false
        );
        assertNull(BusinessValidator.validate(req));
    }

    @Test
    public void validate_gstRegisteredWithInvalidGstin_returnsError() {
        BusinessRegistrationRequest req = new BusinessRegistrationRequest(
                "Test Store",
                BusinessType.RETAIL.getCode(),
                "Owner",
                null,
                "9876543210",
                "Street 1",
                "India",
                "Maharashtra",
                "Mumbai",
                "400001",
                "INVALID_GSTIN",
                null,
                "INR",
                "Asia/Kolkata",
                "04-01",
                "INV",
                1L,
                true,
                new BigDecimal("18"),
                false
        );
        assertNotNull(BusinessValidator.validate(req));
    }

    @Test
    public void validate_nonGstBusinessWithoutGstin_returnsNull() {
        BusinessRegistrationRequest req = new BusinessRegistrationRequest(
                "Local Tailors",
                BusinessType.OTHER.getCode(),
                "Suresh",
                null,
                "9876543210",
                "Main Market",
                "India",
                "Maharashtra",
                "Nagpur",
                "440001",
                "",
                null,
                "INR",
                "Asia/Kolkata",
                "04-01",
                "BILL",
                100L,
                false,
                BigDecimal.ZERO,
                false
        );
        assertNull(BusinessValidator.validate(req));
    }
}
