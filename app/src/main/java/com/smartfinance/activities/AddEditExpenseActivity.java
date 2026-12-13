package com.smartfinance.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityAddEditTransactionBinding;
import com.smartfinance.models.Expense;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;
import com.smartfinance.utils.Resource;
import com.smartfinance.viewmodels.TransactionBudgetViewModel;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Locale;

public class AddEditExpenseActivity extends AppCompatActivity {

    private static final String[] EXPENSE_CATEGORIES = {
            "Food", "Shopping", "Travel", "Rent", "Electricity", "Medical", "Education", "Insurance", "EMI", "Other"
    };
    private static final String[] METHODS = {"UPI", "Debit Card", "Cash", "Bank Transfer", "NEFT", "Other"};

    private ActivityAddEditTransactionBinding binding;
    private TransactionBudgetViewModel viewModel;
    private long dateMillis = System.currentTimeMillis();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditTransactionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarTxn.setTitle("Add Expense");
        binding.toolbarTxn.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarTxn.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(TransactionBudgetViewModel.class);

        binding.actvTxnCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, EXPENSE_CATEGORIES));
        binding.actvTxnCategory.setText("Food", false);
        binding.actvTxnMethod.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, METHODS));
        binding.actvTxnMethod.setText("UPI", false);
        binding.etTxnDate.setText(DateUtils.formatEpochMillis(dateMillis, AppConstants.DEFAULT_TIMEZONE));

        binding.etTxnDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(dateMillis);
            new DatePickerDialog(this, (view, y, m, d) -> {
                Calendar ch = Calendar.getInstance();
                ch.set(y, m, d, 9, 0, 0);
                dateMillis = ch.getTimeInMillis();
                binding.etTxnDate.setText(DateUtils.formatEpochMillis(dateMillis, AppConstants.DEFAULT_TIMEZONE));
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        binding.btnSaveTxn.setOnClickListener(v -> save());
        viewModel.getSaveExpenseState().observe(this, res -> {
            if (res != null && res.getStatus() == Resource.Status.SUCCESS) finish();
        });
    }

    private void save() {
        String title = binding.etTxnTitle.getText() != null ? binding.etTxnTitle.getText().toString().trim() : "";
        String amtStr = binding.etTxnAmount.getText() != null ? binding.etTxnAmount.getText().toString().trim() : "";
        if (title.isEmpty()) { binding.tilTxnTitle.setError("Title is required"); return; }
        long paise;
        try { paise = CurrencyUtils.rupeesToPaise(new BigDecimal(amtStr)); } catch (Exception e) { paise = 0L; }
        if (paise <= 0L) { binding.tilTxnAmount.setError("Enter valid amount"); return; }

        Calendar now = Calendar.getInstance();
        Expense exp = new Expense();
        exp.setTitle(title);
        exp.setAmountPaise(paise);
        exp.setCategory(binding.actvTxnCategory.getText().toString().trim());
        exp.setPaymentMethod(binding.actvTxnMethod.getText().toString().trim());
        exp.setTransactionDate(dateMillis);
        exp.setTransactionTime(String.format(Locale.ROOT, "%02d:%02d", now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE)));
        exp.setDescription(binding.etTxnDesc.getText() != null ? binding.etTxnDesc.getText().toString().trim() : "");
        exp.setRecurring(binding.switchTxnRecurring.isChecked());
        viewModel.saveExpense(exp);
    }
}
