package com.smartfinance.calculators;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.models.Loan;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DebtPlannerTest {

    private Loan createLoan(String id, String name, long outstandingPaise, String rate, long emiPaise) {
        Loan loan = new Loan();
        loan.setLoanId(id);
        loan.setUserId("user-1");
        loan.setLoanName(name);
        loan.setLoanType(AppConstants.LOAN_TYPE_PERSONAL);
        loan.setLoanStatus(AppConstants.LOAN_STATUS_ACTIVE);
        loan.setPrincipalAmountPaise(outstandingPaise);
        loan.setOutstandingPrincipalPaise(outstandingPaise);
        loan.setInterestRate(rate);
        loan.setTenure(24);
        loan.setEmiAmountPaise(emiPaise);
        return loan;
    }

    @Test
    public void avalancheSavesMoreOrEqualInterestThanNormal() {
        Loan highRate = createLoan("l1", "Credit Card Jumbo", 20000000L, "18.0", 1000000L);
        Loan lowRate = createLoan("l2", "Vehicle Loan", 15000000L, "9.0", 700000L);
        List<Loan> loans = Arrays.asList(highRate, lowRate);
        LocalDate start = LocalDate.of(2026, 1, 1);

        DebtPlanner.PlanResult normal = DebtPlanner.simulate(loans, 0L, DebtPlanner.Strategy.NORMAL, start, 0L);
        DebtPlanner.PlanResult avalanche = DebtPlanner.simulate(
                loans, 500000L, DebtPlanner.Strategy.AVALANCHE, start, normal.totalInterestPaise);

        assertTrue(avalanche.totalInterestPaise < normal.totalInterestPaise);
        assertTrue(avalanche.interestSavedVsNormalPaise > 0L);
        assertTrue(avalanche.totalMonthsToDebtFree < normal.totalMonthsToDebtFree);
        assertEquals(2, avalanche.payoffOrder.size());
    }

    @Test
    public void snowballPrioritizesSmallestBalanceFirst() {
        Loan largeHighRate = createLoan("l1", "Large High Rate", 30000000L, "16.0", 1500000L);
        Loan smallLowRate = createLoan("l2", "Small Low Rate", 4000000L, "8.5", 400000L);
        List<Loan> loans = Arrays.asList(largeHighRate, smallLowRate);
        LocalDate start = LocalDate.of(2026, 1, 1);

        DebtPlanner.PlanResult normal = DebtPlanner.simulate(loans, 0L, DebtPlanner.Strategy.NORMAL, start, 0L);
        DebtPlanner.PlanResult snowball = DebtPlanner.simulate(
                loans, 1000000L, DebtPlanner.Strategy.SNOWBALL, start, normal.totalInterestPaise);

        assertEquals("Small Low Rate", snowball.payoffOrder.get(0).loanName);
        assertTrue(snowball.interestSavedVsNormalPaise > 0L);
    }

    @Test
    public void closedLoansAreIgnored() {
        Loan closed = createLoan("l3", "Closed Loan", 10000000L, "12.0", 500000L);
        closed.setLoanStatus(AppConstants.LOAN_STATUS_CLOSED);
        LocalDate start = LocalDate.of(2026, 1, 1);

        DebtPlanner.PlanResult res = DebtPlanner.simulate(
                Collections.singletonList(closed), 500000L, DebtPlanner.Strategy.AVALANCHE, start, 0L);

        assertEquals(0, res.totalMonthsToDebtFree);
        assertEquals(0L, res.totalInterestPaise);
        assertTrue(res.payoffOrder.isEmpty());
    }
}
