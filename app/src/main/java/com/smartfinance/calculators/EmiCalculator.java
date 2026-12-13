package com.smartfinance.calculators;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.models.EmiSchedule;
import com.smartfinance.models.Loan;
import com.smartfinance.models.LoanDetails;
import com.smartfinance.utils.DateUtils;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * Exact reducing-balance, flat, zero-interest, and flexible policy-loan EMI generator
 * plus payment allocation engine (Fees -> Interest -> Principal).
 */
public final class EmiCalculator {
    private static final MathContext MC = MathContext.DECIMAL128;

    private EmiCalculator() {}

    public static class PaymentAllocation {
        public final long feesPaidPaise;
        public final long interestPaidPaise;
        public final long principalPaidPaise;
        public final long excessPaise;

        public PaymentAllocation(long feesPaidPaise, long interestPaidPaise,
                                 long principalPaidPaise, long excessPaise) {
            this.feesPaidPaise = feesPaidPaise;
            this.interestPaidPaise = interestPaidPaise;
            this.principalPaidPaise = principalPaidPaise;
            this.excessPaise = excessPaise;
        }
    }

    /**
     * Standard reducing-balance EMI formula: EMI = P * r * (1+r)^n / ((1+r)^n - 1).
     * Handles zero-interest cleanly without division by zero.
     */
    public static long calculateReducingBalanceEmiPaise(long principalPaise,
                                                        BigDecimal annualRatePercent,
                                                        int tenureInstallments,
                                                        String frequency) {
        if (principalPaise <= 0L || tenureInstallments <= 0) {
            return 0L;
        }
        BigDecimal r = InterestCalculator.periodicRate(annualRatePercent, frequency);
        if (r.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.valueOf(principalPaise)
                    .divide(BigDecimal.valueOf(tenureInstallments), 0, RoundingMode.HALF_UP)
                    .longValueExact();
        }
        BigDecimal onePlusR = BigDecimal.ONE.add(r, MC);
        BigDecimal factor = onePlusR.pow(tenureInstallments, MC);
        BigDecimal numerator = BigDecimal.valueOf(principalPaise).multiply(r, MC).multiply(factor, MC);
        BigDecimal denominator = factor.subtract(BigDecimal.ONE, MC);
        return numerator.divide(denominator, 0, RoundingMode.HALF_UP).longValueExact();
    }

