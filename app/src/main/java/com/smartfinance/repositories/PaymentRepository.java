package com.smartfinance.repositories;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.google.firebase.auth.FirebaseUser;
import com.google.gson.Gson;
import com.smartfinance.calculators.EmiCalculator;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.database.AppDatabase;
import com.smartfinance.database.dao.EmiScheduleDao;
import com.smartfinance.database.dao.LoanDao;
import com.smartfinance.database.dao.LoanDetailsDao;
import com.smartfinance.database.dao.PaymentAuditDao;
import com.smartfinance.database.dao.PaymentDao;
import com.smartfinance.database.dao.SyncOutboxDao;
import com.smartfinance.database.entities.EmiScheduleEntity;
import com.smartfinance.database.entities.LoanDetailsEntity;
import com.smartfinance.database.entities.LoanEntity;
import com.smartfinance.database.entities.PaymentAuditEntity;
import com.smartfinance.database.entities.PaymentEntity;
import com.smartfinance.database.entities.SyncOutboxEntity;
import com.smartfinance.firebase.FirebaseAuthManager;
import com.smartfinance.firebase.FirestoreManager;
import com.smartfinance.models.EmiSchedule;
import com.smartfinance.models.Loan;
import com.smartfinance.models.LoanDetails;
import com.smartfinance.models.Payment;
import com.smartfinance.models.PaymentAudit;
import com.smartfinance.utils.AppExecutors;
import com.smartfinance.utils.Resource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PaymentRepository {
    private final FirebaseAuthManager authManager;
    private final FirestoreManager firestoreManager;
    private final LoanDao loanDao;
    private final LoanDetailsDao loanDetailsDao;
    private final EmiScheduleDao emiDao;
    private final PaymentDao paymentDao;
    private final PaymentAuditDao auditDao;
    private final SyncOutboxDao outboxDao;
    private final AppExecutors executors;
    private final Gson gson = new Gson();

    public PaymentRepository(@NonNull Context context) {
        AppDatabase db = AppDatabase.getInstance(context.getApplicationContext());
        this.authManager = new FirebaseAuthManager();
        this.firestoreManager = new FirestoreManager();
        this.loanDao = db.loanDao();
        this.loanDetailsDao = db.loanDetailsDao();
        this.emiDao = db.emiScheduleDao();
        this.paymentDao = db.paymentDao();
        this.auditDao = db.paymentAuditDao();
        this.outboxDao = db.syncOutboxDao();
        this.executors = AppExecutors.getInstance();
    }

    @Nullable
    private String currentUserId() {
        FirebaseUser u = authManager.getCurrentUser();
        return u != null ? u.getUid() : null;
    }

    public LiveData<List<EmiSchedule>> observeEmiSchedule(@NonNull String loanId) {
        return Transformations.map(emiDao.observeByLoanId(loanId), entities -> {
            List<EmiSchedule> list = new ArrayList<>();
            if (entities != null) {
                for (EmiScheduleEntity e : entities) list.add(e.toModel());
            }
            return list;
        });
    }

    public LiveData<List<Payment>> observeAllPayments() {
        String uid = currentUserId();
        if (uid == null) return new MutableLiveData<>(new ArrayList<>());
        return Transformations.map(paymentDao.observeAllPayments(uid), entities -> {
            List<Payment> list = new ArrayList<>();
            if (entities != null) {
                for (PaymentEntity e : entities) list.add(e.toModel());
            }
            return list;
        });
    }

    public LiveData<Payment> observePaymentById(@NonNull String paymentId) {
        return Transformations.map(paymentDao.observeById(paymentId),
                e -> e != null ? e.toModel() : null);
    }

    public void generateAndSaveSchedule(@NonNull String loanId,
                                        @Nullable MutableLiveData<Resource<Integer>> resultLiveData) {
        String uid = currentUserId();
        if (uid == null) {
            if (resultLiveData != null) resultLiveData.postValue(Resource.error("User not signed in.", 0));
            return;
        }
        if (resultLiveData != null) resultLiveData.postValue(Resource.loading(null));
        executors.diskIO().execute(() -> {
            LoanEntity loanEntity = loanDao.getLoanByIdSync(loanId);
            if (loanEntity == null) {
                if (resultLiveData != null) resultLiveData.postValue(Resource.error("Loan not found.", 0));
                return;
            }
            Loan loan = loanEntity.toModel();
            LoanDetailsEntity detailsEntity = loanDetailsDao.getByLoanIdSync(loanId);
            LoanDetails details = detailsEntity != null ? detailsEntity.toModel() : null;

            List<EmiSchedule> generated = EmiCalculator.generateSchedule(loan, details, AppConstants.DEFAULT_TIMEZONE);
            if (!generated.isEmpty()) {
                emiDao.deleteUnpaidForLoan(loanId);
                List<EmiScheduleEntity> toInsert = new ArrayList<>();
                for (EmiSchedule item : generated) {
                    EmiScheduleEntity existing = emiDao.getByIdSync(item.getEmiId());
                    if (existing != null && existing.amountPaidPaise > 0) {
                        continue; // Never corrupt historical paid installments
                    }
                    toInsert.add(EmiScheduleEntity.fromModel(item));
                }
                emiDao.upsertAll(toInsert);

                // Update loan maturity & next due date
                loan.setMaturityDate(generated.get(generated.size() - 1).getDueDate());
                loan.setNextDueDate(generated.get(0).getDueDate());
                loan.setUpdatedAt(System.currentTimeMillis());
                loanDao.upsert(LoanEntity.fromModel(loan));

                firestoreManager.saveEmiScheduleBatch(uid, loanId, generated)
                        .addOnFailureListener(e -> enqueueOutbox(uid, loanId, "EMI_SCHEDULE", "UPSERT_BATCH", gson.toJson(generated)));
            }
            if (resultLiveData != null) resultLiveData.postValue(Resource.success(generated.size()));
        });
    }

    public void recordPayment(@NonNull Payment payment,
                              @NonNull MutableLiveData<Resource<Payment>> resultLiveData) {
        String uid = currentUserId();
        if (uid == null) {
            resultLiveData.postValue(Resource.error("User not signed in.", null));
            return;
        }
        resultLiveData.postValue(Resource.loading(payment));
        executors.diskIO().execute(() -> {
            // Idempotency guard: prevent duplicate payment submission
            if (payment.getIdempotencyKey() == null || payment.getIdempotencyKey().isEmpty()) {
                payment.setIdempotencyKey(UUID.randomUUID().toString());
            }
            PaymentEntity existing = paymentDao.getByIdempotencyKeySync(payment.getIdempotencyKey());
            if (existing != null) {
                resultLiveData.postValue(Resource.success(existing.toModel()));
                return;
            }

            LoanEntity loanEntity = loanDao.getLoanByIdSync(payment.getLoanId());
            if (loanEntity == null) {
                resultLiveData.postValue(Resource.error("Loan not found.", null));
                return;
            }
            Loan loan = loanEntity.toModel();
            if (payment.getPaymentId() == null || payment.getPaymentId().isEmpty()) {
                payment.setPaymentId(UUID.randomUUID().toString());
            }
            payment.setUserId(uid);
            payment.setLoanName(loan.getLoanName());
            payment.setLenderName(loan.getLenderName());
            payment.setLoanReference(loan.getAccountReference());
            payment.setUserRecorded(true);
            payment.setPaymentStatus(AppConstants.PAYMENT_STATUS_RECORDED);
            payment.setCreatedAt(System.currentTimeMillis());

            // Update loan balances strictly separating principal & interest
            long newOutstanding = Math.max(0L, loan.getOutstandingPrincipalPaise() - payment.getPrincipalAmountPaise());
            loan.setOutstandingPrincipalPaise(newOutstanding);
            loan.setTotalPaidPaise(loan.getTotalPaidPaise() + payment.getPaymentAmountPaise());
            loan.setTotalInterestPaise(loan.getTotalInterestPaise() + payment.getInterestAmountPaise());
            if (newOutstanding == 0L && loan.getPrincipalAmountPaise() > 0L) {
                loan.setLoanStatus(AppConstants.LOAN_STATUS_PAID);
            }
            loan.setUpdatedAt(System.currentTimeMillis());
            payment.setOutstandingAfterPaymentPaise(newOutstanding);

            // Update EMI installment if linked
            EmiSchedule updatedEmi = null;
            if (payment.getEmiId() != null && !payment.getEmiId().isEmpty()) {
                EmiScheduleEntity emiEntity = emiDao.getByIdSync(payment.getEmiId());
                if (emiEntity != null) {
                    updatedEmi = emiEntity.toModel();
                    updatedEmi.setAmountPaidPaise(updatedEmi.getAmountPaidPaise() + payment.getPaymentAmountPaise());
                    updatedEmi.setPrincipalPaidPaise(updatedEmi.getPrincipalPaidPaise() + payment.getPrincipalAmountPaise());
                    updatedEmi.setInterestPaidPaise(updatedEmi.getInterestPaidPaise() + payment.getInterestAmountPaise());
                    long rem = Math.max(0L, updatedEmi.getTotalDuePaise() + updatedEmi.getFeesDuePaise() - updatedEmi.getAmountPaidPaise());
                    updatedEmi.setRemainingAmountPaise(rem);
                    updatedEmi.setStatus(rem == 0L ? AppConstants.EMI_STATUS_PAID : AppConstants.EMI_STATUS_PARTIALLY_PAID);
                    emiDao.upsert(EmiScheduleEntity.fromModel(updatedEmi));
                }
            }

            // Refresh nextDueDate to earliest unpaid EMI
            List<EmiScheduleEntity> allEmis = emiDao.getByLoanIdSync(loan.getLoanId());
            for (EmiScheduleEntity e : allEmis) {
                if (!AppConstants.EMI_STATUS_PAID.equals(e.status) && !AppConstants.EMI_STATUS_CANCELLED.equals(e.status)) {
                    loan.setNextDueDate(e.dueDate);
                    break;
                }
            }

            loanDao.upsert(LoanEntity.fromModel(loan));
            paymentDao.upsert(PaymentEntity.fromModel(payment));

            final EmiSchedule finalEmi = updatedEmi;
            firestoreManager.recordPaymentTransaction(loan, finalEmi, payment)
                    .addOnSuccessListener(unused -> resultLiveData.postValue(Resource.success(payment)))
                    .addOnFailureListener(e -> {
                        Map<String, Object> bundle = new HashMap<>();
                        bundle.put("loan", loan);
                        bundle.put("emi", finalEmi);
                        bundle.put("payment", payment);
                        enqueueOutbox(uid, payment.getPaymentId(), "PAYMENT", "RECORD", gson.toJson(bundle));
                        resultLiveData.postValue(Resource.success(payment));
                    });
        });
    }

    public void reversePayment(@NonNull String paymentId, @NonNull String reason,
                               @NonNull MutableLiveData<Resource<Boolean>> resultLiveData) {
        String uid = currentUserId();
        if (uid == null) {
            resultLiveData.postValue(Resource.error("User not signed in.", false));
            return;
        }
        resultLiveData.postValue(Resource.loading(null));
        executors.diskIO().execute(() -> {
            PaymentEntity payEntity = paymentDao.getByIdSync(paymentId);
            if (payEntity == null) {
                resultLiveData.postValue(Resource.error("Payment not found.", false));
                return;
            }
            if (AppConstants.PAYMENT_STATUS_REVERSED.equals(payEntity.paymentStatus)) {
                resultLiveData.postValue(Resource.error("Payment is already reversed.", false));
                return;
            }
            Payment payment = payEntity.toModel();
            String prevStatus = payment.getPaymentStatus();
            payment.setPaymentStatus(AppConstants.PAYMENT_STATUS_REVERSED);

            LoanEntity loanEntity = loanDao.getLoanByIdSync(payment.getLoanId());
            if (loanEntity == null) {
                resultLiveData.postValue(Resource.error("Associated loan not found.", false));
                return;
            }
            Loan loan = loanEntity.toModel();
            loan.setOutstandingPrincipalPaise(loan.getOutstandingPrincipalPaise() + payment.getPrincipalAmountPaise());
            loan.setTotalPaidPaise(Math.max(0L, loan.getTotalPaidPaise() - payment.getPaymentAmountPaise()));
            loan.setTotalInterestPaise(Math.max(0L, loan.getTotalInterestPaise() - payment.getInterestAmountPaise()));
            if (AppConstants.LOAN_STATUS_PAID.equals(loan.getLoanStatus()) && loan.getOutstandingPrincipalPaise() > 0L) {
                loan.setLoanStatus(AppConstants.LOAN_STATUS_ACTIVE);
            }
            loan.setUpdatedAt(System.currentTimeMillis());

            EmiSchedule updatedEmi = null;
            if (payment.getEmiId() != null && !payment.getEmiId().isEmpty()) {
                EmiScheduleEntity emiEntity = emiDao.getByIdSync(payment.getEmiId());
                if (emiEntity != null) {
                    updatedEmi = emiEntity.toModel();
                    updatedEmi.setAmountPaidPaise(Math.max(0L, updatedEmi.getAmountPaidPaise() - payment.getPaymentAmountPaise()));
                    updatedEmi.setPrincipalPaidPaise(Math.max(0L, updatedEmi.getPrincipalPaidPaise() - payment.getPrincipalAmountPaise()));
                    updatedEmi.setInterestPaidPaise(Math.max(0L, updatedEmi.getInterestPaidPaise() - payment.getInterestAmountPaise()));
                    long rem = Math.max(0L, updatedEmi.getTotalDuePaise() + updatedEmi.getFeesDuePaise() - updatedEmi.getAmountPaidPaise());
                    updatedEmi.setRemainingAmountPaise(rem);
                    updatedEmi.setStatus(updatedEmi.getAmountPaidPaise() > 0L
                            ? AppConstants.EMI_STATUS_PARTIALLY_PAID : AppConstants.EMI_STATUS_UPCOMING);
                    emiDao.upsert(EmiScheduleEntity.fromModel(updatedEmi));
                }
            }

            PaymentAudit audit = new PaymentAudit();
            audit.setAuditId(UUID.randomUUID().toString());
            audit.setLoanId(loan.getLoanId());
            audit.setUserId(uid);
            audit.setOriginalPaymentId(payment.getPaymentId());
            audit.setCorrectionOrReversalId(audit.getAuditId());
            audit.setAction("PAYMENT_REVERSED");
            audit.setPreviousValues("status=" + prevStatus + ",amountPaise=" + payment.getPaymentAmountPaise());
            audit.setUpdatedValues("status=" + AppConstants.PAYMENT_STATUS_REVERSED);
            audit.setReason(reason);
            audit.setTimestamp(System.currentTimeMillis());

            loanDao.upsert(LoanEntity.fromModel(loan));
            paymentDao.upsert(PaymentEntity.fromModel(payment));
            auditDao.insert(PaymentAuditEntity.fromModel(audit));

            final EmiSchedule finalEmi = updatedEmi;
            firestoreManager.reversePaymentTransaction(loan, finalEmi, payment, audit)
                    .addOnSuccessListener(unused -> resultLiveData.postValue(Resource.success(true)))
                    .addOnFailureListener(e -> {
                        Map<String, Object> bundle = new HashMap<>();
                        bundle.put("loan", loan);
                        bundle.put("emi", finalEmi);
                        bundle.put("payment", payment);
                        bundle.put("audit", audit);
                        enqueueOutbox(uid, payment.getPaymentId(), "PAYMENT", "REVERSE", gson.toJson(bundle));
                        resultLiveData.postValue(Resource.success(true));
                    });
        });
    }

    private void enqueueOutbox(String userId, String entityId, String entityType, String opType, String payloadJson) {
        outboxDao.insert(new SyncOutboxEntity(
                UUID.randomUUID().toString(),
                userId, entityId, entityType, opType, payloadJson,
                System.currentTimeMillis(), AppConstants.SYNC_PENDING, 0, null
        ));
    }
}
