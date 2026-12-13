package com.smartfinance.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.smartfinance.calculators.EmiCalculator;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityRecordPaymentBinding;
import com.smartfinance.models.Loan;
import com.smartfinance.models.Payment;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;
import com.smartfinance.utils.Resource;
import com.smartfinance.viewmodels.EmiPaymentViewModel;
import com.smartfinance.viewmodels.LoanViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class RecordPaymentActivity extends AppCompatActivity {

    private static final String[] PAYMENT_TYPES = {
            "FULL", "PARTIAL", "ADVANCE", "INTEREST_ONLY", "PRINCIPAL_ONLY", "EXTRA_PRINCIPAL", "LATE_FEE"
    };
    private static final String[] PAYMENT_METHODS = {
            "UPI", "NEFT", "RTGS", "IMPS", "Bank Transfer", "Cash", "Debit Card", "Other"
    };

    private ActivityRecordPaymentBinding binding;
    private EmiPaymentViewModel paymentViewModel;
    private final List<Loan> activeLoans = new ArrayList<>();

    private String selectedLoanId;
    private String linkedEmiId;
    private long paymentDateMillis = System.currentTimeMillis();
    private String paymentTimeStr;
    private final String formIdempotencyKey = UUID.randomUUID().toString();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRecordPaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarRecordPayment.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarRecordPayment.setNavigationOnClickListener(v -> finish());

        paymentViewModel = new ViewModelProvider(this).get(EmiPaymentViewModel.class);
        LoanViewModel loanViewModel = new ViewModelProvider(this).get(LoanViewModel.class);

        selectedLoanId = getIntent().getStringExtra(AppConstants.EXTRA_LOAN_ID);
        linkedEmiId = getIntent().getStringExtra(EmiScheduleActivity.EXTRA_EMI_ID);

        long prefillDue = getIntent().getLongExtra(EmiScheduleActivity.EXTRA_EMI_DUE_PAISE, 0L);
        long prefillPrincipal = getIntent().getLongExtra(EmiScheduleActivity.EXTRA_EMI_PRINCIPAL_PAISE, 0L);
        long prefillInterest = getIntent().getLongExtra(EmiScheduleActivity.EXTRA_EMI_INTEREST_PAISE, 0L);

        if (prefillDue > 0L) binding.etPayAmount.setText(CurrencyUtils.paiseToRupees(prefillDue).toPlainString());
        if (prefillPrincipal > 0L) binding.etPayPrincipal.setText(CurrencyUtils.paiseToRupees(prefillPrincipal).toPlainString());
        if (prefillInterest > 0L) binding.etPayInterest.setText(CurrencyUtils.paiseToRupees(prefillInterest).toPlainString());

        Calendar now = Calendar.getInstance();
        paymentTimeStr = String.format(Locale.ROOT, "%02d:%02d", now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE));
        updateDateTimeFields();

        binding.actvPaymentType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, PAYMENT_TYPES));
        binding.actvPaymentType.setText("FULL", false);
        binding.actvPaymentMethod.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, PAYMENT_METHODS));
        binding.actvPaymentMethod.setText("UPI", false);

        loanViewModel.observeActiveLoans().observe(this, loans -> {
            activeLoans.clear();
            List<String> names = new ArrayList<>();
            int selectedIndex = -1;
            if (loans != null) {
                for (int i = 0; i < loans.size(); i++) {
                    Loan l = loans.get(i);
                    activeLoans.add(l);
                    names.add(l.getLoanName() + " (" + l.getLenderName() + ")");
                    if (selectedLoanId != null && selectedLoanId.equals(l.getLoanId())) {
                        selectedIndex = i;
                    }
                }
            }
            binding.actvPayLoan.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names));
            if (selectedIndex >= 0) {
                binding.actvPayLoan.setText(names.get(selectedIndex), false);
            } else if (!activeLoans.isEmpty() && selectedLoanId == null) {
                selectedLoanId = activeLoans.get(0).getLoanId();
                binding.actvPayLoan.setText(names.get(0), false);
            }
        });

        binding.actvPayLoan.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < activeLoans.size()) {
                selectedLoanId = activeLoans.get(position).getLoanId();
            }
        });

        binding.etPayDate.setOnClickListener(v -> showDatePicker());
        binding.etPayTime.setOnClickListener(v -> showTimePicker());
        binding.btnSubmitPayment.setOnClickListener(v -> submitPayment());

        paymentViewModel.getRecordPaymentState().observe(this, res -> {
            if (res == null) return;
            boolean loading = res.getStatus() == Resource.Status.LOADING;
            binding.progressRecordPayment.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnSubmitPayment.setEnabled(!loading);
            if (res.getStatus() == Resource.Status.SUCCESS && res.getData() != null) {
                Intent intent = new Intent(this, PaymentDetailsActivity.class);
                intent.putExtra(PaymentDetailsActivity.EXTRA_PAYMENT_ID, res.getData().getPaymentId());
                startActivity(intent);
                finish();
            } else if (res.getStatus() == Resource.Status.ERROR) {
                Snackbar.make(binding.getRoot(),
                        res.getMessage() != null ? res.getMessage() : "Unable to record payment.",
                        Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void submitPayment() {
        if (selectedLoanId == null || selectedLoanId.isEmpty()) {
            binding.tilPayLoan.setError("Select a loan");
            return;
        }
        binding.tilPayLoan.setError(null);

        long totalPaise = parsePaise(textOf(binding.etPayAmount));
        if (totalPaise <= 0L) {
            binding.tilPayAmount.setError("Enter valid payment amount");
            return;
        }
        binding.tilPayAmount.setError(null);

        long principalPaise = parsePaise(textOf(binding.etPayPrincipal));
        long interestPaise = parsePaise(textOf(binding.etPayInterest));
        long lateFeePaise = parsePaise(textOf(binding.etPayLateFee));
        String payType = binding.actvPaymentType.getText().toString().trim();

        if (principalPaise == 0L && interestPaise == 0L && lateFeePaise == 0L) {
            EmiCalculator.PaymentAllocation alloc = EmiCalculator.allocatePayment(
                    totalPaise, 0L, 0L, totalPaise, payType);
            lateFeePaise = alloc.feesPaidPaise;
            interestPaise = alloc.interestPaidPaise;
            principalPaise = alloc.principalPaidPaise;
        }

        Payment payment = new Payment();
        payment.setIdempotencyKey(formIdempotencyKey);
        payment.setLoanId(selectedLoanId);
        payment.setEmiId(linkedEmiId);
        payment.setPaymentType(payType);
        payment.setPaymentAmountPaise(totalPaise);
        payment.setPrincipalAmountPaise(principalPaise);
        payment.setInterestAmountPaise(interestPaise);
        payment.setLateFeePaise(lateFeePaise);
        payment.setPaymentDate(paymentDateMillis);
        payment.setPaymentTime(paymentTimeStr);
        payment.setPaymentMethod(binding.actvPaymentMethod.getText().toString().trim());
        payment.setTransactionReference(textOf(binding.etPayTxnRef));
        payment.setBankReference(textOf(binding.etPayBankRef));
        payment.setNotes(textOf(binding.etPayNotes));

        paymentViewModel.recordPayment(payment);
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(paymentDateMillis);
        new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(y, m, d, 9, 0, 0);
            chosen.set(Calendar.MILLISECOND, 0);
            paymentDateMillis = chosen.getTimeInMillis();
            updateDateTimeFields();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            paymentTimeStr = String.format(Locale.ROOT, "%02d:%02d", hourOfDay, minute);
            updateDateTimeFields();
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
    }

    private void updateDateTimeFields() {
        binding.etPayDate.setText(DateUtils.formatEpochMillis(paymentDateMillis, AppConstants.DEFAULT_TIMEZONE));
        binding.etPayTime.setText(paymentTimeStr);
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private long parsePaise(String raw) {
        if (raw == null || raw.isEmpty()) return 0L;
        try {
            BigDecimal bd = new BigDecimal(raw);
            return bd.compareTo(BigDecimal.ZERO) > 0 ? CurrencyUtils.rupeesToPaise(bd) : 0L;
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
