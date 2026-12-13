package com.smartfinance.models;

public class Payment {
    private String paymentId;
    private String idempotencyKey;
    private String userId;
    private String loanId;
    private String loanName;
    private String lenderName;
    private String loanReference;
    private String emiId; // Optional

    private String paymentType; // FULL, PARTIAL, ADVANCE, INTEREST_ONLY, PRINCIPAL_ONLY, EXTRA_PRINCIPAL, LATE_FEE
    private long paymentAmountPaise;
    private long principalAmountPaise;
    private long interestAmountPaise;
    private long lateFeePaise;
    private long outstandingAfterPaymentPaise;

    private long paymentDate;
    private String paymentTime; // HH:mm
    private String paymentMethod; // UPI, NEFT, RTGS, IMPS, Bank Transfer, Cash, Debit Card, Other
    private String transactionReference;
    private String bankReference;
    private String notes;
    private String paymentStatus; // RECORDED, CONFIRMED, REVERSED
    private boolean userRecorded = true;
    private long createdAt;

    public Payment() {}

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getLoanName() { return loanName; }
    public void setLoanName(String loanName) { this.loanName = loanName; }

    public String getLenderName() { return lenderName; }
    public void setLenderName(String lenderName) { this.lenderName = lenderName; }

    public String getLoanReference() { return loanReference; }
    public void setLoanReference(String loanReference) { this.loanReference = loanReference; }

    public String getEmiId() { return emiId; }
    public void setEmiId(String emiId) { this.emiId = emiId; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public long getPaymentAmountPaise() { return paymentAmountPaise; }
    public void setPaymentAmountPaise(long paymentAmountPaise) { this.paymentAmountPaise = paymentAmountPaise; }

    public long getPrincipalAmountPaise() { return principalAmountPaise; }
    public void setPrincipalAmountPaise(long principalAmountPaise) { this.principalAmountPaise = principalAmountPaise; }

    public long getInterestAmountPaise() { return interestAmountPaise; }
    public void setInterestAmountPaise(long interestAmountPaise) { this.interestAmountPaise = interestAmountPaise; }

    public long getLateFeePaise() { return lateFeePaise; }
    public void setLateFeePaise(long lateFeePaise) { this.lateFeePaise = lateFeePaise; }

    public long getOutstandingAfterPaymentPaise() { return outstandingAfterPaymentPaise; }
    public void setOutstandingAfterPaymentPaise(long outstandingAfterPaymentPaise) { this.outstandingAfterPaymentPaise = outstandingAfterPaymentPaise; }

    public long getPaymentDate() { return paymentDate; }
    public void setPaymentDate(long paymentDate) { this.paymentDate = paymentDate; }

    public String getPaymentTime() { return paymentTime; }
    public void setPaymentTime(String paymentTime) { this.paymentTime = paymentTime; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }

    public String getBankReference() { return bankReference; }
    public void setBankReference(String bankReference) { this.bankReference = bankReference; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public boolean isUserRecorded() { return userRecorded; }
    public void setUserRecorded(boolean userRecorded) { this.userRecorded = userRecorded; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
