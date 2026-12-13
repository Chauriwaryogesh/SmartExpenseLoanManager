package com.smartfinance.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.SetOptions;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.database.AppDatabase;
import com.smartfinance.database.dao.SyncOutboxDao;
import com.smartfinance.database.entities.SyncOutboxEntity;
import com.smartfinance.firebase.FirestoreManager;
import com.smartfinance.models.Budget;
import com.smartfinance.models.Expense;
import com.smartfinance.models.Income;
import com.smartfinance.models.Loan;
import com.smartfinance.models.LoanDetails;
import com.smartfinance.models.UserProfile;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Processes pending offline Room Outbox operations idempotently when connectivity returns.
 */
public class SyncWorker extends Worker {
    private static final int MAX_RETRIES = 5;
    private static final String UNIQUE_SYNC_WORK = "smart_finance_periodic_sync";
    private final Gson gson = new Gson();

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    public static void schedulePeriodicSync(@NonNull Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(SyncWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build();
        WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(UNIQUE_SYNC_WORK, ExistingPeriodicWorkPolicy.KEEP, request);
    }

    @NonNull
    @Override
    public Result doWork() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return Result.success();
        }
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        SyncOutboxDao outboxDao = db.syncOutboxDao();
        FirestoreManager firestore = new FirestoreManager();

        List<SyncOutboxEntity> pending = outboxDao.getPendingOperationsSync();
        boolean anyTransientFailure = false;

        for (SyncOutboxEntity op : pending) {
            if (op.retryCount >= MAX_RETRIES) continue;
            if (!user.getUid().equals(op.userId)) continue;

            outboxDao.updateStatus(op.operationId, AppConstants.SYNC_IN_PROGRESS, op.retryCount, null);
            try {
                dispatchOperation(firestore, op);
                outboxDao.updateStatus(op.operationId, AppConstants.SYNC_COMPLETED, op.retryCount, null);
            } catch (Exception e) {
                anyTransientFailure = true;
                outboxDao.updateStatus(op.operationId, AppConstants.SYNC_FAILED,
                        op.retryCount + 1, e.getMessage());
            }
        }
        return anyTransientFailure ? Result.retry() : Result.success();
    }

    private void dispatchOperation(FirestoreManager firestore, SyncOutboxEntity op) throws Exception {
        switch (op.entityType) {
            case "USER_PROFILE": {
                UserProfile profile = gson.fromJson(op.payloadJson, UserProfile.class);
                Tasks.await(firestore.saveUserProfile(profile), 20, TimeUnit.SECONDS);
                break;
            }
            case "LOAN": {
                if ("CLOSE".equals(op.operationType)) {
                    JsonObject json = gson.fromJson(op.payloadJson, JsonObject.class);
                    Tasks.await(firestore.closeLoan(
                            op.userId,
                            json.get("loanId").getAsString(),
                            json.get("previousStatus").getAsString(),
                            json.get("reason").getAsString()
                    ), 20, TimeUnit.SECONDS);
                } else {
                    JsonObject json = gson.fromJson(op.payloadJson, JsonObject.class);
                    Loan loan = gson.fromJson(json.get("loan"), Loan.class);
                    LoanDetails details = json.has("details") && !json.get("details").isJsonNull()
                            ? gson.fromJson(json.get("details"), LoanDetails.class) : null;
                    Tasks.await(firestore.saveLoanWithDetails(loan, details), 20, TimeUnit.SECONDS);
                }
                break;
            }
            case "INCOME": {
                if ("DELETE".equals(op.operationType)) {
                    Tasks.await(firestore.userDoc(op.userId).collection(AppConstants.COLLECTION_INCOMES)
                            .document(op.entityId).delete(), 20, TimeUnit.SECONDS);
                } else {
                    Income income = gson.fromJson(op.payloadJson, Income.class);
                    Tasks.await(firestore.userDoc(op.userId).collection(AppConstants.COLLECTION_INCOMES)
                            .document(op.entityId).set(income, SetOptions.merge()), 20, TimeUnit.SECONDS);
                }
                break;
            }
            case "EXPENSE": {
                if ("DELETE".equals(op.operationType)) {
                    Tasks.await(firestore.userDoc(op.userId).collection(AppConstants.COLLECTION_EXPENSES)
                            .document(op.entityId).delete(), 20, TimeUnit.SECONDS);
                } else {
                    Expense expense = gson.fromJson(op.payloadJson, Expense.class);
                    Tasks.await(firestore.userDoc(op.userId).collection(AppConstants.COLLECTION_EXPENSES)
                            .document(op.entityId).set(expense, SetOptions.merge()), 20, TimeUnit.SECONDS);
                }
                break;
            }
            case "BUDGET": {
                Budget budget = gson.fromJson(op.payloadJson, Budget.class);
                Tasks.await(firestore.userDoc(op.userId).collection(AppConstants.COLLECTION_BUDGETS)
                        .document(op.entityId).set(budget, SetOptions.merge()), 20, TimeUnit.SECONDS);
                break;
            }
            default:
                break;
        }
    }
}
