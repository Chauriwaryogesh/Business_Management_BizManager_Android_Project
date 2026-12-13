package com.bizmanager.app.domain.billing;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GstCalculatorTest {

    @Test
    public void isInterStateSupply_usesGstinPrefixFirst() {
        // 27 (Maharashtra) vs 29 (Karnataka) -> Inter-state
        assertTrue(GstCalculator.isInterStateSupply(
                "Maharashtra", "27AABCU9603R1ZM",
                "Maharashtra", "29AABCU9603R1ZK"
        ));
        // 27 vs 27 -> Intra-state
        assertFalse(GstCalculator.isInterStateSupply(
                "Maharashtra", "27AABCU9603R1ZM",
                "Karnataka", "27AAACS1234F1Z5"
        ));
    }

    @Test
    public void calculateLine_taxExclusive_intraState_splitsCgstAndSgst() {
        // Qty 2 * ₹100.00 = ₹200.00 (20000 paise), 18% GST -> ₹36.00 (3600 paise) -> CGST 1800, SGST 1800
        GstCalculator.LineTaxResult res = GstCalculator.calculateLine(
                new BigDecimal("2"),
                10000L,
                0L,
                new BigDecimal("18"),
                false,
                false
        );
        assertEquals(20000L, res.taxableAmountMinor);
        assertEquals(1800L, res.cgstMinor);
        assertEquals(1800L, res.sgstMinor);
        assertEquals(0L, res.igstMinor);
        assertEquals(3600L, res.totalTaxMinor);
        assertEquals(23600L, res.lineTotalMinor);
    }

    @Test
    public void calculateLine_taxInclusive_interState_backCalculatesTaxableAndIgst() {
        // Qty 1 * ₹118.00 (11800 paise) inclusive of 18% GST -> Taxable ₹100.00 (10000), IGST ₹18.00 (1800)
        GstCalculator.LineTaxResult res = GstCalculator.calculateLine(
                BigDecimal.ONE,
                11800L,
                0L,
                new BigDecimal("18"),
                true,
                true
        );
        assertEquals(10000L, res.taxableAmountMinor);
        assertEquals(0L, res.cgstMinor);
        assertEquals(0L, res.sgstMinor);
        assertEquals(1800L, res.igstMinor);
        assertEquals(11800L, res.lineTotalMinor);
    }

    @Test
    public void summarizeInvoice_appliesRoundOffToNearestRupee() {
        GstCalculator.LineTaxResult line1 = GstCalculator.calculateLine(
                new BigDecimal("1.5"),
                10050L, // 100.50 * 1.5 = 150.75 (15075 paise)
                0L,
                BigDecimal.ZERO,
                false,
                false
        );
        GstCalculator.InvoiceTaxSummary summary = GstCalculator.summarizeInvoice(
                Arrays.asList(line1), true);
        // 15075 rounds up by +25 to 15100
        assertEquals(25L, summary.roundOffMinor);
        assertEquals(15100L, summary.grandTotalMinor);
    }
}
