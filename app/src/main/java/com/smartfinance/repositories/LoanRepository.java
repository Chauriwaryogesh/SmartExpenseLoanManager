package com.smartfinance.repositories;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.gson.Gson;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.database.AppDatabase;
import com.smartfinance.database.dao.LoanDao;
import com.smartfinance.database.dao.LoanDetailsDao;
import com.smartfinance.database.dao.SyncOutboxDao;
import com.smartfinance.database.entities.LoanDetailsEntity;
import com.smartfinance.database.entities.LoanEntity;
import com.smartfinance.database.entities.SyncOutboxEntity;
import com.smartfinance.firebase.FirebaseAuthManager;
import com.smartfinance.firebase.FirestoreManager;
import com.smartfinance.models.Loan;
import com.smartfinance.models.LoanDetails;
import com.smartfinance.utils.AppExecutors;
import com.smartfinance.utils.Resource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class LoanRepository {
    private final FirebaseAuthManager authManager;
    private final FirestoreManager firestoreManager;
    private final LoanDao loanDao;
    private final LoanDetailsDao loanDetailsDao;
    private final SyncOutboxDao syncOutboxDao;
    private final AppExecutors executors;
    private final Gson gson = new Gson();

    public LoanRepository(@NonNull Context context) {
        Context appContext = context.getApplicationContext();
        this.authManager = new FirebaseAuthManager();
        this.firestoreManager = new FirestoreManager();
        AppDatabase db = AppDatabase.getInstance(appContext);
        this.loanDao = db.loanDao();
        this.loanDetailsDao = db.loanDetailsDao();
        this.syncOutboxDao = db.syncOutboxDao();
        this.executors = AppExecutors.getInstance();
    }

    @Nullable
    private String currentUserId() {
        FirebaseUser user = authManager.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public LiveData<List<Loan>> observeAllLoans() {
        String uid = currentUserId();
        if (uid == null) return new MutableLiveData<>(new ArrayList<>());
        return Transformations.map(loanDao.observeAllLoans(uid), entities -> {
            List<Loan> list = new ArrayList<>();
            if (entities != null) {
                for (LoanEntity e : entities) list.add(e.toModel());
            }
            return list;
        });
    }

    public LiveData<List<Loan>> observeActiveLoans() {
        String uid = currentUserId();
        if (uid == null) return new MutableLiveData<>(new ArrayList<>());
        return Transformations.map(loanDao.observeActiveLoans(uid), entities -> {
            List<Loan> list = new ArrayList<>();
            if (entities != null) {
                for (LoanEntity e : entities) list.add(e.toModel());
            }
            return list;
        });
    }

    public LiveData<Loan> observeLoanById(@NonNull String loanId) {
        return Transformations.map(loanDao.observeLoanById(loanId),
                entity -> entity != null ? entity.toModel() : null);
    }

    public LiveData<LoanDetails> observeLoanDetails(@NonNull String loanId) {
        return Transformations.map(loanDetailsDao.observeByLoanId(loanId),
                entity -> entity != null ? entity.toModel() : null);
    }

    public LiveData<Long> observeTotalOutstandingPaise() {
        String uid = currentUserId();
        if (uid == null) return new MutableLiveData<>(0L);
        return loanDao.observeTotalOutstandingPaise(uid);
    }

    public LiveData<Long> observeTotalPrincipalPaise() {
        String uid = currentUserId();
        if (uid == null) return new MutableLiveData<>(0L);
        return loanDao.observeTotalPrincipalPaise(uid);
    }

    public LiveData<Long> observeTotalRepaidPaise() {
        String uid = currentUserId();
        if (uid == null) return new MutableLiveData<>(0L);
        return loanDao.observeTotalRepaidPaise(uid);
    }

    public void refreshLoansFromCloud(@Nullable MutableLiveData<Resource<Boolean>> statusLiveData) {
        String uid = currentUserId();
        if (uid == null) {
            if (statusLiveData != null) statusLiveData.postValue(Resource.error("User not signed in.", false));
            return;
        }
        if (statusLiveData != null) statusLiveData.postValue(Resource.loading(null));
        firestoreManager.fetchLoans(uid)
                .addOnSuccessListener(snapshot -> executors.diskIO().execute(() -> {
                    List<LoanEntity> entities = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Loan loan = doc.toObject(Loan.class);
                        if (loan != null) {
                            if (loan.getLoanId() == null) loan.setLoanId(doc.getId());
                            if (loan.getUserId() == null) loan.setUserId(uid);
                            entities.add(LoanEntity.fromModel(loan));
                        }
                    }
                    loanDao.upsertAll(entities);
                    if (statusLiveData != null) statusLiveData.postValue(Resource.success(true));
                }))
                .addOnFailureListener(e -> {
                    if (statusLiveData != null) {
                        statusLiveData.postValue(Resource.error(
                                e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Unable to refresh loans.", false));
                    }
                });
    }

    public void refreshLoanDetailsFromCloud(@NonNull String loanId) {
        String uid = currentUserId();
        if (uid == null) return;
        firestoreManager.fetchLoanDetails(uid, loanId)
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        LoanDetails details = doc.toObject(LoanDetails.class);
                        if (details != null) {
                            details.setLoanId(loanId);
                            details.setUserId(uid);
                            executors.diskIO().execute(() -> loanDetailsDao.upsert(LoanDetailsEntity.fromModel(details)));
                        }
                    }
                });
    }

    public void saveLoan(@NonNull Loan loan, @Nullable LoanDetails details,
                         @NonNull MutableLiveData<Resource<Loan>> resultLiveData) {
        String uid = currentUserId();
        if (uid == null) {
            resultLiveData.postValue(Resource.error("Please sign in to save loans.", null));
            return;
        }
        resultLiveData.postValue(Resource.loading(loan));
        long now = System.currentTimeMillis();
        if (loan.getLoanId() == null || loan.getLoanId().isEmpty()) {
            loan.setLoanId(UUID.randomUUID().toString());
            loan.setCreatedAt(now);
        }
        loan.setUserId(uid);
        loan.setUpdatedAt(now);
        if (loan.getLoanStatus() == null || loan.getLoanStatus().isEmpty()) {
            loan.setLoanStatus(AppConstants.LOAN_STATUS_ACTIVE);
        }

        if (details != null) {
            details.setLoanId(loan.getLoanId());
            details.setUserId(uid);
        }

        executors.diskIO().execute(() -> {
            loanDao.upsert(LoanEntity.fromModel(loan));
            if (details != null) {
                loanDetailsDao.upsert(LoanDetailsEntity.fromModel(details));
            }
            firestoreManager.saveLoanWithDetails(loan, details)
                    .addOnSuccessListener(unused -> resultLiveData.postValue(Resource.success(loan)))
                    .addOnFailureListener(e -> {
                        Map<String, Object> bundle = new HashMap<>();
                        bundle.put("loan", loan);
                        bundle.put("details", details);
                        enqueueOutbox(uid, loan.getLoanId(), "LOAN", "UPSERT", gson.toJson(bundle));
                        resultLiveData.postValue(Resource.success(loan));
                    });
        });
    }

    public void closeLoan(@NonNull String loanId, @NonNull String reason,
                          @NonNull MutableLiveData<Resource<Boolean>> resultLiveData) {
        String uid = currentUserId();
        if (uid == null) {
            resultLiveData.postValue(Resource.error("User not signed in.", false));
            return;
        }
        resultLiveData.postValue(Resource.loading(null));
        executors.diskIO().execute(() -> {
            LoanEntity entity = loanDao.getLoanByIdSync(loanId);
            if (entity == null) {
                resultLiveData.postValue(Resource.error("Loan not found.", false));
                return;
            }
            String prevStatus = entity.loanStatus != null ? entity.loanStatus : AppConstants.LOAN_STATUS_ACTIVE;
            entity.loanStatus = AppConstants.LOAN_STATUS_CLOSED;
            entity.updatedAt = System.currentTimeMillis();
            loanDao.upsert(entity);

            firestoreManager.closeLoan(uid, loanId, prevStatus, reason)
                    .addOnSuccessListener(unused -> resultLiveData.postValue(Resource.success(true)))
                    .addOnFailureListener(e -> {
                        Map<String, Object> payload = new HashMap<>();
                        payload.put("loanId", loanId);
                        payload.put("previousStatus", prevStatus);
                        payload.put("reason", reason);
                        enqueueOutbox(uid, loanId, "LOAN", "CLOSE", gson.toJson(payload));
                        resultLiveData.postValue(Resource.success(true));
                    });
        });
    }

    private void enqueueOutbox(String userId, String entityId, String entityType, String opType, String payloadJson) {
        syncOutboxDao.insert(new SyncOutboxEntity(
                UUID.randomUUID().toString(),
                userId,
                entityId,
                entityType,
                opType,
                payloadJson,
                System.currentTimeMillis(),
                AppConstants.SYNC_PENDING,
                0,
                null
        ));
    }
}
