package com.smartfinance.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.smartfinance.R;
import com.smartfinance.activities.MonthlyBudgetActivity;
import com.smartfinance.calculators.BudgetCalculator;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.FragmentTransactionsBinding;
import com.smartfinance.databinding.ItemTransactionRowBinding;
import com.smartfinance.models.Expense;
import com.smartfinance.models.Income;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;
import com.smartfinance.viewmodels.TransactionBudgetViewModel;

import java.util.ArrayList;
import java.util.List;

public class TransactionsFragment extends Fragment {
    private FragmentTransactionsBinding binding;
    private TransactionBudgetViewModel viewModel;
    private boolean showingExpenses = true;
    private List<Expense> latestExpenses = new ArrayList<>();
    private List<Income> latestIncomes = new ArrayList<>();
    private SimpleTxnAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTransactionsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(TransactionBudgetViewModel.class);

        adapter = new SimpleTxnAdapter();
        binding.rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTransactions.setAdapter(adapter);

        viewModel.observeAllExpenses().observe(getViewLifecycleOwner(), list -> {
            latestExpenses = list != null ? list : new ArrayList<>();
            long consumption = BudgetCalculator.sumConsumptionExpensesPaise(latestExpenses, "TOTAL");
            long debt = BudgetCalculator.sumDebtRepaymentExpensesPaise(latestExpenses);
            binding.tvMonthExpenseTotal.setText(CurrencyUtils.formatPaise(consumption, AppConstants.DEFAULT_CURRENCY));
            binding.tvMonthDebtTotal.setText(CurrencyUtils.formatPaise(debt, AppConstants.DEFAULT_CURRENCY));
            refreshList();
        });

        viewModel.observeAllIncomes().observe(getViewLifecycleOwner(), list -> {
            latestIncomes = list != null ? list : new ArrayList<>();
            long total = 0L;
            for (Income i : latestIncomes) total += Math.max(0L, i.getAmountPaise());
            binding.tvMonthIncomeTotal.setText(CurrencyUtils.formatPaise(total, AppConstants.DEFAULT_CURRENCY));
            refreshList();
        });

        binding.btnTabExpenses.setOnClickListener(v -> { showingExpenses = true; refreshList(); });
        binding.btnTabIncomes.setOnClickListener(v -> { showingExpenses = false; refreshList(); });
        binding.btnOpenBudgets.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), MonthlyBudgetActivity.class)));
    }

    private void refreshList() {
        adapter.notifyDataSetChanged();
        int count = adapter.getItemCount();
        binding.tvTransactionsEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
        binding.rvTransactions.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private class SimpleTxnAdapter extends RecyclerView.Adapter<SimpleTxnAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(ItemTransactionRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            if (showingExpenses) {
                Expense e = latestExpenses.get(position);
                holder.binding.tvTxnTitle.setText(e.getTitle());
                holder.binding.tvTxnMeta.setText(e.getCategory() + " • " + e.getPaymentMethod()
                        + " • " + DateUtils.formatEpochMillis(e.getTransactionDate(), AppConstants.DEFAULT_TIMEZONE)
                        + (e.isRecurring() ? " • Recurring" : ""));
                holder.binding.tvTxnAmount.setText("-" + CurrencyUtils.formatPaise(e.getAmountPaise(), AppConstants.DEFAULT_CURRENCY));
                holder.binding.tvTxnAmount.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_overdue));
                holder.binding.getRoot().setOnLongClickListener(v -> {
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Delete Expense?")
                            .setMessage("Delete '" + e.getTitle() + "'?")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Delete", (d, w) -> viewModel.deleteExpense(e.getExpenseId()))
                            .show();
                    return true;
                });
            } else {
                Income i = latestIncomes.get(position);
                holder.binding.tvTxnTitle.setText(i.getTitle());
                holder.binding.tvTxnMeta.setText(i.getCategory() + " • " + i.getPaymentMethod()
                        + " • " + DateUtils.formatEpochMillis(i.getTransactionDate(), AppConstants.DEFAULT_TIMEZONE)
                        + (i.isRecurring() ? " • Recurring" : ""));
                holder.binding.tvTxnAmount.setText("+" + CurrencyUtils.formatPaise(i.getAmountPaise(), AppConstants.DEFAULT_CURRENCY));
                holder.binding.tvTxnAmount.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_paid));
                holder.binding.getRoot().setOnLongClickListener(v -> {
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Delete Income?")
                            .setMessage("Delete '" + i.getTitle() + "'?")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Delete", (d, w) -> viewModel.deleteIncome(i.getIncomeId()))
                            .show();
                    return true;
                });
            }
        }

        @Override
        public int getItemCount() {
            return showingExpenses ? latestExpenses.size() : latestIncomes.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final ItemTransactionRowBinding binding;
            VH(ItemTransactionRowBinding b) { super(b.getRoot()); this.binding = b; }
        }
    }
}
