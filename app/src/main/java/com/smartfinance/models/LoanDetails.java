package com.smartfinance.models;

/**
 * Specialized loan metadata stored at users/{userId}/loans/{loanId}/loanDetails/details.
 * Supports Credit Card Loan (statement billing), Credit Card Jumbo Loan (Mode A Custom / Mode B Fixed EMI),
 * and Insurance Policy Loan (flexible interest & principal structures).
 * Never stores full card numbers, CVV, PIN, or banking credentials.
 */
public class LoanDetails {
    private String loanId;
    private String userId;

    // --- Credit Card Loan fields (Section 6.2) ---
    private String bankName;
    private String cardName;
    private String cardHolderName;
    private String lastFourDigits; // Strictly <= 4 digits
    private long creditLimitPaise;
    private int statementDateDay; // 1-31
    private String billingCycle;
    private int paymentDueDateDay; // 1-31
    private long totalAmountDuePaise;
    private long minimumAmountDuePaise;
    private long latePaymentChargesPaise;

    // --- Credit Card Jumbo Loan fields (Section 6.3) ---
    private String jumboMode; // CUSTOM or FIXED_EMI
    private long processingFeesPaise;
    private long otherChargesPaise;
    private long fixedEmiAmountPaise;
    private int numberOfEmis;
    private long totalRepaymentAmountPaise;

    // --- Insurance Policy Loan fields (Section 6.4) ---
    private String insuranceCompany;
    private String policyName;
    private String policyNumber;
    private String policyHolder;
    private String interestPaymentFrequency;
    private String principalRepaymentFrequency;
    private String policyRepaymentStructure;

    public LoanDetails() {
        // Required empty constructor for Firestore
    }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getCardName() { return cardName; }
    public void setCardName(String cardName) { this.cardName = cardName; }

    public String getCardHolderName() { return cardHolderName; }
    public void setCardHolderName(String cardHolderName) { this.cardHolderName = cardHolderName; }

    public String getLastFourDigits() { return lastFourDigits; }
    public void setLastFourDigits(String lastFourDigits) {
        if (lastFourDigits != null && lastFourDigits.length() > 4) {
            this.lastFourDigits = lastFourDigits.substring(lastFourDigits.length() - 4);
        } else {
            this.lastFourDigits = lastFourDigits;
        }
    }

    public long getCreditLimitPaise() { return creditLimitPaise; }
    public void setCreditLimitPaise(long creditLimitPaise) { this.creditLimitPaise = creditLimitPaise; }

    public int getStatementDateDay() { return statementDateDay; }
    public void setStatementDateDay(int statementDateDay) { this.statementDateDay = statementDateDay; }

    public String getBillingCycle() { return billingCycle; }
    public void setBillingCycle(String billingCycle) { this.billingCycle = billingCycle; }

    public int getPaymentDueDateDay() { return paymentDueDateDay; }
    public void setPaymentDueDateDay(int paymentDueDateDay) { this.paymentDueDateDay = paymentDueDateDay; }

    public long getTotalAmountDuePaise() { return totalAmountDuePaise; }
    public void setTotalAmountDuePaise(long totalAmountDuePaise) { this.totalAmountDuePaise = totalAmountDuePaise; }

    public long getMinimumAmountDuePaise() { return minimumAmountDuePaise; }
    public void setMinimumAmountDuePaise(long minimumAmountDuePaise) { this.minimumAmountDuePaise = minimumAmountDuePaise; }

    public long getLatePaymentChargesPaise() { return latePaymentChargesPaise; }
    public void setLatePaymentChargesPaise(long latePaymentChargesPaise) { this.latePaymentChargesPaise = latePaymentChargesPaise; }

    public String getJumboMode() { return jumboMode; }
    public void setJumboMode(String jumboMode) { this.jumboMode = jumboMode; }

    public long getProcessingFeesPaise() { return processingFeesPaise; }
    public void setProcessingFeesPaise(long processingFeesPaise) { this.processingFeesPaise = processingFeesPaise; }

    public long getOtherChargesPaise() { return otherChargesPaise; }
    public void setOtherChargesPaise(long otherChargesPaise) { this.otherChargesPaise = otherChargesPaise; }

    public long getFixedEmiAmountPaise() { return fixedEmiAmountPaise; }
    public void setFixedEmiAmountPaise(long fixedEmiAmountPaise) { this.fixedEmiAmountPaise = fixedEmiAmountPaise; }

    public int getNumberOfEmis() { return numberOfEmis; }
    public void setNumberOfEmis(int numberOfEmis) { this.numberOfEmis = numberOfEmis; }

    public long getTotalRepaymentAmountPaise() { return totalRepaymentAmountPaise; }
    public void setTotalRepaymentAmountPaise(long totalRepaymentAmountPaise) { this.totalRepaymentAmountPaise = totalRepaymentAmountPaise; }

    public String getInsuranceCompany() { return insuranceCompany; }
    public void setInsuranceCompany(String insuranceCompany) { this.insuranceCompany = insuranceCompany; }

    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }

    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public String getPolicyHolder() { return policyHolder; }
    public void setPolicyHolder(String policyHolder) { this.policyHolder = policyHolder; }

    public String getInterestPaymentFrequency() { return interestPaymentFrequency; }
    public void setInterestPaymentFrequency(String interestPaymentFrequency) { this.interestPaymentFrequency = interestPaymentFrequency; }

    public String getPrincipalRepaymentFrequency() { return principalRepaymentFrequency; }
    public void setPrincipalRepaymentFrequency(String principalRepaymentFrequency) { this.principalRepaymentFrequency = principalRepaymentFrequency; }

    public String getPolicyRepaymentStructure() { return policyRepaymentStructure; }
    public void setPolicyRepaymentStructure(String policyRepaymentStructure) { this.policyRepaymentStructure = policyRepaymentStructure; }
}
