package com.smartfinance.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.smartfinance.calculators.BudgetCalculator;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.FragmentReportsBinding;
import com.smartfinance.models.Expense;
import com.smartfinance.models.Income;
import com.smartfinance.models.Loan;
import com.smartfinance.models.Payment;
import com.smartfinance.reports.ReportGenerator;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.viewmodels.EmiPaymentViewModel;
import com.smartfinance.viewmodels.LoanViewModel;
import com.smartfinance.viewmodels.TransactionBudgetViewModel;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReportsFragment extends Fragment {
    private static final String[] REPORT_TYPES = {
            "Monthly Income Report",
            "Monthly Expense Report",
            "Loan-wise Outstanding Report",
            "Loan Repayment Report",
            "Interest Paid Report",
            "Upcoming Payments Report",
            "Overdue Payments Report",
            "Payment History Report",
            "Budget Utilization Report",
            "Annual Financial Summary"
    };

    private static final String[] DATE_FILTERS = {
            "Current Month", "Previous Month", "Last 3 Months", "Last 6 Months", "Current Year", "All Recorded"
    };

    private FragmentReportsBinding binding;
    private List<Loan> loans = new ArrayList<>();
    private List<Income> incomes = new ArrayList<>();
    private List<Expense> expenses = new ArrayList<>();
    private List<Payment> payments = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentReportsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.actvReportType.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, REPORT_TYPES));
        binding.actvReportType.setText(REPORT_TYPES[2], false);
        binding.actvDateFilter.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, DATE_FILTERS));
        binding.actvDateFilter.setText(DATE_FILTERS[0], false);

        LoanViewModel loanVM = new ViewModelProvider(requireActivity()).get(LoanViewModel.class);
        TransactionBudgetViewModel txnVM = new ViewModelProvider(requireActivity()).get(TransactionBudgetViewModel.class);
        EmiPaymentViewModel payVM = new ViewModelProvider(requireActivity()).get(EmiPaymentViewModel.class);

        loanVM.getFilteredLoans().observe(getViewLifecycleOwner(), list -> { loans = list != null ? list : new ArrayList<>(); updatePreview(); });
        txnVM.observeAllIncomes().observe(getViewLifecycleOwner(), list -> { incomes = list != null ? list : new ArrayList<>(); updatePreview(); });
        txnVM.observeAllExpenses().observe(getViewLifecycleOwner(), list -> { expenses = list != null ? list : new ArrayList<>(); updatePreview(); });
        payVM.getFilteredPayments().observe(getViewLifecycleOwner(), list -> { payments = list != null ? list : new ArrayList<>(); updatePreview(); });

        binding.actvReportType.setOnItemClickListener((p, v, pos, id) -> updatePreview());
        binding.actvDateFilter.setOnItemClickListener((p, v, pos, id) -> updatePreview());

        binding.btnExportReportCsv.setOnClickListener(v -> exportCsv());
        binding.btnExportReportPdf.setOnClickListener(v -> exportPdf());
    }

    private List<String> buildSummaryLines() {
        String cur = AppConstants.DEFAULT_CURRENCY;
        long totalOut = 0L, totalPaid = 0L, totalInt = 0L;
        for (Loan l : loans) {
            totalOut += l.getOutstandingPrincipalPaise();
            totalPaid += l.getTotalPaidPaise();
            totalInt += l.getTotalInterestPaise();
        }
        long incSum = 0L;
        for (Income i : incomes) incSum += i.getAmountPaise();
        long expSum = BudgetCalculator.sumConsumptionExpensesPaise(expenses, "TOTAL");
        long debtSum = BudgetCalculator.sumDebtRepaymentExpensesPaise(expenses);

        return Arrays.asList(
                "Report: " + binding.actvReportType.getText().toString(),
                "Filter: " + binding.actvDateFilter.getText().toString(),
                "Active/Total Loans: " + loans.size(),
                "Total Outstanding Principal: " + CurrencyUtils.formatPaise(totalOut, cur),
                "Total Loan Amount Repaid: " + CurrencyUtils.formatPaise(totalPaid, cur),
                "Total Interest Paid: " + CurrencyUtils.formatPaise(totalInt, cur),
                "Recorded Payments Count: " + payments.size(),
                "Total Income: " + CurrencyUtils.formatPaise(incSum, cur),
                "Total Consumption Expenses: " + CurrencyUtils.formatPaise(expSum, cur),
                "Separate Debt/EMI Outflow: " + CurrencyUtils.formatPaise(debtSum, cur)
        );
    }

    private void updatePreview() {
        StringBuilder sb = new StringBuilder();
        for (String line : buildSummaryLines()) sb.append(line).append("
");
        binding.tvReportPreview.setText(sb.toString().trim());
    }

    private void exportCsv() {
        try {
            File f = ReportGenerator.exportFinancialCsv(requireContext(),
                    binding.actvReportType.getText().toString(), loans, incomes, expenses, payments);
            shareFile(f, "text/csv", "Share Financial CSV Report");
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "CSV export failed.", Snackbar.LENGTH_LONG).show();
        }
    }

    private void exportPdf() {
        try {
            File f = ReportGenerator.exportSummaryPdf(requireContext(),
                    binding.actvReportType.getText().toString(),
                    binding.actvDateFilter.getText().toString(),
                    buildSummaryLines());
            shareFile(f, "application/pdf", "Share Financial PDF Report");
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "PDF export failed.", Snackbar.LENGTH_LONG).show();
        }
    }

    private void shareFile(File file, String mime, String chooserTitle) {
        Uri uri = FileProvider.getUriForFile(requireContext(), requireContext().getPackageName() + ".fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mime);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, chooserTitle));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
