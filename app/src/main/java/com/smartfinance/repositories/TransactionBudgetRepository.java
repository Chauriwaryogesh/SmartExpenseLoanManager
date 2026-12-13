package com.smartfinance.repositories;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.SetOptions;
import com.google.gson.Gson;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.database.AppDatabase;
import com.smartfinance.database.dao.BudgetDao;
import com.smartfinance.database.dao.ExpenseDao;
import com.smartfinance.database.dao.IncomeDao;
import com.smartfinance.database.dao.SyncOutboxDao;
import com.smartfinance.database.entities.BudgetEntity;
import com.smartfinance.database.entities.ExpenseEntity;
import com.smartfinance.database.entities.IncomeEntity;
import com.smartfinance.database.entities.SyncOutboxEntity;
import com.smartfinance.firebase.FirebaseAuthManager;
import com.smartfinance.firebase.FirestoreManager;
import com.smartfinance.models.Budget;
import com.smartfinance.models.Expense;
import com.smartfinance.models.Income;
import com.smartfinance.utils.AppExecutors;
import com.smartfinance.utils.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TransactionBudgetRepository {
    private final FirebaseAuthManager authManager;
    private final FirestoreManager firestoreManager;
    private final IncomeDao incomeDao;
    private final ExpenseDao expenseDao;
    private final BudgetDao budgetDao;
    private final SyncOutboxDao outboxDao;
    private final AppExecutors executors;
    private final Gson gson = new Gson();

    public TransactionBudgetRepository(@NonNull Context context) {
        AppDatabase db = AppDatabase.getInstance(context.getApplicationContext());
        this.authManager = new FirebaseAuthManager();
        this.firestoreManager = new FirestoreManager();
        this.incomeDao = db.incomeDao();
        this.expenseDao = db.expenseDao();
        this.budgetDao = db.budgetDao();
        this.outboxDao = db.syncOutboxDao();
        this.executors = AppExecutors.getInstance();
    }

    @Nullable
    private String uid() {
        FirebaseUser u = authManager.getCurrentUser();
        return u != null ? u.getUid() : null;
    }

    public LiveData<List<Income>> observeAllIncomes() {
        String id = uid();
        if (id == null) return new MutableLiveData<>(new ArrayList<>());
        return Transformations.map(incomeDao.observeAll(id), list -> {
            List<Income> res = new ArrayList<>();
            if (list != null) for (IncomeEntity e : list) res.add(e.toModel());
            return res;
        });
    }

    public LiveData<List<Expense>> observeAllExpenses() {
        String id = uid();
        if (id == null) return new MutableLiveData<>(new ArrayList<>());
        return Transformations.map(expenseDao.observeAll(id), list -> {
            List<Expense> res = new ArrayList<>();
            if (list != null) for (ExpenseEntity e : list) res.add(e.toModel());
            return res;
        });
    }

    public LiveData<List<Budget>> observeBudgetsForMonth(@NonNull String yearMonth) {
        String id = uid();
        if (id == null) return new MutableLiveData<>(new ArrayList<>());
        return Transformations.map(budgetDao.observeForMonth(id, yearMonth), list -> {
            List<Budget> res = new ArrayList<>();
            if (list != null) for (BudgetEntity e : list) res.add(e.toModel());
            return res;
        });
    }

    public void saveIncome(@NonNull Income income, @NonNull MutableLiveData<Resource<Income>> state) {
        String id = uid();
        if (id == null) { state.postValue(Resource.error("User not signed in.", null)); return; }
        state.postValue(Resource.loading(income));
        long now = System.currentTimeMillis();
        if (income.getIncomeId() == null || income.getIncomeId().isEmpty()) {
            income.setIncomeId(UUID.randomUUID().toString());
            income.setCreatedAt(now);
        }
        income.setUserId(id);
        income.setUpdatedAt(now);
        executors.diskIO().execute(() -> {
            incomeDao.upsert(IncomeEntity.fromModel(income));
            firestoreManager.userDoc(id).collection(AppConstants.COLLECTION_INCOMES)
                    .document(income.getIncomeId()).set(income, SetOptions.merge())
                    .addOnSuccessListener(u -> state.postValue(Resource.success(income)))
                    .addOnFailureListener(e -> {
                        enqueueOutbox(id, income.getIncomeId(), "INCOME", "UPSERT", gson.toJson(income));
                        state.postValue(Resource.success(income));
                    });
        });
    }

    public void deleteIncome(@NonNull String incomeId) {
        String id = uid();
        if (id == null) return;
        executors.diskIO().execute(() -> {
            incomeDao.deleteById(incomeId);
            firestoreManager.userDoc(id).collection(AppConstants.COLLECTION_INCOMES)
                    .document(incomeId).delete()
                    .addOnFailureListener(e -> enqueueOutbox(id, incomeId, "INCOME", "DELETE", "{}"));
        });
    }

    public void saveExpense(@NonNull Expense expense, @NonNull MutableLiveData<Resource<Expense>> state) {
        String id = uid();
        if (id == null) { state.postValue(Resource.error("User not signed in.", null)); return; }
        state.postValue(Resource.loading(expense));
        long now = System.currentTimeMillis();
        if (expense.getExpenseId() == null || expense.getExpenseId().isEmpty()) {
            expense.setExpenseId(UUID.randomUUID().toString());
            expense.setCreatedAt(now);
        }
        expense.setUserId(id);
        expense.setUpdatedAt(now);
        executors.diskIO().execute(() -> {
            expenseDao.upsert(ExpenseEntity.fromModel(expense));
            firestoreManager.userDoc(id).collection(AppConstants.COLLECTION_EXPENSES)
                    .document(expense.getExpenseId()).set(expense, SetOptions.merge())
                    .addOnSuccessListener(u -> state.postValue(Resource.success(expense)))
                    .addOnFailureListener(e -> {
                        enqueueOutbox(id, expense.getExpenseId(), "EXPENSE", "UPSERT", gson.toJson(expense));
                        state.postValue(Resource.success(expense));
                    });
        });
    }

    public void deleteExpense(@NonNull String expenseId) {
        String id = uid();
        if (id == null) return;
        executors.diskIO().execute(() -> {
            expenseDao.deleteById(expenseId);
            firestoreManager.userDoc(id).collection(AppConstants.COLLECTION_EXPENSES)
                    .document(expenseId).delete()
                    .addOnFailureListener(e -> enqueueOutbox(id, expenseId, "EXPENSE", "DELETE", "{}"));
        });
    }

    public void saveBudget(@NonNull Budget budget, @NonNull MutableLiveData<Resource<Budget>> state) {
        String id = uid();
        if (id == null) { state.postValue(Resource.error("User not signed in.", null)); return; }
        state.postValue(Resource.loading(budget));
        budget.setUserId(id);
        if (budget.getBudgetId() == null || budget.getBudgetId().isEmpty()) {
            budget.setBudgetId(budget.getYearMonth() + "_" + budget.getCategory());
        }
        budget.setUpdatedAt(System.currentTimeMillis());
        executors.diskIO().execute(() -> {
            budgetDao.upsert(BudgetEntity.fromModel(budget));
            firestoreManager.userDoc(id).collection(AppConstants.COLLECTION_BUDGETS)
                    .document(budget.getBudgetId()).set(budget, SetOptions.merge())
                    .addOnSuccessListener(u -> state.postValue(Resource.success(budget)))
                    .addOnFailureListener(e -> {
                        enqueueOutbox(id, budget.getBudgetId(), "BUDGET", "UPSERT", gson.toJson(budget));
                        state.postValue(Resource.success(budget));
                    });
        });
    }

    private void enqueueOutbox(String userId, String entityId, String entityType, String opType, String payloadJson) {
        outboxDao.insert(new SyncOutboxEntity(
                UUID.randomUUID().toString(), userId, entityId, entityType, opType, payloadJson,
                System.currentTimeMillis(), AppConstants.SYNC_PENDING, 0, null));
    }
}
