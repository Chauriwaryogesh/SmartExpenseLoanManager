package com.smartfinance.fragments;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.smartfinance.activities.DebtPlannerActivity;
import com.smartfinance.activities.FinancialCalendarActivity;
import com.smartfinance.activities.PaymentHistoryActivity;
import com.smartfinance.activities.PrepaymentCalculatorActivity;
import com.smartfinance.calculators.BudgetCalculator;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.FragmentDashboardBinding;
import com.smartfinance.models.Expense;
import com.smartfinance.models.Income;
import com.smartfinance.models.Loan;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.Resource;
import com.smartfinance.viewmodels.LoanViewModel;
import com.smartfinance.viewmodels.ProfileViewModel;
import com.smartfinance.viewmodels.TransactionBudgetViewModel;

import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private String currency = AppConstants.DEFAULT_CURRENCY;
    private long totalPrincipalPaise = 0L;
    private long totalOutstandingPaise = 0L;
    private long totalRepaidPaise = 0L;
    private long monthlyIncomePaise = 0L;
    private long monthlyExpensePaise = 0L;
    private long monthlyDebtPaise = 0L;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ProfileViewModel profileVM = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
        LoanViewModel loanVM = new ViewModelProvider(requireActivity()).get(LoanViewModel.class);
        TransactionBudgetViewModel txnVM = new ViewModelProvider(requireActivity()).get(TransactionBudgetViewModel.class);

        binding.btnDashCalendar.setOnClickListener(v -> startActivity(new Intent(requireContext(), FinancialCalendarActivity.class)));
        binding.btnDashDebtPlanner.setOnClickListener(v -> startActivity(new Intent(requireContext(), DebtPlannerActivity.class)));
        binding.btnDashPrepay.setOnClickListener(v -> startActivity(new Intent(requireContext(), PrepaymentCalculatorActivity.class)));
        binding.btnDashPayments.setOnClickListener(v -> startActivity(new Intent(requireContext(), PaymentHistoryActivity.class)));

        profileVM.observeProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null) {
                String name = profile.getFullName() != null && !profile.getFullName().isEmpty()
                        ? profile.getFullName() : "Welcome";
                binding.tvWelcomeUser.setText("Hello, " + name);
                currency = profile.getCurrency() != null ? profile.getCurrency() : AppConstants.DEFAULT_CURRENCY;
                refreshSummaryViews();
            }
        });

        loanVM.observeTotalOutstandingPaise().observe(getViewLifecycleOwner(), v -> {
            totalOutstandingPaise = v != null ? v : 0L;
            refreshSummaryViews();
        });
        loanVM.observeTotalPrincipalPaise().observe(getViewLifecycleOwner(), v -> {
            totalPrincipalPaise = v != null ? v : 0L;
            refreshSummaryViews();
        });
        loanVM.observeTotalRepaidPaise().observe(getViewLifecycleOwner(), v -> {
            totalRepaidPaise = v != null ? v : 0L;
            refreshSummaryViews();
        });

        loanVM.observeActiveLoans().observe(getViewLifecycleOwner(), loans -> {
            boolean hasLoans = loans != null && !loans.isEmpty();
            binding.cardDashboardEmpty.setVisibility(hasLoans ? View.GONE : View.VISIBLE);
            renderLoanPieChart(loans);
        });

        txnVM.observeAllIncomes().observe(getViewLifecycleOwner(), incomes -> {
            long sum = 0L;
            if (incomes != null) for (Income i : incomes) sum += Math.max(0L, i.getAmountPaise());
            monthlyIncomePaise = sum;
            refreshSummaryViews();
            renderCashflowBarChart();
        });

        txnVM.observeAllExpenses().observe(getViewLifecycleOwner(), expenses -> {
            monthlyExpensePaise = BudgetCalculator.sumConsumptionExpensesPaise(expenses, "TOTAL");
            monthlyDebtPaise = BudgetCalculator.sumDebtRepaymentExpensesPaise(expenses);
            refreshSummaryViews();
            renderCashflowBarChart();
        });

        loanVM.getRefreshState().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.getStatus() != Resource.Status.LOADING) {
                binding.swipeRefreshDashboard.setRefreshing(false);
            }
        });

        profileVM.observePendingSyncCount().observe(getViewLifecycleOwner(), count -> {
            int pending = count != null ? count : 0;
            binding.tvSyncStatus.setText(pending == 0
                    ? "Synced with Cloud Firestore"
                    : pending + " offline change(s) pending sync");
        });

        binding.swipeRefreshDashboard.setOnRefreshListener(loanVM::refreshFromCloud);
        loanVM.refreshFromCloud();
    }

    private void refreshSummaryViews() {
        binding.tvTotalOutstanding.setText(CurrencyUtils.formatPaise(totalOutstandingPaise, currency));
        binding.tvDashboardKpiLine.setText("Total Loan: " + CurrencyUtils.formatPaise(totalPrincipalPaise, currency)
                + "  •  Repaid: " + CurrencyUtils.formatPaise(totalRepaidPaise, currency));
        long net = monthlyIncomePaise - monthlyExpensePaise - monthlyDebtPaise;
        binding.tvMonthlyCashflowSummary.setText(
                "Income: " + CurrencyUtils.formatPaise(monthlyIncomePaise, currency)
                        + "
Consumption Expenses: " + CurrencyUtils.formatPaise(monthlyExpensePaise, currency)
                        + "
Debt / EMI Outflow: " + CurrencyUtils.formatPaise(monthlyDebtPaise, currency)
                        + "
Net Remaining Cashflow: " + CurrencyUtils.formatPaise(net, currency)
        );
    }

    private void renderCashflowBarChart() {
        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0f, CurrencyUtils.paiseToRupees(monthlyIncomePaise).floatValue()));
        entries.add(new BarEntry(1f, CurrencyUtils.paiseToRupees(monthlyExpensePaise).floatValue()));
        entries.add(new BarEntry(2f, CurrencyUtils.paiseToRupees(monthlyDebtPaise).floatValue()));

        BarDataSet dataSet = new BarDataSet(entries, "Income / Expense / Debt (₹)");
        dataSet.setColors(Color.parseColor("#1B873F"), Color.parseColor("#C62828"), Color.parseColor("#E67E22"));
        BarData data = new BarData(dataSet);
        binding.chartIncomeVsExpense.setData(data);
        binding.chartIncomeVsExpense.getDescription().setEnabled(false);
        binding.chartIncomeVsExpense.invalidate();
    }

    private void renderLoanPieChart(List<Loan> loans) {
        List<PieEntry> entries = new ArrayList<>();
        if (loans != null) {
            for (Loan l : loans) {
                if (l.getOutstandingPrincipalPaise() > 0L) {
                    entries.add(new PieEntry(
                            CurrencyUtils.paiseToRupees(l.getOutstandingPrincipalPaise()).floatValue(),
                            l.getLoanName() != null ? l.getLoanName() : "Loan"));
                }
            }
        }
        if (entries.isEmpty()) {
            binding.chartLoanDistribution.clear();
            binding.chartLoanDistribution.setNoDataText("Add active loans to view outstanding distribution.");
            return;
        }
        PieDataSet set = new PieDataSet(entries, "Active Loans");
        set.setColors(ColorTemplate.MATERIAL_COLORS);
        binding.chartLoanDistribution.setData(new PieData(set));
        binding.chartLoanDistribution.getDescription().setEnabled(false);
        binding.chartLoanDistribution.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
