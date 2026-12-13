package com.smartfinance.models;

public class PaymentAudit {
    private String auditId;
    private String loanId;
    private String userId;
    private String originalPaymentId;
    private String correctionOrReversalId;
    private String action;
    private String previousValues;
    private String updatedValues;
    private String reason;
    private long timestamp;

    public PaymentAudit() {}

    public String getAuditId() { return auditId; }
    public void setAuditId(String auditId) { this.auditId = auditId; }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getOriginalPaymentId() { return originalPaymentId; }
    public void setOriginalPaymentId(String originalPaymentId) { this.originalPaymentId = originalPaymentId; }

    public String getCorrectionOrReversalId() { return correctionOrReversalId; }
    public void setCorrectionOrReversalId(String correctionOrReversalId) { this.correctionOrReversalId = correctionOrReversalId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getPreviousValues() { return previousValues; }
    public void setPreviousValues(String previousValues) { this.previousValues = previousValues; }

    public String getUpdatedValues() { return updatedValues; }
    public void setUpdatedValues(String updatedValues) { this.updatedValues = updatedValues; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
