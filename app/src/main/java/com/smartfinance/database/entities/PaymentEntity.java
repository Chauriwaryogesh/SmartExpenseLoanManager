package com.smartfinance.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.smartfinance.models.Payment;

@Entity(
        tableName = "payments",
        indices = {
                @Index(value = {"idempotencyKey"}, unique = true),
                @Index(value = {"userId", "paymentDate"}),
                @Index(value = {"loanId"})
        }
)
public class PaymentEntity {
    @PrimaryKey
    @NonNull
    public String paymentId;
    @NonNull
    public String idempotencyKey;
    @NonNull
    public String userId;
    @NonNull
    public String loanId;
    public String loanName;
    public String lenderName;
    public String loanReference;
    public String emiId;
    public String paymentType;
    public long paymentAmountPaise;
    public long principalAmountPaise;
    public long interestAmountPaise;
    public long lateFeePaise;
    public long outstandingAfterPaymentPaise;
    public long paymentDate;
    public String paymentTime;
    public String paymentMethod;
    public String transactionReference;
    public String bankReference;
    public String notes;
    public String paymentStatus;
    public boolean userRecorded;
    public long createdAt;

    public PaymentEntity(@NonNull String paymentId, @NonNull String idempotencyKey,
                         @NonNull String userId, @NonNull String loanId) {
        this.paymentId = paymentId;
        this.idempotencyKey = idempotencyKey;
        this.userId = userId;
        this.loanId = loanId;
    }

    public static PaymentEntity fromModel(Payment m) {
        PaymentEntity e = new PaymentEntity(m.getPaymentId(), m.getIdempotencyKey(), m.getUserId(), m.getLoanId());
        e.loanName = m.getLoanName();
        e.lenderName = m.getLenderName();
        e.loanReference = m.getLoanReference();
        e.emiId = m.getEmiId();
        e.paymentType = m.getPaymentType();
        e.paymentAmountPaise = m.getPaymentAmountPaise();
        e.principalAmountPaise = m.getPrincipalAmountPaise();
        e.interestAmountPaise = m.getInterestAmountPaise();
        e.lateFeePaise = m.getLateFeePaise();
        e.outstandingAfterPaymentPaise = m.getOutstandingAfterPaymentPaise();
        e.paymentDate = m.getPaymentDate();
        e.paymentTime = m.getPaymentTime();
        e.paymentMethod = m.getPaymentMethod();
        e.transactionReference = m.getTransactionReference();
        e.bankReference = m.getBankReference();
        e.notes = m.getNotes();
        e.paymentStatus = m.getPaymentStatus();
        e.userRecorded = m.isUserRecorded();
        e.createdAt = m.getCreatedAt();
        return e;
    }

    public Payment toModel() {
        Payment m = new Payment();
        m.setPaymentId(paymentId);
        m.setIdempotencyKey(idempotencyKey);
        m.setUserId(userId);
        m.setLoanId(loanId);
        m.setLoanName(loanName);
        m.setLenderName(lenderName);
        m.setLoanReference(loanReference);
        m.setEmiId(emiId);
        m.setPaymentType(paymentType);
        m.setPaymentAmountPaise(paymentAmountPaise);
        m.setPrincipalAmountPaise(principalAmountPaise);
        m.setInterestAmountPaise(interestAmountPaise);
        m.setLateFeePaise(lateFeePaise);
        m.setOutstandingAfterPaymentPaise(outstandingAfterPaymentPaise);
        m.setPaymentDate(paymentDate);
        m.setPaymentTime(paymentTime);
        m.setPaymentMethod(paymentMethod);
        m.setTransactionReference(transactionReference);
        m.setBankReference(bankReference);
        m.setNotes(notes);
        m.setPaymentStatus(paymentStatus);
        m.setUserRecorded(userRecorded);
        m.setCreatedAt(createdAt);
        return m;
    }
}
