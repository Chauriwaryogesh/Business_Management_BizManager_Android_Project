package com.bizmanager.app.utils.currency;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

/**
 * Financial arithmetic and formatting utility.
 * Enforces BigDecimal and integer minor-unit (paise/cents) calculations.
 * Never uses float or double for monetary values.
 */
public final class MoneyUtils {

    private static final int DEFAULT_SCALE = 2;
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final RoundingMode DEFAULT_ROUNDING = RoundingMode.HALF_UP;

    private MoneyUtils() {
        // Prevent instantiation
    }

    /**
     * Converts minor units (e.g., 1050 paise) to BigDecimal major units (10.50).
     */
    @NonNull
    public static BigDecimal fromMinorUnits(long minorUnits) {
        return BigDecimal.valueOf(minorUnits, DEFAULT_SCALE);
    }

    /**
     * Converts BigDecimal major units (e.g., 10.50) to minor units (1050).
     */
    public static long toMinorUnits(@NonNull BigDecimal amount) {
        return amount.setScale(DEFAULT_SCALE, DEFAULT_ROUNDING)
                .multiply(HUNDRED)
                .longValueExact();
    }

    /**
     * Parses a decimal string safely into minor units.
     */
    public static long parseToMinorUnits(@Nullable String decimalText) {
        if (decimalText == null || decimalText.trim().isEmpty()) {
            return 0L;
        }
        BigDecimal value = new BigDecimal(decimalText.trim());
        return toMinorUnits(value);
    }

    /**
     * Calculates percentage of a minor-unit amount using BigDecimal HALF_UP rounding.
     */
    public static long calculatePercentage(long baseMinorUnits, @NonNull BigDecimal percentage) {
        BigDecimal base = fromMinorUnits(baseMinorUnits);
        BigDecimal result = base.multiply(percentage)
                .divide(HUNDRED, DEFAULT_SCALE, DEFAULT_ROUNDING);
        return toMinorUnits(result);
    }

    /**
     * Safely multiplies unit price (minor units) by BigDecimal quantity (supports fractional units like 1.5 kg).
     */
    public static long multiplyPriceByQuantity(long unitPriceMinor, @NonNull BigDecimal quantity) {
        BigDecimal unitPrice = fromMinorUnits(unitPriceMinor);
        BigDecimal total = unitPrice.multiply(quantity).setScale(DEFAULT_SCALE, DEFAULT_ROUNDING);
        return toMinorUnits(total);
    }

    /**
     * Formats minor units for display with the specified ISO 4217 currency code.
     */
    @NonNull
    public static String format(long minorUnits, @Nullable String currencyCode) {
        String code = (currencyCode == null || currencyCode.trim().isEmpty()) ? "INR" : currencyCode.trim();
        Locale locale = "INR".equalsIgnoreCase(code) ? new Locale("en", "IN") : Locale.US;
        NumberFormat formatter = NumberFormat.getCurrencyInstance(locale);
        try {
            formatter.setCurrency(Currency.getInstance(code));
        } catch (IllegalArgumentException ignored) {
            formatter.setCurrency(Currency.getInstance("INR"));
        }
        formatter.setMinimumFractionDigits(DEFAULT_SCALE);
        formatter.setMaximumFractionDigits(DEFAULT_SCALE);
        return formatter.format(fromMinorUnits(minorUnits));
    }

    /**
     * Converts minor units from transaction currency to base currency using an explicit exchange rate.
     */
    public static long convertCurrency(long sourceMinorUnits, @NonNull BigDecimal exchangeRate) {
        if (exchangeRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Exchange rate must be positive");
        }
        BigDecimal source = fromMinorUnits(sourceMinorUnits);
        BigDecimal converted = source.multiply(exchangeRate).setScale(DEFAULT_SCALE, DEFAULT_ROUNDING);
        return toMinorUnits(converted);
    }
}
