package com.smartfinance.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.smartfinance.models.EmiSchedule;
import com.smartfinance.models.Payment;
import com.smartfinance.repositories.PaymentRepository;
import com.smartfinance.utils.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EmiPaymentViewModel extends AndroidViewModel {
    private final PaymentRepository paymentRepository;
    private final LiveData<List<Payment>> allPayments;

    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> methodFilter = new MutableLiveData<>("ALL");
    private final MediatorLiveData<List<Payment>> filteredPayments = new MediatorLiveData<>();

    private final MutableLiveData<Resource<Integer>> scheduleGenState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Payment>> recordPaymentState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Boolean>> reversePaymentState = new MutableLiveData<>();

    public EmiPaymentViewModel(@NonNull Application application) {
        super(application);
        this.paymentRepository = new PaymentRepository(application);
        this.allPayments = paymentRepository.observeAllPayments();

        filteredPayments.addSource(allPayments, list -> applyFilters());
        filteredPayments.addSource(searchQuery, q -> applyFilters());
        filteredPayments.addSource(methodFilter, m -> applyFilters());
    }

    private void applyFilters() {
        List<Payment> src = allPayments.getValue();
        if (src == null) {
            filteredPayments.setValue(new ArrayList<>());
            return;
        }
        String q = searchQuery.getValue() != null ? searchQuery.getValue().trim().toLowerCase(Locale.ROOT) : "";
        String method = methodFilter.getValue() != null ? methodFilter.getValue() : "ALL";
        List<Payment> out = new ArrayList<>();
        for (Payment p : src) {
            if (!"ALL".equals(method) && !method.equalsIgnoreCase(p.getPaymentMethod())) continue;
            if (!q.isEmpty()) {
                String name = p.getLoanName() != null ? p.getLoanName().toLowerCase(Locale.ROOT) : "";
                String ref = p.getTransactionReference() != null ? p.getTransactionReference().toLowerCase(Locale.ROOT) : "";
                String notes = p.getNotes() != null ? p.getNotes().toLowerCase(Locale.ROOT) : "";
                if (!name.contains(q) && !ref.contains(q) && !notes.contains(q)) continue;
            }
            out.add(p);
        }
        filteredPayments.setValue(out);
    }

    public LiveData<List<EmiSchedule>> observeEmiSchedule(@NonNull String loanId) {
        return paymentRepository.observeEmiSchedule(loanId);
    }

    public LiveData<List<Payment>> getFilteredPayments() { return filteredPayments; }
    public LiveData<Payment> observePaymentById(@NonNull String paymentId) { return paymentRepository.observePaymentById(paymentId); }

    public LiveData<Resource<Integer>> getScheduleGenState() { return scheduleGenState; }
    public LiveData<Resource<Payment>> getRecordPaymentState() { return recordPaymentState; }
    public LiveData<Resource<Boolean>> getReversePaymentState() { return reversePaymentState; }

    public void setSearchQuery(String query) { searchQuery.setValue(query != null ? query : ""); }
    public void setMethodFilter(String method) { methodFilter.setValue(method != null ? method : "ALL"); }

    public void generateSchedule(@NonNull String loanId) {
        paymentRepository.generateAndSaveSchedule(loanId, scheduleGenState);
    }

    public void recordPayment(@NonNull Payment payment) {
        paymentRepository.recordPayment(payment, recordPaymentState);
    }

    public void reversePayment(@NonNull String paymentId, @NonNull String reason) {
        paymentRepository.reversePayment(paymentId, reason, reversePaymentState);
    }
}
