package com.smartfinance.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.smartfinance.models.EmiSchedule;

@Entity(
        tableName = "emi_schedules",
        indices = {
                @Index(value = {"loanId", "installmentNumber"}),
                @Index(value = {"userId", "dueDate", "status"})
        }
)
public class EmiScheduleEntity {
    @PrimaryKey
    @NonNull
    public String emiId;
    @NonNull
    public String loanId;
    @NonNull
    public String userId;
    public int installmentNumber;
    public long dueDate;
    public long openingPrincipalPaise;
    public long principalDuePaise;
    public long interestDuePaise;
    public long feesDuePaise;
    public long totalDuePaise;
    public long amountPaidPaise;
    public long principalPaidPaise;
    public long interestPaidPaise;
    public long remainingAmountPaise;
    public long closingPrincipalPaise;
    public String status;

    public EmiScheduleEntity(@NonNull String emiId, @NonNull String loanId, @NonNull String userId) {
        this.emiId = emiId;
        this.loanId = loanId;
        this.userId = userId;
    }

    public static EmiScheduleEntity fromModel(EmiSchedule m) {
        EmiScheduleEntity e = new EmiScheduleEntity(m.getEmiId(), m.getLoanId(), m.getUserId());
        e.installmentNumber = m.getInstallmentNumber();
        e.dueDate = m.getDueDate();
        e.openingPrincipalPaise = m.getOpeningPrincipalPaise();
        e.principalDuePaise = m.getPrincipalDuePaise();
        e.interestDuePaise = m.getInterestDuePaise();
        e.feesDuePaise = m.getFeesDuePaise();
        e.totalDuePaise = m.getTotalDuePaise();
        e.amountPaidPaise = m.getAmountPaidPaise();
        e.principalPaidPaise = m.getPrincipalPaidPaise();
        e.interestPaidPaise = m.getInterestPaidPaise();
        e.remainingAmountPaise = m.getRemainingAmountPaise();
        e.closingPrincipalPaise = m.getClosingPrincipalPaise();
        e.status = m.getStatus();
        return e;
    }

    public EmiSchedule toModel() {
        EmiSchedule m = new EmiSchedule();
        m.setEmiId(emiId);
        m.setLoanId(loanId);
        m.setUserId(userId);
        m.setInstallmentNumber(installmentNumber);
        m.setDueDate(dueDate);
        m.setOpeningPrincipalPaise(openingPrincipalPaise);
        m.setPrincipalDuePaise(principalDuePaise);
        m.setInterestDuePaise(interestDuePaise);
        m.setFeesDuePaise(feesDuePaise);
        m.setTotalDuePaise(totalDuePaise);
        m.setAmountPaidPaise(amountPaidPaise);
        m.setPrincipalPaidPaise(principalPaidPaise);
        m.setInterestPaidPaise(interestPaidPaise);
        m.setRemainingAmountPaise(remainingAmountPaise);
        m.setClosingPrincipalPaise(closingPrincipalPaise);
        m.setStatus(status);
        return m;
    }
}
