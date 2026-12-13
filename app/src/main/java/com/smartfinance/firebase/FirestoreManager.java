package com.smartfinance.firebase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.models.EmiSchedule;
import com.smartfinance.models.Loan;
import com.smartfinance.models.LoanDetails;
import com.smartfinance.models.Payment;
import com.smartfinance.models.PaymentAudit;
import com.smartfinance.models.UserProfile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FirestoreManager {
    private final FirebaseFirestore db;

    public FirestoreManager() {
        this.db = FirebaseFirestore.getInstance();
    }

    public FirebaseFirestore getDb() { return db; }

    public DocumentReference userDoc(@NonNull String userId) {
        return db.collection(AppConstants.COLLECTION_USERS).document(userId);
    }

    public CollectionReference loansCollection(@NonNull String userId) {
        return userDoc(userId).collection(AppConstants.COLLECTION_LOANS);
    }

    public DocumentReference loanDoc(@NonNull String userId, @NonNull String loanId) {
        return loansCollection(userId).document(loanId);
    }

    public DocumentReference loanDetailsDoc(@NonNull String userId, @NonNull String loanId) {
        return loanDoc(userId, loanId)
                .collection(AppConstants.COLLECTION_LOAN_DETAILS)
                .document(AppConstants.DOC_LOAN_DETAILS);
    }

    public CollectionReference emiCollection(@NonNull String userId, @NonNull String loanId) {
        return loanDoc(userId, loanId).collection(AppConstants.COLLECTION_EMI_SCHEDULE);
    }

    public CollectionReference paymentsCollection(@NonNull String userId, @NonNull String loanId) {
        return loanDoc(userId, loanId).collection(AppConstants.COLLECTION_PAYMENTS);
    }

    public CollectionReference auditCollection(@NonNull String userId, @NonNull String loanId) {
        return loanDoc(userId, loanId).collection(AppConstants.COLLECTION_AUDIT_EVENTS);
    }

    // --- User Profile ---
    public Task<DocumentSnapshot> fetchUserProfile(@NonNull String userId) { return userDoc(userId).get(); }
    public Task<Void> saveUserProfile(@NonNull UserProfile profile) {
        return userDoc(profile.getUserId()).set(profile, SetOptions.merge());
    }

    // --- Loans ---
    public Task<Void> saveLoanWithDetails(@NonNull Loan loan, @Nullable LoanDetails details) {
        WriteBatch batch = db.batch();
        batch.set(loanDoc(loan.getUserId(), loan.getLoanId()), loan, SetOptions.merge());
        if (details != null) {
            batch.set(loanDetailsDoc(loan.getUserId(), loan.getLoanId()), details, SetOptions.merge());
        }
        return batch.commit();
    }

    public Task<QuerySnapshot> fetchLoans(@NonNull String userId) {
        return loansCollection(userId).orderBy("updatedAt", Query.Direction.DESCENDING).get();
    }

    public Task<DocumentSnapshot> fetchLoanDetails(@NonNull String userId, @NonNull String loanId) {
        return loanDetailsDoc(userId, loanId).get();
    }

    public Task<Void> closeLoan(@NonNull String userId, @NonNull String loanId,
                                @NonNull String previousStatus, @NonNull String reason) {
        long now = System.currentTimeMillis();
        WriteBatch batch = db.batch();
        Map<String, Object> updates = new HashMap<>();
        updates.put("loanStatus", AppConstants.LOAN_STATUS_CLOSED);
        updates.put("updatedAt", now);
        batch.set(loanDoc(userId, loanId), updates, SetOptions.merge());

        String eventId = UUID.randomUUID().toString();
        Map<String, Object> auditEvent = new HashMap<>();
        auditEvent.put("eventId", eventId);
        auditEvent.put("loanId", loanId);
        auditEvent.put("userId", userId);
        auditEvent.put("action", "LOAN_CLOSED");
        auditEvent.put("previousValues", "loanStatus=" + previousStatus);
        auditEvent.put("updatedValues", "loanStatus=" + AppConstants.LOAN_STATUS_CLOSED);
        auditEvent.put("reason", reason);
        auditEvent.put("timestamp", now);
        batch.set(auditCollection(userId, loanId).document(eventId), auditEvent);
        return batch.commit();
    }

    // --- EMI Schedule ---
    public Task<Void> saveEmiScheduleBatch(@NonNull String userId, @NonNull String loanId,
                                           @NonNull List<EmiSchedule> schedules) {
        WriteBatch batch = db.batch();
        CollectionReference col = emiCollection(userId, loanId);
        for (EmiSchedule emi : schedules) {
            batch.set(col.document(emi.getEmiId()), emi, SetOptions.merge());
        }
        return batch.commit();
    }

    public Task<QuerySnapshot> fetchEmiSchedule(@NonNull String userId, @NonNull String loanId) {
        return emiCollection(userId, loanId).orderBy("installmentNumber", Query.Direction.ASCENDING).get();
    }

    // --- Atomic Payment Recording & Safe Reversal ---
    public Task<Void> recordPaymentTransaction(@NonNull Loan updatedLoan,
                                               @Nullable EmiSchedule updatedEmi,
                                               @NonNull Payment payment) {
        DocumentReference loanRef = loanDoc(payment.getUserId(), payment.getLoanId());
        DocumentReference paymentRef = paymentsCollection(payment.getUserId(), payment.getLoanId())
                .document(payment.getPaymentId());
        DocumentReference emiRef = (updatedEmi != null)
                ? emiCollection(payment.getUserId(), payment.getLoanId()).document(updatedEmi.getEmiId())
                : null;

        return db.runTransaction(transaction -> {
            DocumentSnapshot existingPay = transaction.get(paymentRef);
            if (existingPay.exists()) {
                return null; // Idempotent: already recorded
            }
            transaction.set(paymentRef, payment);
            transaction.set(loanRef, updatedLoan, SetOptions.merge());
            if (emiRef != null && updatedEmi != null) {
                transaction.set(emiRef, updatedEmi, SetOptions.merge());
            }
            return null;
        });
    }

    public Task<Void> reversePaymentTransaction(@NonNull Loan updatedLoan,
                                                @Nullable EmiSchedule updatedEmi,
                                                @NonNull Payment reversedPayment,
                                                @NonNull PaymentAudit audit) {
        DocumentReference loanRef = loanDoc(reversedPayment.getUserId(), reversedPayment.getLoanId());
        DocumentReference paymentRef = paymentsCollection(reversedPayment.getUserId(), reversedPayment.getLoanId())
                .document(reversedPayment.getPaymentId());
        DocumentReference auditRef = auditCollection(reversedPayment.getUserId(), reversedPayment.getLoanId())
                .document(audit.getAuditId());
        DocumentReference emiRef = (updatedEmi != null)
                ? emiCollection(reversedPayment.getUserId(), reversedPayment.getLoanId()).document(updatedEmi.getEmiId())
                : null;

        return db.runTransaction(transaction -> {
            transaction.set(paymentRef, reversedPayment, SetOptions.merge());
            transaction.set(loanRef, updatedLoan, SetOptions.merge());
            if (emiRef != null && updatedEmi != null) {
                transaction.set(emiRef, updatedEmi, SetOptions.merge());
            }
            transaction.set(auditRef, audit);
            return null;
        });
    }

    // --- Account Deletion ---
    public Task<Void> deleteAllUserData(@NonNull String userId) {
        DocumentReference userRef = userDoc(userId);
        Map<String, Object> pendingFlag = new HashMap<>();
        pendingFlag.put("accountStatus", AppConstants.ACCOUNT_STATUS_PENDING_DELETION);

        return userRef.set(pendingFlag, SetOptions.merge())
                .continueWithTask(task -> deleteLoansAndNestedSubcollections(userRef))
                .continueWithTask(task -> deleteSimpleSubcollection(userRef.collection(AppConstants.COLLECTION_INCOMES)))
                .continueWithTask(task -> deleteSimpleSubcollection(userRef.collection(AppConstants.COLLECTION_EXPENSES)))
                .continueWithTask(task -> deleteSimpleSubcollection(userRef.collection(AppConstants.COLLECTION_BUDGETS)))
                .continueWithTask(task -> deleteSimpleSubcollection(userRef.collection(AppConstants.COLLECTION_REMINDERS)))
                .continueWithTask(task -> deleteSimpleSubcollection(userRef.collection(AppConstants.COLLECTION_MONTHLY_REPORTS)))
                .continueWithTask(task -> userRef.delete());
    }

    private Task<Void> deleteLoansAndNestedSubcollections(DocumentReference userRef) {
        CollectionReference loansRef = userRef.collection(AppConstants.COLLECTION_LOANS);
        return loansRef.get().continueWithTask(task -> {
            if (!task.isSuccessful() || task.getResult() == null) return Tasks.forResult(null);
            List<Task<Void>> nestedTasks = new ArrayList<>();
            for (DocumentSnapshot loanDoc : task.getResult().getDocuments()) {
                DocumentReference loanRef = loanDoc.getReference();
                Task<Void> chain = deleteSimpleSubcollection(loanRef.collection(AppConstants.COLLECTION_LOAN_DETAILS))
                        .continueWithTask(t -> deleteSimpleSubcollection(loanRef.collection(AppConstants.COLLECTION_EMI_SCHEDULE)))
                        .continueWithTask(t -> deleteSimpleSubcollection(loanRef.collection(AppConstants.COLLECTION_PAYMENTS)))
                        .continueWithTask(t -> deleteSimpleSubcollection(loanRef.collection(AppConstants.COLLECTION_AUDIT_EVENTS)))
                        .continueWithTask(t -> loanRef.delete());
                nestedTasks.add(chain);
            }
            return Tasks.whenAll(nestedTasks);
        });
    }

    private Task<Void> deleteSimpleSubcollection(CollectionReference collectionRef) {
        return collectionRef.get().continueWithTask(task -> {
            if (!task.isSuccessful() || task.getResult() == null || task.getResult().isEmpty()) {
                return Tasks.forResult(null);
            }
            QuerySnapshot snapshot = task.getResult();
            WriteBatch batch = db.batch();
            for (DocumentSnapshot doc : snapshot.getDocuments()) batch.delete(doc.getReference());
            return batch.commit();
        });
    }
}
