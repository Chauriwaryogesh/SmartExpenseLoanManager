package com.smartfinance.calculators;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.models.Loan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Pure simulation engine for Debt Avalanche, Debt Snowball, and Normal EMI repayment strategies.
 * Never modifies actual loan records.
 */
public final class DebtPlanner {

    public enum Strategy {
        NORMAL,
        AVALANCHE,
        SNOWBALL
    }

    public static class LoanPayoffSummary {
        public final String loanName;
        public final int monthsToClose;
        public final LocalDate estimatedClosureDate;
        public final long totalInterestPaise;

        public LoanPayoffSummary(String loanName, int monthsToClose,
                                 LocalDate estimatedClosureDate, long totalInterestPaise) {
            this.loanName = loanName;
            this.monthsToClose = monthsToClose;
            this.estimatedClosureDate = estimatedClosureDate;
            this.totalInterestPaise = totalInterestPaise;
        }
    }

    public static class PlanResult {
        public final Strategy strategy;
        public final int totalMonthsToDebtFree;
        public final LocalDate debtFreeDate;
        public final long totalInterestPaise;
        public final long interestSavedVsNormalPaise;
        public final List<LoanPayoffSummary> payoffOrder;

        public PlanResult(Strategy strategy, int totalMonthsToDebtFree, LocalDate debtFreeDate,
                          long totalInterestPaise, long interestSavedVsNormalPaise,
                          List<LoanPayoffSummary> payoffOrder) {
            this.strategy = strategy;
            this.totalMonthsToDebtFree = totalMonthsToDebtFree;
            this.debtFreeDate = debtFreeDate;
            this.totalInterestPaise = totalInterestPaise;
            this.interestSavedVsNormalPaise = interestSavedVsNormalPaise;
            this.payoffOrder = payoffOrder;
        }
    }

    private static class SimLoan {
        final String name;
        long balancePaise;
        final BigDecimal monthlyRate;
        final BigDecimal annualRatePercent;
        final long minPaymentPaise;
        long interestAccumPaise = 0L;
        int closedMonth = -1;

        SimLoan(Loan l) {
            this.name = l.getLoanName() != null ? l.getLoanName() : "Loan";
            this.balancePaise = Math.max(0L, l.getOutstandingPrincipalPaise());
            this.annualRatePercent = InterestCalculator.parseRatePercent(l.getInterestRate());
            this.monthlyRate = InterestCalculator.periodicRate(annualRatePercent, AppConstants.FREQ_MONTHLY);
            long emi = l.getEmiAmountPaise();
            if (emi <= 0L && balancePaise > 0L) {
                emi = EmiCalculator.calculateReducingBalanceEmiPaise(
                        balancePaise, annualRatePercent, Math.max(12, l.getTenure()), AppConstants.FREQ_MONTHLY);
            }
            this.minPaymentPaise = Math.max(10000L, emi); // Floor ₹100 to ensure convergence
        }
    }

    private DebtPlanner() {}

    public static PlanResult simulate(List<Loan> activeLoans, long extraMonthlyPaise,
                                      Strategy strategy, LocalDate startDate, long baselineNormalInterestPaise) {
        List<SimLoan> sims = new ArrayList<>();
        if (activeLoans != null) {
            for (Loan l : activeLoans) {
                if (l.getOutstandingPrincipalPaise() > 0L
                        && !AppConstants.LOAN_STATUS_CLOSED.equals(l.getLoanStatus())
                        && !AppConstants.LOAN_STATUS_CANCELLED.equals(l.getLoanStatus())) {
                    sims.add(new SimLoan(l));
                }
            }
        }
        if (sims.isEmpty()) {
            return new PlanResult(strategy, 0, startDate, 0L, 0L, new ArrayList<>());
        }

        long effectiveExtra = (strategy == Strategy.NORMAL) ? 0L : Math.max(0L, extraMonthlyPaise);
        List<LoanPayoffSummary> payoffOrder = new ArrayList<>();
        int month = 0;
        int maxMonths = 600; // 50-year safety cap

        while (month < maxMonths && hasOpenBalance(sims)) {
            month++;
            long freedMinimums = 0L;

            // Step 1: Accrue monthly interest and pay minimum EMIs
            for (SimLoan s : sims) {
                if (s.balancePaise <= 0L) {
                    if (strategy != Strategy.NORMAL) {
                        freedMinimums += s.minPaymentPaise;
                    }
                    continue;
                }
                long interest = InterestCalculator.calculatePeriodInterestPaise(s.balancePaise, s.monthlyRate);
                s.interestAccumPaise += interest;
                long totalOwed = s.balancePaise + interest;
                long pay = Math.min(totalOwed, s.minPaymentPaise);
                s.balancePaise = Math.max(0L, totalOwed - pay);
                if (s.balancePaise == 0L && s.closedMonth < 0) {
                    s.closedMonth = month;
                    payoffOrder.add(new LoanPayoffSummary(s.name, month, startDate.plusMonths(month), s.interestAccumPaise));
                }
            }

            // Step 2: Apply extra budget + snowball/avalanche rollover to prioritized loan(s)
            long pool = effectiveExtra + freedMinimums;
            if (pool > 0L && strategy != Strategy.NORMAL) {
                List<SimLoan> open = new ArrayList<>();
                for (SimLoan s : sims) {
                    if (s.balancePaise > 0L) open.add(s);
                }
                if (strategy == Strategy.AVALANCHE) {
                    Collections.sort(open, (a, b) -> b.annualRatePercent.compareTo(a.annualRatePercent));
                } else if (strategy == Strategy.SNOWBALL) {
                    Collections.sort(open, Comparator.comparingLong(a -> a.balancePaise));
                }
                for (SimLoan target : open) {
                    if (pool <= 0L) break;
                    long applied = Math.min(pool, target.balancePaise);
                    target.balancePaise -= applied;
                    pool -= applied;
                    if (target.balancePaise == 0L && target.closedMonth < 0) {
                        target.closedMonth = month;
                        payoffOrder.add(new LoanPayoffSummary(target.name, month, startDate.plusMonths(month), target.interestAccumPaise));
                    }
                }
            }
        }

        long totalInterest = 0L;
        for (SimLoan s : sims) totalInterest += s.interestAccumPaise;
        long saved = baselineNormalInterestPaise > 0L
                ? Math.max(0L, baselineNormalInterestPaise - totalInterest) : 0L;
        return new PlanResult(strategy, month, startDate.plusMonths(month), totalInterest, saved, payoffOrder);
    }

    private static boolean hasOpenBalance(List<SimLoan> sims) {
        for (SimLoan s : sims) {
            if (s.balancePaise > 0L) return true;
        }
        return false;
    }
}
