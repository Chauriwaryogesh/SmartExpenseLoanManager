package com.smartfinance.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.smartfinance.R;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ItemLoanCardBinding;
import com.smartfinance.models.Loan;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;
import com.smartfinance.utils.LoanDisplayUtils;

public class LoanAdapter extends ListAdapter<Loan, LoanAdapter.LoanViewHolder> {

    public interface OnLoanClickListener {
        void onLoanClick(@NonNull Loan loan);
    }

    private final OnLoanClickListener listener;
    private String currencyCode = AppConstants.DEFAULT_CURRENCY;
    private String timezone = AppConstants.DEFAULT_TIMEZONE;

    public LoanAdapter(@NonNull OnLoanClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void setFormattingPreferences(String currencyCode, String timezone) {
        this.currencyCode = currencyCode != null ? currencyCode : AppConstants.DEFAULT_CURRENCY;
        this.timezone = timezone != null ? timezone : AppConstants.DEFAULT_TIMEZONE;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LoanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLoanCardBinding binding = ItemLoanCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LoanViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LoanViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class LoanViewHolder extends RecyclerView.ViewHolder {
        private final ItemLoanCardBinding binding;

        LoanViewHolder(ItemLoanCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Loan loan) {
            Context ctx = binding.getRoot().getContext();
            binding.tvLoanName.setText(loan.getLoanName());
            String typeLabel = LoanDisplayUtils.loanTypeLabel(loan.getLoanType(), loan.getCustomCategoryName());
            String lender = loan.getLenderName() != null ? loan.getLenderName() : "";
            binding.tvLoanSubtitle.setText(typeLabel + (lender.isEmpty() ? "" : " • " + lender));

            binding.tvOutstandingAmount.setText(CurrencyUtils.formatPaise(loan.getOutstandingPrincipalPaise(), currencyCode));
            binding.tvPrincipalAmount.setText(CurrencyUtils.formatPaise(loan.getPrincipalAmountPaise(), currencyCode));
            binding.tvEmiAmount.setText(loan.getEmiAmountPaise() > 0
                    ? CurrencyUtils.formatPaise(loan.getEmiAmountPaise(), currencyCode)
                    : "Flexible");

            int pct = loan.calculateRepaymentProgressPercent();
            binding.progressRepayment.setProgress(pct);
            binding.tvProgressLabel.setText(pct + "% repaid");

            long dueDate = loan.getNextDueDate() > 0 ? loan.getNextDueDate() : loan.getFirstDueDate();
            binding.tvNextDueDate.setText(dueDate > 0
                    ? "Next Due: " + DateUtils.formatEpochMillis(dueDate, timezone)
                    : "No due date");

            String status = loan.getLoanStatus() != null ? loan.getLoanStatus() : AppConstants.LOAN_STATUS_ACTIVE;
            binding.tvLoanStatusBadge.setText(status);
            applyStatusColor(ctx, status);

            binding.getRoot().setOnClickListener(v -> listener.onLoanClick(loan));
        }

        private void applyStatusColor(Context ctx, String status) {
            int textColor;
            int bgColor;
            switch (status) {
                case AppConstants.LOAN_STATUS_PAID:
                    textColor = R.color.status_paid;
                    bgColor = R.color.status_paid_bg;
                    break;
                case AppConstants.LOAN_STATUS_OVERDUE:
                    textColor = R.color.status_overdue;
                    bgColor = R.color.status_overdue_bg;
                    break;
                case AppConstants.LOAN_STATUS_CLOSED:
                case AppConstants.LOAN_STATUS_CANCELLED:
                    textColor = R.color.status_neutral;
                    bgColor = R.color.status_neutral_bg;
                    break;
                default:
                    textColor = R.color.status_upcoming;
                    bgColor = R.color.status_upcoming_bg;
                    break;
            }
            binding.tvLoanStatusBadge.setTextColor(ContextCompat.getColor(ctx, textColor));
            binding.tvLoanStatusBadge.setBackgroundColor(ContextCompat.getColor(ctx, bgColor));
        }
    }

    private static final DiffUtil.ItemCallback<Loan> DIFF_CALLBACK = new DiffUtil.ItemCallback<Loan>() {
        @Override
        public boolean areItemsTheSame(@NonNull Loan oldItem, @NonNull Loan newItem) {
            return oldItem.getLoanId() != null && oldItem.getLoanId().equals(newItem.getLoanId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Loan oldItem, @NonNull Loan newItem) {
            return oldItem.getUpdatedAt() == newItem.getUpdatedAt()
                    && oldItem.getOutstandingPrincipalPaise() == newItem.getOutstandingPrincipalPaise()
                    && String.valueOf(oldItem.getLoanStatus()).equals(String.valueOf(newItem.getLoanStatus()));
        }
    };
}
