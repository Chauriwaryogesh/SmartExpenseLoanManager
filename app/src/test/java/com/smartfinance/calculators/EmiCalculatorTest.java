package com.smartfinance.calculators;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.models.EmiSchedule;
import com.smartfinance.models.Loan;
import com.smartfinance.models.LoanDetails;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class EmiCalculatorTest {

    @Test
    public void reducingBalanceEmi_standard1Lakh12Percent12Months() {
        long emi = EmiCalculator.calculateReducingBalanceEmiPaise(
                10000000L, new BigDecimal("12"), 12, AppConstants.FREQ_MONTHLY);
        // Expected: ₹8,884.88 = 888488 paise
        assertEquals(888488L, emi);
    }

    @Test
    public void zeroInterestEmi_dividesPrincipalCleanly() {
        long emi = EmiCalculator.calculateReducingBalanceEmiPaise(
                1200000L, BigDecimal.ZERO, 12, AppConstants.FREQ_MONTHLY);
        assertEquals(100000L, emi);
    }

    @Test
    public void flatInterestEmi_calculatesExpectedInstallment() {
        // ₹1,00,000 at 10% flat for 12 months => ₹1,10,000 / 12 = ₹9,166.67 (916667 paise)
        long emi = EmiCalculator.calculateFlatEmiPaise(
                10000000L, new BigDecimal("10"), 12, AppConstants.FREQ_MONTHLY);
        assertEquals(916667L, emi);
    }

    @Test
    public void monthEndDueDate_handlesLeapYearAnd31stWithoutDrift() {
        LocalDate jan31 = LocalDate.of(2028, 1, 31); // 2028 is leap year
        assertEquals(LocalDate.of(2028, 2, 29),
                EmiCalculator.computeInstallmentDueDate(jan31, 1, AppConstants.FREQ_MONTHLY));
        assertEquals(LocalDate.of(2028, 3, 31),
                EmiCalculator.computeInstallmentDueDate(jan31, 2, AppConstants.FREQ_MONTHLY));
    }

    @Test
    public void partialPaymentAllocation_prioritizesFeesThenInterestThenPrincipal() {
        EmiCalculator.PaymentAllocation alloc = EmiCalculator.allocatePayment(
                500000L, 50000L, 200000L, 600000L, "PARTIAL");
        assertEquals(50000L, alloc.feesPaidPaise);
        assertEquals(200000L, alloc.interestPaidPaise);
        assertEquals(250000L, alloc.principalPaidPaise);
        assertEquals(0L, alloc.excessPaise);
    }

    @Test
    public void policyLoanInterestOnly_keepsPrincipalUntilMaturity() {
        Loan loan = new Loan();
        loan.setLoanId("pol-1");
        loan.setUserId("u-1");
        loan.setLoanType(AppConstants.LOAN_TYPE_INSURANCE_POLICY);
        loan.setPrincipalAmountPaise(10000000L);
        loan.setInterestRate("8");
        loan.setRepaymentFrequency(AppConstants.FREQ_QUARTERLY);
        loan.setTenure(4);
        loan.setFirstDueDate(System.currentTimeMillis());

        LoanDetails details = new LoanDetails();
        details.setPolicyRepaymentStructure(AppConstants.POLICY_STRUCT_QUARTERLY_INTEREST);

        List<EmiSchedule> schedule = EmiCalculator.generateSchedule(loan, details, AppConstants.DEFAULT_TIMEZONE);
        assertEquals(4, schedule.size());
        assertEquals(0L, schedule.get(0).getPrincipalDuePaise());
        assertEquals(200000L, schedule.get(0).getInterestDuePaise());
        assertEquals(10000000L, schedule.get(3).getPrincipalDuePaise());
        assertEquals(0L, schedule.get(3).getClosingPrincipalPaise());
        assertTrue(schedule.get(3).getTotalDuePaise() > 10000000L);
    }
}
