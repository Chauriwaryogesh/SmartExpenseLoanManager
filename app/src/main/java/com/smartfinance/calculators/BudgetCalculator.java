package com.smartfinance.calculators;

import com.smartfinance.models.Budget;
import com.smartfinance.models.Expense;

import java.util.List;

/**
 * Evaluates monthly budget utilization, remaining budget, and customizable alert thresholds.
 * Excludes loan EMI/principal repayments from ordinary consumption expenses by default.
 */
public final class BudgetCalculator {

    public static class BudgetStatus {
        public final long limitPaise;
        public final long spentPaise;
        public final long remainingPaise;
        public final int utilizationPercent;
        public final String alertLevel; // OK, ALERT_50, ALERT_75, ALERT_90, EXCEEDED_100

        public BudgetStatus(long limitPaise, long spentPaise, long remainingPaise,
                            int utilizationPercent, String alertLevel) {
            this.limitPaise = limitPaise;
            this.spentPaise = spentPaise;
            this.remainingPaise = remainingPaise;
            this.utilizationPercent = utilizationPercent;
            this.alertLevel = alertLevel;
        }
    }

    private BudgetCalculator() {}

    public static long sumConsumptionExpensesPaise(List<Expense> expenses, String categoryFilter) {
        if (expenses == null) return 0L;
        long total = 0L;
        for (Expense e : expenses) {
            if (e.isDebtRepaymentCategory()) {
                continue; // Keep loan repayments separate from ordinary consumption analytics
            }
            if (categoryFilter == null || "TOTAL".equalsIgnoreCase(categoryFilter)
                    || categoryFilter.equalsIgnoreCase(e.getCategory())) {
                total += Math.max(0L, e.getAmountPaise());
            }
        }
        return total;
    }

    public static long sumDebtRepaymentExpensesPaise(List<Expense> expenses) {
        if (expenses == null) return 0L;
        long total = 0L;
        for (Expense e : expenses) {
            if (e.isDebtRepaymentCategory()) {
                total += Math.max(0L, e.getAmountPaise());
            }
        }
        return total;
    }

    public static BudgetStatus evaluate(Budget budget, long spentPaise) {
        long limit = budget != null ? Math.max(0L, budget.getLimitAmountPaise()) : 0L;
        long remaining = limit - spentPaise;
        int pct = limit > 0L ? (int) ((spentPaise * 100L) / limit) : 0;

        int t50 = budget != null ? budget.getAlert50() : 50;
        int t75 = budget != null ? budget.getAlert75() : 75;
        int t90 = budget != null ? budget.getAlert90() : 90;
        int t100 = budget != null ? budget.getAlert100() : 100;

        String level = "OK";
        if (limit > 0L) {
            if (pct >= t100) level = "EXCEEDED_100";
            else if (pct >= t90) level = "ALERT_90";
            else if (pct >= t75) level = "ALERT_75";
            else if (pct >= t50) level = "ALERT_50";
        }
        return new BudgetStatus(limit, spentPaise, remaining, pct, level);
    }
}
