package com.smartfinance.models;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.utils.LoanDisplayUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class LoanModelTest {

    @Test
    public void repaymentProgress_calculatesAccurately() {
        Loan loan = new Loan();
        loan.setPrincipalAmountPaise(10000000L); // ₹1,00,000
        loan.setOutstandingPrincipalPaise(7500000L); // ₹75,000
        loan.setLoanStatus(AppConstants.LOAN_STATUS_ACTIVE);
        assertEquals(25, loan.calculateRepaymentProgressPercent());
    }

    @Test
    public void creditCardDetails_neverStoresMoreThanLastFourDigits() {
        LoanDetails details = new LoanDetails();
        details.setLastFourDigits("4111222233334444");
        assertEquals("4444", details.getLastFourDigits());
    }

    @Test
    public void loanDisplayUtils_mapsCustomCategoryCorrectly() {
        assertEquals("Family Borrowing",
                LoanDisplayUtils.loanTypeLabel(AppConstants.LOAN_TYPE_CUSTOM, "Family Borrowing"));
        assertEquals(AppConstants.LOAN_TYPE_INSURANCE_POLICY,
                LoanDisplayUtils.loanTypeFromLabel("Insurance Policy Loan"));
    }
}
