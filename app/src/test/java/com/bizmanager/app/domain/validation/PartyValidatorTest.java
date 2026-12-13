package com.bizmanager.app.domain.validation;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class PartyValidatorTest {

    @Test
    public void validateCustomer_validInputs_returnsNull() {
        assertNull(PartyValidator.validateCustomer(
                "Aarav Traders",
                "9876543210",
                "aarav@traders.in",
                "27AABCU9603R1ZM",
                500000L
        ));
    }

    @Test
    public void validateCustomer_blankOptionalFields_returnsNull() {
        assertNull(PartyValidator.validateCustomer(
                "Walk-in Retail",
                "9876543210",
                "",
                "",
                0L
        ));
    }

    @Test
    public void validateCustomer_missingName_returnsError() {
        assertNotNull(PartyValidator.validateCustomer(
                "  ",
                "9876543210",
                null,
                null,
                0L
        ));
    }

    @Test
    public void validateCustomer_invalidMobile_returnsError() {
        assertNotNull(PartyValidator.validateCustomer(
                "Aarav Traders",
                "12345",
                null,
                null,
                0L
        ));
    }

    @Test
    public void validateCustomer_invalidEmail_returnsError() {
        assertNotNull(PartyValidator.validateCustomer(
                "Aarav Traders",
                "9876543210",
                "not-an-email",
                null,
                0L
        ));
    }

    @Test
    public void validateCustomer_invalidGstin_returnsError() {
        assertNotNull(PartyValidator.validateCustomer(
                "Aarav Traders",
                "9876543210",
                null,
                "INVALID123",
                0L
        ));
    }

    @Test
    public void validateCustomer_negativeCreditLimit_returnsError() {
        assertNotNull(PartyValidator.validateCustomer(
                "Aarav Traders",
                "9876543210",
                null,
                null,
                -100L
        ));
    }

    @Test
    public void validateSupplier_validInputs_returnsNull() {
        assertNull(PartyValidator.validateSupplier(
                "Sahyadri Wholesale",
                "9123456789",
                "orders@sahyadri.co.in",
                "27AAACS1234F1Z5"
        ));
    }

    @Test
    public void validateSupplier_invalidMobile_returnsError() {
        assertNotNull(PartyValidator.validateSupplier(
                "Sahyadri Wholesale",
                "91234",
                null,
                null
        ));
    }
}
