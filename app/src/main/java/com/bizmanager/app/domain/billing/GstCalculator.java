package com.bizmanager.app.domain.billing;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bizmanager.app.utils.currency.MoneyUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Pure BigDecimal / integer-minor-unit GST calculator.
 * Supports tax-exclusive & tax-inclusive pricing, CGST+SGST (intra-state) vs IGST (inter-state),
 * line-level discounts, and whole-rupee round-off tracking.
 */
public final class GstCalculator {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TWO = new BigDecimal("2");

    private GstCalculator() {
    }

    public static final class LineTaxResult {
        public final long grossBeforeDiscountMinor;
        public final long discountMinor;
        public final long taxableAmountMinor;
        public final long cgstMinor;
        public final long sgstMinor;
        public final long igstMinor;
        public final long totalTaxMinor;
        public final long lineTotalMinor;

        public LineTaxResult(
                long grossBeforeDiscountMinor,
                long discountMinor,
                long taxableAmountMinor,
                long cgstMinor,
                long sgstMinor,
                long igstMinor,
                long totalTaxMinor,
                long lineTotalMinor) {
            this.grossBeforeDiscountMinor = grossBeforeDiscountMinor;
            this.discountMinor = discountMinor;
            this.taxableAmountMinor = taxableAmountMinor;
            this.cgstMinor = cgstMinor;
            this.sgstMinor = sgstMinor;
            this.igstMinor = igstMinor;
            this.totalTaxMinor = totalTaxMinor;
            this.lineTotalMinor = lineTotalMinor;
        }
    }

    public static final class InvoiceTaxSummary {
        public final long subtotalMinor;
        public final long discountMinor;
        public final long taxableAmountMinor;
        public final long cgstMinor;
        public final long sgstMinor;
        public final long igstMinor;
        public final long totalTaxMinor;
        public final long roundOffMinor;
        public final long grandTotalMinor;

        public InvoiceTaxSummary(
                long subtotalMinor,
                long discountMinor,
                long taxableAmountMinor,
                long cgstMinor,
                long sgstMinor,
                long igstMinor,
                long totalTaxMinor,
                long roundOffMinor,
                long grandTotalMinor) {
            this.subtotalMinor = subtotalMinor;
            this.discountMinor = discountMinor;
            this.taxableAmountMinor = taxableAmountMinor;
            this.cgstMinor = cgstMinor;
            this.sgstMinor = sgstMinor;
            this.igstMinor = igstMinor;
            this.totalTaxMinor = totalTaxMinor;
            this.roundOffMinor = roundOffMinor;
            this.grandTotalMinor = grandTotalMinor;
        }
    }

    /**
     * Determines if a transaction is inter-state based on GSTIN state codes (first 2 digits)
     * or fallback state name comparison.
     */
    public static boolean isInterStateSupply(
            @Nullable String businessState,
            @Nullable String businessGstin,
            @Nullable String placeOfSupplyState,
            @Nullable String customerGstin) {
        String bizCode = extractGstinStateCode(businessGstin);
        String custCode = extractGstinStateCode(customerGstin);
        if (bizCode != null && custCode != null) {
            return !bizCode.equals(custCode);
        }
        String bState = normalize(businessState);
        String pState = normalize(placeOfSupplyState);
        if (bState.isEmpty() || pState.isEmpty()) {
            return false; // Default intra-state when place of supply is unspecified
        }
        return !bState.equalsIgnoreCase(pState);
    }

    @Nullable
    private static String extractGstinStateCode(@Nullable String gstin) {
        if (gstin == null) return null;
        String trimmed = gstin.trim();
        if (trimmed.length() >= 2 && Character.isDigit(trimmed.charAt(0)) && Character.isDigit(trimmed.charAt(1))) {
            return trimmed.substring(0, 2);
        }
        return null;
    }

    @NonNull
    private static String normalize(@Nullable String value) {
        return value == null ? "" : value.trim();
    }

    @NonNull
    public static LineTaxResult calculateLine(
            @NonNull BigDecimal quantity,
            long unitPriceMinor,
            long discountMinor,
            @NonNull BigDecimal taxRatePercent,
            boolean isTaxInclusive,
            boolean isInterState) {
        long grossBeforeDiscount = MoneyUtils.multiplyPriceByQuantity(unitPriceMinor, quantity);
        long safeDiscount = Math.max(0L, Math.min(discountMinor, grossBeforeDiscount));
        long netAmount = grossBeforeDiscount - safeDiscount;

        BigDecimal rate = taxRatePercent.max(BigDecimal.ZERO);
        long taxableMinor;
        long totalTaxMinor;
        long lineTotalMinor;

        if (rate.compareTo(BigDecimal.ZERO) == 0) {
            taxableMinor = netAmount;
            totalTaxMinor = 0L;
            lineTotalMinor = netAmount;
        } else if (isTaxInclusive) {
            // taxable = net * 100 / (100 + rate)
            BigDecimal netMajor = MoneyUtils.fromMinorUnits(netAmount);
            BigDecimal divisor = HUNDRED.add(rate);
            BigDecimal taxableMajor = netMajor.multiply(HUNDRED).divide(divisor, 2, RoundingMode.HALF_UP);
            taxableMinor = MoneyUtils.toMinorUnits(taxableMajor);
            totalTaxMinor = netAmount - taxableMinor;
            lineTotalMinor = netAmount;
        } else {
            taxableMinor = netAmount;
            totalTaxMinor = MoneyUtils.calculatePercentage(taxableMinor, rate);
            lineTotalMinor = taxableMinor + totalTaxMinor;
        }

        long cgstMinor = 0L;
        long sgstMinor = 0L;
        long igstMinor = 0L;

        if (isInterState) {
            igstMinor = totalTaxMinor;
        } else {
            // Split evenly; assign odd 1 paisa to CGST or SGST deterministically so cgst + sgst == totalTax
            cgstMinor = totalTaxMinor / 2L;
            sgstMinor = totalTaxMinor - cgstMinor;
        }

        return new LineTaxResult(
                grossBeforeDiscount,
                safeDiscount,
                taxableMinor,
                cgstMinor,
                sgstMinor,
                igstMinor,
                totalTaxMinor,
                lineTotalMinor
        );
    }

    @NonNull
    public static InvoiceTaxSummary summarizeInvoice(
            @NonNull List<LineTaxResult> lines,
            boolean applyRoundOff) {
        long subtotal = 0L;
        long discount = 0L;
        long taxable = 0L;
        long cgst = 0L;
        long sgst = 0L;
        long igst = 0L;
        long totalTax = 0L;
        long rawTotal = 0L;

        for (LineTaxResult line : lines) {
            subtotal += line.grossBeforeDiscountMinor;
            discount += line.discountMinor;
            taxable += line.taxableAmountMinor;
            cgst += line.cgstMinor;
            sgst += line.sgstMinor;
            igst += line.igstMinor;
            totalTax += line.totalTaxMinor;
            rawTotal += line.lineTotalMinor;
        }

        long roundOff = 0L;
        long grandTotal = rawTotal;
        if (applyRoundOff) {
            // Round to nearest 100 minor units (nearest whole rupee/dollar)
            long remainder = rawTotal % 100L;
            if (remainder >= 50L) {
                roundOff = 100L - remainder;
            } else {
                roundOff = -remainder;
            }
            grandTotal = rawTotal + roundOff;
        }

        return new InvoiceTaxSummary(
                subtotal,
                discount,
                taxable,
                cgst,
                sgst,
                igst,
                totalTax,
                roundOff,
                grandTotal
        );
    }
}
