package com.bizmanager.app.domain.validation;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class PaymentValidatorTest {

    @Test
    public void validatePayment_validOnAccount_returnsNull() {
        assertNull(PaymentValidator.validatePayment("cust_1", 50000L, null, Long.MAX_VALUE));
    }

    @Test
    public void validatePayment_validAllocatedWithinBalanceDue_returnsNull() {
        assertNull(PaymentValidator.validatePayment("cust_1", 25000L, "inv_1", 50000L));
    }

    @Test
    public void validatePayment_missingParty_returnsError() {
        assertNotNull(PaymentValidator.validatePayment("", 10000L, null, Long.MAX_VALUE));
    }

    @Test
    public void validatePayment_zeroOrNegativeAmount_returnsError() {
        assertNotNull(PaymentValidator.validatePayment("cust_1", 0L, null, Long.MAX_VALUE));
        assertNotNull(PaymentValidator.validatePayment("cust_1", -500L, null, Long.MAX_VALUE));
    }

    @Test
    public void validatePayment_exceedsDocumentBalanceDue_returnsError() {
        assertNotNull(PaymentValidator.validatePayment("cust_1", 60000L, "inv_1", 50000L));
    }
}
