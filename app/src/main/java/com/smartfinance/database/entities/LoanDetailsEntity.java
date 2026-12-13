package com.smartfinance.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smartfinance.models.LoanDetails;

@Entity(tableName = "loan_details")
public class LoanDetailsEntity {
    @PrimaryKey
    @NonNull
    public String loanId;
    @NonNull
    public String userId;

    public String bankName;
    public String cardName;
    public String cardHolderName;
    public String lastFourDigits;
    public long creditLimitPaise;
    public int statementDateDay;
    public String billingCycle;
    public int paymentDueDateDay;
    public long totalAmountDuePaise;
    public long minimumAmountDuePaise;
    public long latePaymentChargesPaise;

    public String jumboMode;
    public long processingFeesPaise;
    public long otherChargesPaise;
    public long fixedEmiAmountPaise;
    public int numberOfEmis;
    public long totalRepaymentAmountPaise;

    public String insuranceCompany;
    public String policyName;
    public String policyNumber;
    public String policyHolder;
    public String interestPaymentFrequency;
    public String principalRepaymentFrequency;
    public String policyRepaymentStructure;

    public LoanDetailsEntity(@NonNull String loanId, @NonNull String userId) {
        this.loanId = loanId;
        this.userId = userId;
    }

    public static LoanDetailsEntity fromModel(LoanDetails m) {
        LoanDetailsEntity e = new LoanDetailsEntity(m.getLoanId(), m.getUserId());
        e.bankName = m.getBankName();
        e.cardName = m.getCardName();
        e.cardHolderName = m.getCardHolderName();
        e.lastFourDigits = m.getLastFourDigits();
        e.creditLimitPaise = m.getCreditLimitPaise();
        e.statementDateDay = m.getStatementDateDay();
        e.billingCycle = m.getBillingCycle();
        e.paymentDueDateDay = m.getPaymentDueDateDay();
        e.totalAmountDuePaise = m.getTotalAmountDuePaise();
        e.minimumAmountDuePaise = m.getMinimumAmountDuePaise();
        e.latePaymentChargesPaise = m.getLatePaymentChargesPaise();
        e.jumboMode = m.getJumboMode();
        e.processingFeesPaise = m.getProcessingFeesPaise();
        e.otherChargesPaise = m.getOtherChargesPaise();
        e.fixedEmiAmountPaise = m.getFixedEmiAmountPaise();
        e.numberOfEmis = m.getNumberOfEmis();
        e.totalRepaymentAmountPaise = m.getTotalRepaymentAmountPaise();
        e.insuranceCompany = m.getInsuranceCompany();
        e.policyName = m.getPolicyName();
        e.policyNumber = m.getPolicyNumber();
        e.policyHolder = m.getPolicyHolder();
        e.interestPaymentFrequency = m.getInterestPaymentFrequency();
        e.principalRepaymentFrequency = m.getPrincipalRepaymentFrequency();
        e.policyRepaymentStructure = m.getPolicyRepaymentStructure();
        return e;
    }

    public LoanDetails toModel() {
        LoanDetails m = new LoanDetails();
        m.setLoanId(loanId);
        m.setUserId(userId);
        m.setBankName(bankName);
        m.setCardName(cardName);
        m.setCardHolderName(cardHolderName);
        m.setLastFourDigits(lastFourDigits);
        m.setCreditLimitPaise(creditLimitPaise);
        m.setStatementDateDay(statementDateDay);
        m.setBillingCycle(billingCycle);
        m.setPaymentDueDateDay(paymentDueDateDay);
        m.setTotalAmountDuePaise(totalAmountDuePaise);
        m.setMinimumAmountDuePaise(minimumAmountDuePaise);
        m.setLatePaymentChargesPaise(latePaymentChargesPaise);
        m.setJumboMode(jumboMode);
        m.setProcessingFeesPaise(processingFeesPaise);
        m.setOtherChargesPaise(otherChargesPaise);
        m.setFixedEmiAmountPaise(fixedEmiAmountPaise);
        m.setNumberOfEmis(numberOfEmis);
        m.setTotalRepaymentAmountPaise(totalRepaymentAmountPaise);
        m.setInsuranceCompany(insuranceCompany);
        m.setPolicyName(policyName);
        m.setPolicyNumber(policyNumber);
        m.setPolicyHolder(policyHolder);
        m.setInterestPaymentFrequency(interestPaymentFrequency);
        m.setPrincipalRepaymentFrequency(principalRepaymentFrequency);
        m.setPolicyRepaymentStructure(policyRepaymentStructure);
        return m;
    }
}
