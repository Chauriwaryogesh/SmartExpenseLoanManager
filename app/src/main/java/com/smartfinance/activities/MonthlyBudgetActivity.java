package com.smartfinance.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.smartfinance.adapters.BudgetAdapter;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityMonthlyBudgetBinding;
import com.smartfinance.models.Budget;
import com.smartfinance.models.Expense;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;
import com.smartfinance.viewmodels.TransactionBudgetViewModel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MonthlyBudgetActivity extends AppCompatActivity {

    private static final String[] BUDGET_CATEGORIES = {
            "TOTAL", "Food", "Shopping", "Travel", "Rent", "Electricity", "Medical", "Education", "Insurance", "Other"
    };

    private ActivityMonthlyBudgetBinding binding;
    private TransactionBudgetViewModel viewModel;
    private BudgetAdapter adapter;
    private String currentYearMonth;
    private List<Budget> latestBudgets = new ArrayList<>();
    private List<Expense> latestExpenses = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMonthlyBudgetBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarBudget.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarBudget.setNavigationOnClickListener(v -> finish());

        LocalDate today = DateUtils.today(AppConstants.DEFAULT_TIMEZONE);
        currentYearMonth = today.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        binding.tvBudgetMonthLabel.setText("Budget Period: " + currentYearMonth);

        adapter = new BudgetAdapter();
        binding.rvBudgets.setLayoutManager(new LinearLayoutManager(this));
        binding.rvBudgets.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(TransactionBudgetViewModel.class);
        viewModel.observeBudgetsForMonth(currentYearMonth).observe(this, budgets -> {
            latestBudgets = budgets != null ? budgets : new ArrayList<>();
            adapter.updateData(latestBudgets, latestExpenses);
        });
        viewModel.observeAllExpenses().observe(this, expenses -> {
            latestExpenses = expenses != null ? expenses : new ArrayList<>();
            adapter.updateData(latestBudgets, latestExpenses);
        });

        binding.btnAddBudget.setOnClickListener(v -> showSetBudgetDialog());
    }

    private void showSetBudgetDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 8);

        Spinner spinner = new Spinner(this);
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, BUDGET_CATEGORIES));
        container.addView(spinner);

        EditText etAmount = new EditText(this);
        etAmount.setHint("Monthly Limit (₹)");
        etAmount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        container.addView(etAmount);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Set Monthly Budget")
                .setView(container)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    String cat = spinner.getSelectedItem().toString();
                    String raw = etAmount.getText().toString().trim();
                    try {
                        long limitPaise = CurrencyUtils.rupeesToPaise(new BigDecimal(raw));
                        if (limitPaise > 0L) {
                            Budget b = new Budget();
                            b.setYearMonth(currentYearMonth);
                            b.setCategory(cat);
                            b.setLimitAmountPaise(limitPaise);
                            viewModel.saveBudget(b);
                        }
                    } catch (Exception ignored) {}
                })
                .show();
    }
}
