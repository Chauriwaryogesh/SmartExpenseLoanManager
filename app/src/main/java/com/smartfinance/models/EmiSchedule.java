package com.smartfinance.models;

public class EmiSchedule {
    private String emiId;
    private String loanId;
    private String userId;
    private int installmentNumber;
    private long dueDate;

    private long openingPrincipalPaise;
    private long principalDuePaise;
    private long interestDuePaise;
    private long feesDuePaise;
    private long totalDuePaise;

    private long amountPaidPaise;
    private long principalPaidPaise;
    private long interestPaidPaise;
    private long remainingAmountPaise;
    private long closingPrincipalPaise;

    private String status; // UPCOMING, DUE_TODAY, PARTIALLY_PAID, PAID, OVERDUE, CANCELLED

    public EmiSchedule() {}

    public String getEmiId() { return emiId; }
    public void setEmiId(String emiId) { this.emiId = emiId; }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public int getInstallmentNumber() { return installmentNumber; }
    public void setInstallmentNumber(int installmentNumber) { this.installmentNumber = installmentNumber; }

    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }

    public long getOpeningPrincipalPaise() { return openingPrincipalPaise; }
    public void setOpeningPrincipalPaise(long openingPrincipalPaise) { this.openingPrincipalPaise = openingPrincipalPaise; }

    public long getPrincipalDuePaise() { return principalDuePaise; }
    public void setPrincipalDuePaise(long principalDuePaise) { this.principalDuePaise = principalDuePaise; }

    public long getInterestDuePaise() { return interestDuePaise; }
    public void setInterestDuePaise(long interestDuePaise) { this.interestDuePaise = interestDuePaise; }

    public long getFeesDuePaise() { return feesDuePaise; }
    public void setFeesDuePaise(long feesDuePaise) { this.feesDuePaise = feesDuePaise; }

    public long getTotalDuePaise() { return totalDuePaise; }
    public void setTotalDuePaise(long totalDuePaise) { this.totalDuePaise = totalDuePaise; }

    public long getAmountPaidPaise() { return amountPaidPaise; }
    public void setAmountPaidPaise(long amountPaidPaise) { this.amountPaidPaise = amountPaidPaise; }

    public long getPrincipalPaidPaise() { return principalPaidPaise; }
    public void setPrincipalPaidPaise(long principalPaidPaise) { this.principalPaidPaise = principalPaidPaise; }

    public long getInterestPaidPaise() { return interestPaidPaise; }
    public void setInterestPaidPaise(long interestPaidPaise) { this.interestPaidPaise = interestPaidPaise; }

    public long getRemainingAmountPaise() { return remainingAmountPaise; }
    public void setRemainingAmountPaise(long remainingAmountPaise) { this.remainingAmountPaise = remainingAmountPaise; }

    public long getClosingPrincipalPaise() { return closingPrincipalPaise; }
    public void setClosingPrincipalPaise(long closingPrincipalPaise) { this.closingPrincipalPaise = closingPrincipalPaise; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
