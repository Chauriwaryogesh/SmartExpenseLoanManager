package com.smartfinance.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

/**
 * Exact monetary conversion & formatting using BigDecimal and integer paise.
 * Never uses double for financial calculations.
 */
public final class CurrencyUtils {
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final Locale INDIA_LOCALE = new Locale("en", "IN");

    private CurrencyUtils() {}

    public static long rupeesToPaise(BigDecimal amount) {
        if (amount == null) {
            return 0L;
        }
        return amount.multiply(HUNDRED)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    public static BigDecimal paiseToRupees(long paise) {
        return BigDecimal.valueOf(paise, 2);
    }

    public static String formatPaise(long paise, String currencyCode) {
        BigDecimal value = paiseToRupees(paise);
        NumberFormat format = NumberFormat.getCurrencyInstance(INDIA_LOCALE);
        try {
            format.setCurrency(Currency.getInstance(currencyCode != null ? currencyCode : "INR"));
        } catch (IllegalArgumentException ignored) {
            format.setCurrency(Currency.getInstance("INR"));
        }
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return format.format(value);
    }
}