    public static long calculateFlatEmiPaise(long principalPaise,
                                             BigDecimal annualRatePercent,
                                             int tenureInstallments,
                                             String frequency) {
        if (principalPaise <= 0L || tenureInstallments <= 0) {
            return 0L;
        }
        long totalInterest = InterestCalculator.calculateFlatTotalInterestPaise(
                principalPaise, annualRatePercent, tenureInstallments, frequency);
        return BigDecimal.valueOf(principalPaise + totalInterest)
                .divide(BigDecimal.valueOf(tenureInstallments), 0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    /**
     * Anchors month-end dates properly (e.g. Jan 31 -> Feb 28/29 -> Mar 31) using LocalDate.
     */
    public static LocalDate computeInstallmentDueDate(LocalDate firstDueDate, int zeroBasedIndex, String frequency) {
        if (zeroBasedIndex <= 0) {
            return firstDueDate;
        }
        if (AppConstants.FREQ_WEEKLY.equals(frequency)) {
            return firstDueDate.plusWeeks(zeroBasedIndex);
        } else if (AppConstants.FREQ_QUARTERLY.equals(frequency)) {
            return firstDueDate.plusMonths(zeroBasedIndex * 3L);
        } else if (AppConstants.FREQ_ANNUALLY.equals(frequency)) {
            return firstDueDate.plusYears(zeroBasedIndex);
        }
        return firstDueDate.plusMonths(zeroBasedIndex);
    }

    /**
     * Generates a complete EMI/repayment schedule for a loan.
     * Credit Card revolving balances are not forced into fixed-term amortization.
     */
    public static List<EmiSchedule> generateSchedule(Loan loan, LoanDetails details, String timezone) {
        List<EmiSchedule> schedule = new ArrayList<>();
        if (loan == null || loan.getPrincipalAmountPaise() <= 0L) {
            return schedule;
        }
        if (AppConstants.LOAN_TYPE_CREDIT_CARD.equals(loan.getLoanType())) {
            return schedule;
        }
        int n = loan.getTenure();
        if (n <= 0) {
            return schedule;
        }

        ZoneId zone = DateUtils.resolveZoneId(timezone);
        LocalDate today = LocalDate.now(zone);
        long firstDueMillis = loan.getFirstDueDate() > 0L ? loan.getFirstDueDate() : System.currentTimeMillis();
        LocalDate firstDue = Instant.ofEpochMilli(firstDueMillis).atZone(zone).toLocalDate();

        String freq = loan.getRepaymentFrequency() != null ? loan.getRepaymentFrequency() : AppConstants.FREQ_MONTHLY;
        String calcType = loan.getInterestCalculationType() != null
                ? loan.getInterestCalculationType() : AppConstants.INTEREST_REDUCING_BALANCE;
        BigDecimal annualRate = InterestCalculator.parseRatePercent(loan.getInterestRate());
        BigDecimal periodicRate = InterestCalculator.periodicRate(annualRate, freq);

        boolean isPolicyInterestOnly = AppConstants.LOAN_TYPE_INSURANCE_POLICY.equals(loan.getLoanType())
                && details != null
                && (AppConstants.POLICY_STRUCT_INTEREST_ONLY.equals(details.getPolicyRepaymentStructure())
                || AppConstants.POLICY_STRUCT_QUARTERLY_INTEREST.equals(details.getPolicyRepaymentStructure())
                || AppConstants.POLICY_STRUCT_ANNUAL_INTEREST.equals(details.getPolicyRepaymentStructure())
                || AppConstants.POLICY_STRUCT_LUMP_SUM.equals(details.getPolicyRepaymentStructure()));

        long openingPrincipal = loan.getPrincipalAmountPaise();
        long configuredEmi = loan.getEmiAmountPaise();
        long emiPaise;

        if (configuredEmi > 0L && (AppConstants.LOAN_TYPE_CREDIT_CARD_JUMBO.equals(loan.getLoanType())
                && details != null && AppConstants.JUMBO_MODE_FIXED_EMI.equals(details.getJumboMode()))) {
            emiPaise = configuredEmi;
        } else if (AppConstants.INTEREST_FLAT.equals(calcType)) {
            emiPaise = calculateFlatEmiPaise(openingPrincipal, annualRate, n, freq);
        } else if (AppConstants.INTEREST_ZERO.equals(calcType) || annualRate.compareTo(BigDecimal.ZERO) == 0) {
            emiPaise = calculateReducingBalanceEmiPaise(openingPrincipal, BigDecimal.ZERO, n, freq);
        } else {
            emiPaise = configuredEmi > 0L
                    ? configuredEmi
                    : calculateReducingBalanceEmiPaise(openingPrincipal, annualRate, n, freq);
        }

        long flatTotalInterest = AppConstants.INTEREST_FLAT.equals(calcType)
                ? InterestCalculator.calculateFlatTotalInterestPaise(openingPrincipal, annualRate, n, freq)
                : 0L;
        long flatInterestPerInstallment = n > 0 ? flatTotalInterest / n : 0L;
        long flatPrincipalPerInstallment = n > 0 ? openingPrincipal / n : 0L;

        for (int i = 0; i < n; i++) {
            int number = i + 1;
            LocalDate dueLocal = computeInstallmentDueDate(firstDue, i, freq);
            long dueMillis = dueLocal.atStartOfDay(zone).toInstant().toEpochMilli();

            long interestDue;
            long principalDue;

            if (isPolicyInterestOnly) {
                interestDue = InterestCalculator.calculatePeriodInterestPaise(openingPrincipal, periodicRate);
                principalDue = (number == n) ? openingPrincipal : 0L;
            } else if (AppConstants.INTEREST_FLAT.equals(calcType)) {
                interestDue = (number == n) ? (flatTotalInterest - flatInterestPerInstallment * (n - 1)) : flatInterestPerInstallment;
                principalDue = (number == n) ? openingPrincipal : Math.min(openingPrincipal, flatPrincipalPerInstallment);
            } else if (AppConstants.INTEREST_ZERO.equals(calcType) || annualRate.compareTo(BigDecimal.ZERO) == 0) {
                interestDue = 0L;
                principalDue = (number == n) ? openingPrincipal : Math.min(openingPrincipal, emiPaise);
            } else {
                interestDue = InterestCalculator.calculatePeriodInterestPaise(openingPrincipal, periodicRate);
                if (number == n) {
                    principalDue = openingPrincipal;
                } else {
                    long candidatePrincipal = Math.max(0L, emiPaise - interestDue);
                    principalDue = Math.min(openingPrincipal, candidatePrincipal);
                }
            }

            long closingPrincipal = Math.max(0L, openingPrincipal - principalDue);
            long totalDue = principalDue + interestDue;

            EmiSchedule item = new EmiSchedule();
            item.setEmiId(loan.getLoanId() + "_emi_" + number);
            item.setLoanId(loan.getLoanId());
            item.setUserId(loan.getUserId());
            item.setInstallmentNumber(number);
            item.setDueDate(dueMillis);
            item.setOpeningPrincipalPaise(openingPrincipal);
            item.setPrincipalDuePaise(principalDue);
            item.setInterestDuePaise(interestDue);
            item.setFeesDuePaise(0L);
            item.setTotalDuePaise(totalDue);
            item.setAmountPaidPaise(0L);
            item.setPrincipalPaidPaise(0L);
            item.setInterestPaidPaise(0L);
            item.setRemainingAmountPaise(totalDue);
            item.setClosingPrincipalPaise(closingPrincipal);

            if (dueLocal.isBefore(today)) {
                item.setStatus(AppConstants.EMI_STATUS_OVERDUE);
            } else if (dueLocal.isEqual(today)) {
                item.setStatus(AppConstants.EMI_STATUS_DUE_TODAY);
            } else {
                item.setStatus(AppConstants.EMI_STATUS_UPCOMING);
            }

            schedule.add(item);
            openingPrincipal = closingPrincipal;
        }
        return schedule;
    }

    /**
     * Allocates a payment strictly in order: Fees -> Interest -> Principal.
     * Never subtracts the full payment blindly from principal.
     */
    public static PaymentAllocation allocatePayment(long paymentAmountPaise,
                                                    long unpaidFeesPaise,
                                                    long unpaidInterestPaise,
                                                    long unpaidPrincipalPaise,
                                                    String paymentType) {
        if (paymentAmountPaise <= 0L) {
            return new PaymentAllocation(0L, 0L, 0L, 0L);
        }
        if ("INTEREST_ONLY".equals(paymentType)) {
            long interestPaid = Math.min(paymentAmountPaise, Math.max(unpaidInterestPaise, paymentAmountPaise));
            return new PaymentAllocation(0L, interestPaid, 0L, Math.max(0L, paymentAmountPaise - interestPaid));
        }
        if ("PRINCIPAL_ONLY".equals(paymentType) || "EXTRA_PRINCIPAL".equals(paymentType)) {
            long principalPaid = Math.min(paymentAmountPaise, Math.max(0L, unpaidPrincipalPaise));
            return new PaymentAllocation(0L, 0L, principalPaid, Math.max(0L, paymentAmountPaise - principalPaid));
        }
        if ("LATE_FEE".equals(paymentType)) {
            return new PaymentAllocation(paymentAmountPaise, 0L, 0L, 0L);
        }

        long remaining = paymentAmountPaise;
        long feesPaid = Math.min(remaining, Math.max(0L, unpaidFeesPaise));
        remaining -= feesPaid;

        long interestPaid = Math.min(remaining, Math.max(0L, unpaidInterestPaise));
        remaining -= interestPaid;

        long principalPaid = Math.min(remaining, Math.max(0L, unpaidPrincipalPaise));
        remaining -= principalPaid;

        return new PaymentAllocation(feesPaid, interestPaid, principalPaid, remaining);
    }
}
