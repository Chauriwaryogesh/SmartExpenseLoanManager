package com.smartfinance.calculators;

import com.smartfinance.constants.AppConstants;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * High-precision interest calculations using BigDecimal & integer paise.
 */
public final class InterestCalculator {
    private static final MathContext MC = MathContext.DECIMAL128;
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TWELVE = new BigDecimal("12");
    private static final BigDecimal FIFTY_TWO = new BigDecimal("52");
    private static final BigDecimal FOUR = new BigDecimal("4");

    private InterestCalculator() {}

    public static BigDecimal parseRatePercent(String rateStr) {
        if (rateStr == null || rateStr.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            BigDecimal r = new BigDecimal(rateStr.trim());
            return r.compareTo(BigDecimal.ZERO) > 0 ? r : BigDecimal.ZERO;
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    public static BigDecimal periodicRate(BigDecimal annualRatePercent, String frequency) {
        if (annualRatePercent == null || annualRatePercent.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal annualDecimal = annualRatePercent.divide(HUNDRED, MC);
        if (AppConstants.FREQ_WEEKLY.equals(frequency)) {
            return annualDecimal.divide(FIFTY_TWO, MC);
        } else if (AppConstants.FREQ_QUARTERLY.equals(frequency)) {
            return annualDecimal.divide(FOUR, MC);
        } else if (AppConstants.FREQ_ANNUALLY.equals(frequency) || AppConstants.FREQ_LUMP_SUM.equals(frequency)) {
            return annualDecimal;
        }
        return annualDecimal.divide(TWELVE, MC);
    }

    public static long calculatePeriodInterestPaise(long principalPaise, BigDecimal periodicRate) {
        if (principalPaise <= 0L || periodicRate == null || periodicRate.compareTo(BigDecimal.ZERO) <= 0) {
            return 0L;
        }
        return BigDecimal.valueOf(principalPaise)
                .multiply(periodicRate, MC)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    public static long calculateFlatTotalInterestPaise(long principalPaise, BigDecimal annualRatePercent,
                                                       int tenureInstallments, String frequency) {
        if (principalPaise <= 0L || tenureInstallments <= 0
                || annualRatePercent == null || annualRatePercent.compareTo(BigDecimal.ZERO) <= 0) {
            return 0L;
        }
        BigDecimal years;
        if (AppConstants.FREQ_WEEKLY.equals(frequency)) {
            years = BigDecimal.valueOf(tenureInstallments).divide(FIFTY_TWO, MC);
        } else if (AppConstants.FREQ_QUARTERLY.equals(frequency)) {
            years = BigDecimal.valueOf(tenureInstallments).divide(FOUR, MC);
        } else if (AppConstants.FREQ_ANNUALLY.equals(frequency)) {
            years = BigDecimal.valueOf(tenureInstallments);
        } else {
            years = BigDecimal.valueOf(tenureInstallments).divide(TWELVE, MC);
        }
        return BigDecimal.valueOf(principalPaise)
                .multiply(annualRatePercent.divide(HUNDRED, MC), MC)
                .multiply(years, MC)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }
}
