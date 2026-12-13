package com.smartfinance.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.smartfinance.models.Loan;

@Entity(
        tableName = "loans",
        indices = {
                @Index(value = {"userId", "loanStatus"}),
                @Index(value = {"userId", "loanType"})
        }
)
public class LoanEntity {
    @PrimaryKey
    @NonNull
    public String loanId;
    @NonNull
    public String userId;
    public String loanName;
    public String loanType;
    public String customCategoryName;
    public String lenderName;
    public String accountReference;
    public long principalAmountPaise;
    public long disbursedAmountPaise;
    public long disbursementDate;
    public String interestRate;
    public String interestCalculationType;
    public String repaymentFrequency;
    public int tenure;
    public long emiAmountPaise;
    public long startDate;
    public long firstDueDate;
    public long maturityDate;
    public long nextDueDate;
    public long outstandingPrincipalPaise;
    public long totalInterestPaise;
    public long totalPaidPaise;
    public String loanStatus;
    public String notes;
    public long createdAt;
    public long updatedAt;

    public LoanEntity(@NonNull String loanId, @NonNull String userId) {
        this.loanId = loanId;
        this.userId = userId;
    }

    public static LoanEntity fromModel(Loan m) {
        LoanEntity e = new LoanEntity(m.getLoanId(), m.getUserId());
        e.loanName = m.getLoanName();
        e.loanType = m.getLoanType();
        e.customCategoryName = m.getCustomCategoryName();
        e.lenderName = m.getLenderName();
        e.accountReference = m.getAccountReference();
        e.principalAmountPaise = m.getPrincipalAmountPaise();
        e.disbursedAmountPaise = m.getDisbursedAmountPaise();
        e.disbursementDate = m.getDisbursementDate();
        e.interestRate = m.getInterestRate();
        e.interestCalculationType = m.getInterestCalculationType();
        e.repaymentFrequency = m.getRepaymentFrequency();
        e.tenure = m.getTenure();
        e.emiAmountPaise = m.getEmiAmountPaise();
        e.startDate = m.getStartDate();
        e.firstDueDate = m.getFirstDueDate();
        e.maturityDate = m.getMaturityDate();
        e.nextDueDate = m.getNextDueDate();
        e.outstandingPrincipalPaise = m.getOutstandingPrincipalPaise();
        e.totalInterestPaise = m.getTotalInterestPaise();
        e.totalPaidPaise = m.getTotalPaidPaise();
        e.loanStatus = m.getLoanStatus();
        e.notes = m.getNotes();
        e.createdAt = m.getCreatedAt();
        e.updatedAt = m.getUpdatedAt();
        return e;
    }

    public Loan toModel() {
        Loan m = new Loan();
        m.setLoanId(loanId);
        m.setUserId(userId);
        m.setLoanName(loanName);
        m.setLoanType(loanType);
        m.setCustomCategoryName(customCategoryName);
        m.setLenderName(lenderName);
        m.setAccountReference(accountReference);
        m.setPrincipalAmountPaise(principalAmountPaise);
        m.setDisbursedAmountPaise(disbursedAmountPaise);
        m.setDisbursementDate(disbursementDate);
        m.setInterestRate(interestRate);
        m.setInterestCalculationType(interestCalculationType);
        m.setRepaymentFrequency(repaymentFrequency);
        m.setTenure(tenure);
        m.setEmiAmountPaise(emiAmountPaise);
        m.setStartDate(startDate);
        m.setFirstDueDate(firstDueDate);
        m.setMaturityDate(maturityDate);
        m.setNextDueDate(nextDueDate);
        m.setOutstandingPrincipalPaise(outstandingPrincipalPaise);
        m.setTotalInterestPaise(totalInterestPaise);
        m.setTotalPaidPaise(totalPaidPaise);
        m.setLoanStatus(loanStatus);
        m.setNotes(notes);
        m.setCreatedAt(createdAt);
        m.setUpdatedAt(updatedAt);
        return m;
    }
}
