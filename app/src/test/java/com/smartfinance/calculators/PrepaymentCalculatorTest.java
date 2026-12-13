package com.smartfinance.calculators;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PrepaymentCalculatorTest {

    @Test
    public void lumpSumReduceTenureSavesInterestAndMonths() {
        LocalDate start = LocalDate.of(2026, 1, 1);
        PrepaymentCalculator.PrepaymentResult result = PrepaymentCalculator.simulate(
                100000000L,              // Rs. 10,00,000
                new BigDecimal("10.0"),  // 10% p.a.
                60,                      // 60 months
                20000000L,               // Rs. 2,00,000 lump sum
                0L,
                true,                    // Reduce tenure
                start
        );

        assertEquals(80000000L, result.newPrincipalAfterLumpSumPaise);
        assertEquals(result.originalEmiPaise, result.revisedEmiPaise);
        assertTrue(result.revisedRemainingMonths < result.originalRemainingMonths);
        assertTrue(result.estimatedInterestSavedPaise > 0L);
        assertTrue(result.revisedMaturityDate.isBefore(result.originalMaturityDate));
    }

    @Test
    public void lumpSumReduceEmiLowersMonthlyEmi() {
        LocalDate start = LocalDate.of(2026, 1, 1);
        PrepaymentCalculator.PrepaymentResult result = PrepaymentCalculator.simulate(
                100000000L,
                new BigDecimal("10.0"),
                60,
                25000000L,
                0L,
                false,                   // Reduce EMI
                start
        );

        assertTrue(result.revisedEmiPaise < result.originalEmiPaise);
        assertTrue(result.estimatedInterestSavedPaise > 0L);
    }

    @Test
    public void extraMonthlyPrepaymentReducesTenureAndInterest() {
        LocalDate start = LocalDate.of(2026, 1, 1);
        PrepaymentCalculator.PrepaymentResult result = PrepaymentCalculator.simulate(
                50000000L,
                new BigDecimal("12.0"),
                36,
                0L,
                500000L,                 // Rs. 5,000 extra per month
                true,
                start
        );

        assertTrue(result.revisedRemainingMonths < result.originalRemainingMonths);
        assertTrue(result.estimatedInterestSavedPaise > 0L);
    }

    @Test
    public void fullPrepaymentClearsLoanImmediately() {
        LocalDate start = LocalDate.of(2026, 1, 1);
        PrepaymentCalculator.PrepaymentResult result = PrepaymentCalculator.simulate(
                10000000L,
                new BigDecimal("11.0"),
                24,
                10000000L,
                0L,
                true,
                start
        );

        assertEquals(0L, result.newPrincipalAfterLumpSumPaise);
        assertEquals(0, result.revisedRemainingMonths);
        assertEquals(0L, result.revisedTotalInterestPaise);
        assertEquals(result.originalTotalInterestPaise, result.estimatedInterestSavedPaise);
    }
}
