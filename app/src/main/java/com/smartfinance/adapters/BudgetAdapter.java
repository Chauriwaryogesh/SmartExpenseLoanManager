package com.smartfinance.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.smartfinance.R;
import com.smartfinance.calculators.BudgetCalculator;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ItemBudgetRowBinding;
import com.smartfinance.models.Budget;
import com.smartfinance.models.Expense;
import com.smartfinance.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetVH> {

    private final List<Budget> budgets = new ArrayList<>();
    private List<Expense> expenses = new ArrayList<>();

    public void updateData(List<Budget> newBudgets, List<Expense> newExpenses) {
        budgets.clear();
        if (newBudgets != null) budgets.addAll(newBudgets);
        expenses = newExpenses != null ? newExpenses : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BudgetVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new BudgetVH(ItemBudgetRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetVH holder, int position) {
        holder.bind(budgets.get(position));
    }

    @Override
    public int getItemCount() { return budgets.size(); }

    class BudgetVH extends RecyclerView.ViewHolder {
        private final ItemBudgetRowBinding binding;
        BudgetVH(ItemBudgetRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        void bind(Budget b) {
            Context ctx = binding.getRoot().getContext();
            long spent = BudgetCalculator.sumConsumptionExpensesPaise(expenses, b.getCategory());
            BudgetCalculator.BudgetStatus st = BudgetCalculator.evaluate(b, spent);

            binding.tvBudgetCategory.setText("TOTAL".equalsIgnoreCase(b.getCategory()) ? "Total Monthly Budget" : b.getCategory());
            binding.tvBudgetNumbers.setText("Spent: " + CurrencyUtils.formatPaise(st.spentPaise, AppConstants.DEFAULT_CURRENCY)
                    + " / " + CurrencyUtils.formatPaise(st.limitPaise, AppConstants.DEFAULT_CURRENCY)
                    + " | Remaining: " + CurrencyUtils.formatPaise(st.remainingPaise, AppConstants.DEFAULT_CURRENCY));
            binding.progressBudget.setProgress(Math.min(100, st.utilizationPercent));

            int color = R.color.status_paid;
            String label = st.utilizationPercent + "% used";
            if ("EXCEEDED_100".equals(st.alertLevel)) {
                color = R.color.status_overdue;
                label = "EXCEEDED (" + st.utilizationPercent + "%)";
            } else if ("ALERT_90".equals(st.alertLevel) || "ALERT_75".equals(st.alertLevel)) {
                color = R.color.status_upcoming;
                label = st.utilizationPercent + "% used (Alert)";
            }
            binding.tvBudgetAlert.setText(label);
            binding.tvBudgetAlert.setTextColor(ContextCompat.getColor(ctx, color));
        }
    }
}
