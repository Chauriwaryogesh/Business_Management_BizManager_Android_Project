package com.bizmanager.app.utils.validation;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for centralized business & tax validation rules.
 */
public class ValidationUtilsTest {

    @Test
    public void isValidGstin_validAndInvalidCases() {
        assertTrue(ValidationUtils.isValidGstin("27ABCDE1234F1Z5"));
        assertFalse(ValidationUtils.isValidGstin("27ABCDE1234F1A5")); // Missing Z at 14th char
        assertFalse(ValidationUtils.isValidGstin("12345"));
        assertFalse(ValidationUtils.isValidGstin(null));
    }

    @Test
    public void isValidEmail_validAndInvalidCases() {
        assertTrue(ValidationUtils.isValidEmail("owner@bizmanager.in"));
        assertFalse(ValidationUtils.isValidEmail("invalid-email"));
        assertFalse(ValidationUtils.isValidEmail(""));
    }

    @Test
    public void isValidPhone_indianAndInternational() {
        assertTrue(ValidationUtils.isValidPhone("9876543210"));
        assertTrue(ValidationUtils.isValidPhone("+91 9876543210"));
        assertFalse(ValidationUtils.isValidPhone("12345"));
    }

    @Test
    public void isValidTaxRate_bounds() {
        assertTrue(ValidationUtils.isValidTaxRate(new BigDecimal("18")));
        assertTrue(ValidationUtils.isValidTaxRate(BigDecimal.ZERO));
        assertFalse(ValidationUtils.isValidTaxRate(new BigDecimal("-5")));
        assertFalse(ValidationUtils.isValidTaxRate(new BigDecimal("105")));
    }
}
