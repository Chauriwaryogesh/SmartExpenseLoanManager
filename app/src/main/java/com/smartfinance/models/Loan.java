package com.smartfinance.models;

import com.smartfinance.constants.AppConstants;

/**
 * Common Loan domain model stored in users/{userId}/loans/{loanId}.
 * All monetary amounts are stored in integer paise (long) and interestRate as exact BigDecimal string.
 */
public class Loan {
    private String loanId;
    private String userId;
    private String loanName;
    private String loanType;
    private String customCategoryName;
    private String lenderName;
    private String accountReference;

    private long principalAmountPaise;
    private long disbursedAmountPaise;
    private long disbursementDate;

    private String interestRate; // Exact decimal string e.g. "12.50"
    private String interestCalculationType;
    private String repaymentFrequency;
    private int tenure;
    private long emiAmountPaise;

    private long startDate;
    private long firstDueDate;
    private long maturityDate;
    private long nextDueDate;

    private long outstandingPrincipalPaise;
    private long totalInterestPaise;
    private long totalPaidPaise;

    private String loanStatus;
    private String notes;
    private long createdAt;
    private long updatedAt;

    public Loan() {
        // Required empty constructor for Firestore
    }

    public int calculateRepaymentProgressPercent() {
        if (principalAmountPaise <= 0L) {
            return AppConstants.LOAN_STATUS_PAID.equals(loanStatus)
                    || AppConstants.LOAN_STATUS_CLOSED.equals(loanStatus) ? 100 : 0;
        }
        long repaidPrincipal = Math.max(0L, principalAmountPaise - outstandingPrincipalPaise);
        long pct = (repaidPrincipal * 100L) / principalAmountPaise;
        return (int) Math.min(100L, Math.max(0L, pct));
    }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getLoanName() { return loanName; }
    public void setLoanName(String loanName) { this.loanName = loanName; }

    public String getLoanType() { return loanType; }
    public void setLoanType(String loanType) { this.loanType = loanType; }

    public String getCustomCategoryName() { return customCategoryName; }
    public void setCustomCategoryName(String customCategoryName) { this.customCategoryName = customCategoryName; }

    public String getLenderName() { return lenderName; }
    public void setLenderName(String lenderName) { this.lenderName = lenderName; }

    public String getAccountReference() { return accountReference; }
    public void setAccountReference(String accountReference) { this.accountReference = accountReference; }

    public long getPrincipalAmountPaise() { return principalAmountPaise; }
    public void setPrincipalAmountPaise(long principalAmountPaise) { this.principalAmountPaise = principalAmountPaise; }

    public long getDisbursedAmountPaise() { return disbursedAmountPaise; }
    public void setDisbursedAmountPaise(long disbursedAmountPaise) { this.disbursedAmountPaise = disbursedAmountPaise; }

    public long getDisbursementDate() { return disbursementDate; }
    public void setDisbursementDate(long disbursementDate) { this.disbursementDate = disbursementDate; }

    public String getInterestRate() { return interestRate; }
    public void setInterestRate(String interestRate) { this.interestRate = interestRate; }

    public String getInterestCalculationType() { return interestCalculationType; }
    public void setInterestCalculationType(String interestCalculationType) { this.interestCalculationType = interestCalculationType; }

    public String getRepaymentFrequency() { return repaymentFrequency; }
    public void setRepaymentFrequency(String repaymentFrequency) { this.repaymentFrequency = repaymentFrequency; }

    public int getTenure() { return tenure; }
    public void setTenure(int tenure) { this.tenure = tenure; }

    public long getEmiAmountPaise() { return emiAmountPaise; }
    public void setEmiAmountPaise(long emiAmountPaise) { this.emiAmountPaise = emiAmountPaise; }

    public long getStartDate() { return startDate; }
    public void setStartDate(long startDate) { this.startDate = startDate; }

    public long getFirstDueDate() { return firstDueDate; }
    public void setFirstDueDate(long firstDueDate) { this.firstDueDate = firstDueDate; }

    public long getMaturityDate() { return maturityDate; }
    public void setMaturityDate(long maturityDate) { this.maturityDate = maturityDate; }

    public long getNextDueDate() { return nextDueDate; }
    public void setNextDueDate(long nextDueDate) { this.nextDueDate = nextDueDate; }

    public long getOutstandingPrincipalPaise() { return outstandingPrincipalPaise; }
    public void setOutstandingPrincipalPaise(long outstandingPrincipalPaise) { this.outstandingPrincipalPaise = outstandingPrincipalPaise; }

    public long getTotalInterestPaise() { return totalInterestPaise; }
    public void setTotalInterestPaise(long totalInterestPaise) { this.totalInterestPaise = totalInterestPaise; }

    public long getTotalPaidPaise() { return totalPaidPaise; }
    public void setTotalPaidPaise(long totalPaidPaise) { this.totalPaidPaise = totalPaidPaise; }

    public String getLoanStatus() { return loanStatus; }
    public void setLoanStatus(String loanStatus) { this.loanStatus = loanStatus; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
