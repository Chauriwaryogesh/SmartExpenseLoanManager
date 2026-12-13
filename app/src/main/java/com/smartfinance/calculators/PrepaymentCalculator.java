package com.smartfinance.calculators;

import com.smartfinance.constants.AppConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Pure read-only simulation of lump-sum and monthly extra prepayments.
 * Never mutates actual loan balances.
 */
public final class PrepaymentCalculator {

    public static class PrepaymentResult {
        public final long originalPrincipalPaise;
        public final long newPrincipalAfterLumpSumPaise;
        public final long originalEmiPaise;
        public final long revisedEmiPaise;
        public final int originalRemainingMonths;
        public final int revisedRemainingMonths;
        public final LocalDate originalMaturityDate;
        public final LocalDate revisedMaturityDate;
        public final long originalTotalInterestPaise;
        public final long revisedTotalInterestPaise;
        public final long estimatedInterestSavedPaise;

        public PrepaymentResult(long originalPrincipalPaise, long newPrincipalAfterLumpSumPaise,
                                long originalEmiPaise, long revisedEmiPaise,
                                int originalRemainingMonths, int revisedRemainingMonths,
                                LocalDate originalMaturityDate, LocalDate revisedMaturityDate,
                                long originalTotalInterestPaise, long revisedTotalInterestPaise,
                                long estimatedInterestSavedPaise) {
            this.originalPrincipalPaise = originalPrincipalPaise;
            this.newPrincipalAfterLumpSumPaise = newPrincipalAfterLumpSumPaise;
            this.originalEmiPaise = originalEmiPaise;
            this.revisedEmiPaise = revisedEmiPaise;
            this.originalRemainingMonths = originalRemainingMonths;
            this.revisedRemainingMonths = revisedRemainingMonths;
            this.originalMaturityDate = originalMaturityDate;
            this.revisedMaturityDate = revisedMaturityDate;
            this.originalTotalInterestPaise = originalTotalInterestPaise;
            this.revisedTotalInterestPaise = revisedTotalInterestPaise;
            this.estimatedInterestSavedPaise = estimatedInterestSavedPaise;
        }
    }

    private PrepaymentCalculator() {}

    public static PrepaymentResult simulate(long outstandingPrincipalPaise,
                                            BigDecimal annualRatePercent,
                                            int remainingMonths,
                                            long lumpSumPrepaymentPaise,
                                            long extraMonthlyPaise,
                                            boolean reduceTenureMode,
                                            LocalDate startDate) {
        if (outstandingPrincipalPaise <= 0L || remainingMonths <= 0) {
            return new PrepaymentResult(0L, 0L, 0L, 0L, 0, 0, startDate, startDate, 0L, 0L, 0L);
        }
        BigDecimal monthlyRate = InterestCalculator.periodicRate(annualRatePercent, AppConstants.FREQ_MONTHLY);
        long origEmi = EmiCalculator.calculateReducingBalanceEmiPaise(
                outstandingPrincipalPaise, annualRatePercent, remainingMonths, AppConstants.FREQ_MONTHLY);
        long[] origSim = runAmortization(outstandingPrincipalPaise, monthlyRate, origEmi, 0L, remainingMonths + 12);

        long newPrincipal = Math.max(0L, outstandingPrincipalPaise - Math.max(0L, lumpSumPrepaymentPaise));
        long revisedEmi;
        long[] revSim;
        if (newPrincipal == 0L) {
            revisedEmi = 0L;
            revSim = new long[]{0L, 0L};
        } else if (reduceTenureMode) {
            revisedEmi = origEmi;
            revSim = runAmortization(newPrincipal, monthlyRate, origEmi, Math.max(0L, extraMonthlyPaise), remainingMonths + 12);
        } else {
            revisedEmi = EmiCalculator.calculateReducingBalanceEmiPaise(
                    newPrincipal, annualRatePercent, remainingMonths, AppConstants.FREQ_MONTHLY);
            revSim = runAmortization(newPrincipal, monthlyRate, revisedEmi, Math.max(0L, extraMonthlyPaise), remainingMonths + 12);
        }

        int origMonths = (int) origSim[0];
        int revMonths = (int) revSim[0];
        long origInterest = origSim[1];
        long revInterest = revSim[1];
        long saved = Math.max(0L, origInterest - revInterest);

        return new PrepaymentResult(
                outstandingPrincipalPaise, newPrincipal,
                origEmi, revisedEmi,
                origMonths, revMonths,
                startDate.plusMonths(origMonths), startDate.plusMonths(revMonths),
                origInterest, revInterest, saved
        );
    }

    private static long[] runAmortization(long principalPaise, BigDecimal monthlyRate,
                                          long emiPaise, long extraMonthlyPaise, int maxMonths) {
        long bal = principalPaise;
        long totalInterest = 0L;
        int months = 0;
        long monthlyPay = Math.max(1L, emiPaise + extraMonthlyPaise);
        while (bal > 0L && months < maxMonths) {
            months++;
            long interest = InterestCalculator.calculatePeriodInterestPaise(bal, monthlyRate);
            totalInterest += interest;
            long totalOwed = bal + interest;
            long pay = Math.min(totalOwed, monthlyPay);
            bal = Math.max(0L, totalOwed - pay);
        }
        return new long[]{months, totalInterest};
    }
}
