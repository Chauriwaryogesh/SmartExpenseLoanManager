package com.smartfinance.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.smartfinance.models.Budget;
import com.smartfinance.models.Expense;
import com.smartfinance.models.Income;
import com.smartfinance.repositories.TransactionBudgetRepository;
import com.smartfinance.utils.Resource;

import java.util.List;

public class TransactionBudgetViewModel extends AndroidViewModel {
    private final TransactionBudgetRepository repository;
    private final MutableLiveData<Resource<Income>> saveIncomeState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Expense>> saveExpenseState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Budget>> saveBudgetState = new MutableLiveData<>();

    public TransactionBudgetViewModel(@NonNull Application application) {
        super(application);
        this.repository = new TransactionBudgetRepository(application);
    }

    public LiveData<List<Income>> observeAllIncomes() { return repository.observeAllIncomes(); }
    public LiveData<List<Expense>> observeAllExpenses() { return repository.observeAllExpenses(); }
    public LiveData<List<Budget>> observeBudgetsForMonth(@NonNull String yearMonth) {
        return repository.observeBudgetsForMonth(yearMonth);
    }

    public LiveData<Resource<Income>> getSaveIncomeState() { return saveIncomeState; }
    public LiveData<Resource<Expense>> getSaveExpenseState() { return saveExpenseState; }
    public LiveData<Resource<Budget>> getSaveBudgetState() { return saveBudgetState; }

    public void saveIncome(@NonNull Income income) { repository.saveIncome(income, saveIncomeState); }
    public void deleteIncome(@NonNull String incomeId) { repository.deleteIncome(incomeId); }
    public void saveExpense(@NonNull Expense expense) { repository.saveExpense(expense, saveExpenseState); }
    public void deleteExpense(@NonNull String expenseId) { repository.deleteExpense(expenseId); }
    public void saveBudget(@NonNull Budget budget) { repository.saveBudget(budget, saveBudgetState); }
}
