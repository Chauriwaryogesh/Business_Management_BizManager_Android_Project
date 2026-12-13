package com.bizmanager.app.domain.validation;

import com.bizmanager.app.utils.constants.AppConstants;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class InvoiceValidatorTest {

    private InvoiceValidator.LineInput sampleLine() {
        return new InvoiceValidator.LineInput("p1", "Basmati Rice", BigDecimal.ONE, 10000L, 0L);
    }

    @Test
    public void validateInvoice_walkInFullCashPayment_returnsNull() {
        assertNull(InvoiceValidator.validateInvoice(
                Collections.singletonList(sampleLine()),
                null,
                AppConstants.PAY_CASH,
                10000L,
                10000L
        ));
    }

    @Test
    public void validateInvoice_emptyLines_returnsError() {
        assertNotNull(InvoiceValidator.validateInvoice(
                Collections.emptyList(),
                "c1",
                AppConstants.PAY_CASH,
                0L,
                0L
        ));
    }

    @Test
    public void validateInvoice_creditWithoutCustomer_returnsError() {
        assertNotNull(InvoiceValidator.validateInvoice(
                Collections.singletonList(sampleLine()),
                null,
                AppConstants.PAY_CREDIT,
                0L,
                10000L
        ));
    }

    @Test
    public void validateInvoice_partialPaymentWithCustomer_returnsNull() {
        assertNull(InvoiceValidator.validateInvoice(
                Collections.singletonList(sampleLine()),
                "c1",
                AppConstants.PAY_UPI,
                4000L,
                10000L
        ));
    }

    @Test
    public void validateInvoice_overpayment_returnsError() {
        assertNotNull(InvoiceValidator.validateInvoice(
                Collections.singletonList(sampleLine()),
                "c1",
                AppConstants.PAY_CASH,
                12000L,
                10000L
        ));
    }
}
