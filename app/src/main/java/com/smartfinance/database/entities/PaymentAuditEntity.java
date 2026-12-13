package com.smartfinance.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smartfinance.models.PaymentAudit;

@Entity(tableName = "payment_audits")
public class PaymentAuditEntity {
    @PrimaryKey
    @NonNull
    public String auditId;
    @NonNull
    public String loanId;
    @NonNull
    public String userId;
    public String originalPaymentId;
    public String correctionOrReversalId;
    public String action;
    public String previousValues;
    public String updatedValues;
    public String reason;
    public long timestamp;

    public PaymentAuditEntity(@NonNull String auditId, @NonNull String loanId, @NonNull String userId) {
        this.auditId = auditId;
        this.loanId = loanId;
        this.userId = userId;
    }

    public static PaymentAuditEntity fromModel(PaymentAudit m) {
        PaymentAuditEntity e = new PaymentAuditEntity(m.getAuditId(), m.getLoanId(), m.getUserId());
        e.originalPaymentId = m.getOriginalPaymentId();
        e.correctionOrReversalId = m.getCorrectionOrReversalId();
        e.action = m.getAction();
        e.previousValues = m.getPreviousValues();
        e.updatedValues = m.getUpdatedValues();
        e.reason = m.getReason();
        e.timestamp = m.getTimestamp();
        return e;
    }
}
