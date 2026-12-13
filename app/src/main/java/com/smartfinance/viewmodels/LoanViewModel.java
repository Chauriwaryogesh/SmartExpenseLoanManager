package com.smartfinance.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.smartfinance.models.Loan;
import com.smartfinance.models.LoanDetails;
import com.smartfinance.repositories.LoanRepository;
import com.smartfinance.utils.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LoanViewModel extends AndroidViewModel {
    private final LoanRepository loanRepository;
    private final LiveData<List<Loan>> allLoans;

    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> statusFilter = new MutableLiveData<>("ALL");
    private final MutableLiveData<String> typeFilter = new MutableLiveData<>("ALL");

    private final MediatorLiveData<List<Loan>> filteredLoans = new MediatorLiveData<>();

    private final MutableLiveData<Resource<Loan>> saveLoanState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Boolean>> closeLoanState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Boolean>> refreshState = new MutableLiveData<>();

    public LoanViewModel(@NonNull Application application) {
        super(application);
        this.loanRepository = new LoanRepository(application);
        this.allLoans = loanRepository.observeAllLoans();

        filteredLoans.addSource(allLoans, loans -> applyFilters());
        filteredLoans.addSource(searchQuery, q -> applyFilters());
        filteredLoans.addSource(statusFilter, s -> applyFilters());
        filteredLoans.addSource(typeFilter, t -> applyFilters());
    }

    private void applyFilters() {
        List<Loan> source = allLoans.getValue();
        if (source == null) {
            filteredLoans.setValue(new ArrayList<>());
            return;
        }
        String q = searchQuery.getValue() != null ? searchQuery.getValue().trim().toLowerCase(Locale.ROOT) : "";
        String status = statusFilter.getValue() != null ? statusFilter.getValue() : "ALL";
        String type = typeFilter.getValue() != null ? typeFilter.getValue() : "ALL";

        List<Loan> result = new ArrayList<>();
        for (Loan loan : source) {
            if (!"ALL".equals(status) && !status.equals(loan.getLoanStatus())) continue;
            if (!"ALL".equals(type) && !type.equals(loan.getLoanType())) continue;
            if (!q.isEmpty()) {
                String name = loan.getLoanName() != null ? loan.getLoanName().toLowerCase(Locale.ROOT) : "";
                String lender = loan.getLenderName() != null ? loan.getLenderName().toLowerCase(Locale.ROOT) : "";
                String ref = loan.getAccountReference() != null ? loan.getAccountReference().toLowerCase(Locale.ROOT) : "";
                if (!name.contains(q) && !lender.contains(q) && !ref.contains(q)) continue;
            }
            result.add(loan);
        }
        filteredLoans.setValue(result);
    }

    public LiveData<List<Loan>> getFilteredLoans() { return filteredLoans; }
    public LiveData<List<Loan>> observeActiveLoans() { return loanRepository.observeActiveLoans(); }
    public LiveData<Long> observeTotalOutstandingPaise() { return loanRepository.observeTotalOutstandingPaise(); }
    public LiveData<Long> observeTotalPrincipalPaise() { return loanRepository.observeTotalPrincipalPaise(); }
    public LiveData<Long> observeTotalRepaidPaise() { return loanRepository.observeTotalRepaidPaise(); }
    public LiveData<Loan> observeLoanById(@NonNull String loanId) { return loanRepository.observeLoanById(loanId); }
    public LiveData<LoanDetails> observeLoanDetails(@NonNull String loanId) { return loanRepository.observeLoanDetails(loanId); }

    public LiveData<Resource<Loan>> getSaveLoanState() { return saveLoanState; }
    public LiveData<Resource<Boolean>> getCloseLoanState() { return closeLoanState; }
    public LiveData<Resource<Boolean>> getRefreshState() { return refreshState; }

    public void setSearchQuery(String query) { searchQuery.setValue(query != null ? query : ""); }
    public void setStatusFilter(String status) { statusFilter.setValue(status != null ? status : "ALL"); }
    public void setTypeFilter(String type) { typeFilter.setValue(type != null ? type : "ALL"); }

    public void refreshFromCloud() { loanRepository.refreshLoansFromCloud(refreshState); }
    public void refreshDetailsFromCloud(@NonNull String loanId) { loanRepository.refreshLoanDetailsFromCloud(loanId); }

    public void saveLoan(@NonNull Loan loan, @Nullable LoanDetails details) {
        loanRepository.saveLoan(loan, details, saveLoanState);
    }

    public void closeLoan(@NonNull String loanId, @NonNull String reason) {
        loanRepository.closeLoan(loanId, reason, closeLoanState);
    }
}
