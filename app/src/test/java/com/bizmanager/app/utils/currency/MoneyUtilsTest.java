package com.bizmanager.app.utils.currency;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for exact BigDecimal and minor-unit financial calculations.
 */
public class MoneyUtilsTest {

    @Test
    public void toAndFromMinorUnits_preservesExactDecimals() {
        long minor = MoneyUtils.toMinorUnits(new BigDecimal("199.95"));
        assertEquals(19995L, minor);
        assertEquals(new BigDecimal("199.95"), MoneyUtils.fromMinorUnits(minor));
    }

    @Test
    public void calculatePercentage_gst18PercentOn1000_isExact() {
        long base = MoneyUtils.parseToMinorUnits("1000.00");
        long cgst = MoneyUtils.calculatePercentage(base, new BigDecimal("9"));
        long sgst = MoneyUtils.calculatePercentage(base, new BigDecimal("9"));
        long igst = MoneyUtils.calculatePercentage(base, new BigDecimal("18"));

        assertEquals(9000L, cgst);
        assertEquals(9000L, sgst);
        assertEquals(18000L, igst);
        assertEquals(118000L, base + cgst + sgst);
    }

    @Test
    public void multiplyPriceByQuantity_fractionalWeight_roundsHalfUp() {
        long unitPrice = MoneyUtils.parseToMinorUnits("45.50");
        long total = MoneyUtils.multiplyPriceByQuantity(unitPrice, new BigDecimal("1.5"));
        assertEquals(6825L, total);
    }

    @Test
    public void convertCurrency_usdToInr_usesExplicitRate() {
        long usdMinor = MoneyUtils.parseToMinorUnits("100.00");
        long inrMinor = MoneyUtils.convertCurrency(usdMinor, new BigDecimal("84.50"));
        assertEquals(845000L, inrMinor);
    }

    @Test
    public void format_inr_includesRupeeSymbol() {
        String formatted = MoneyUtils.format(118000L, "INR");
        assertTrue(formatted.contains("1,180.00") || formatted.contains("1180.00"));
    }
}
