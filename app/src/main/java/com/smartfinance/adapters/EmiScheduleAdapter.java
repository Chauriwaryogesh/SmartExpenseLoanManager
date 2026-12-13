package com.smartfinance.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.smartfinance.R;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ItemEmiRowBinding;
import com.smartfinance.models.EmiSchedule;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;

public class EmiScheduleAdapter extends ListAdapter<EmiSchedule, EmiScheduleAdapter.EmiVH> {

    public interface OnPayEmiClickListener {
        void onPayClick(@NonNull EmiSchedule emi);
    }

    private final OnPayEmiClickListener listener;

    public EmiScheduleAdapter(@NonNull OnPayEmiClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public EmiVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new EmiVH(ItemEmiRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull EmiVH holder, int position) {
        holder.bind(getItem(position));
    }

    class EmiVH extends RecyclerView.ViewHolder {
        private final ItemEmiRowBinding binding;

        EmiVH(ItemEmiRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(EmiSchedule emi) {
            Context ctx = binding.getRoot().getContext();
            String cur = AppConstants.DEFAULT_CURRENCY;
            binding.tvEmiNumberDate.setText("#" + emi.getInstallmentNumber() + " • "
                    + DateUtils.formatEpochMillis(emi.getDueDate(), AppConstants.DEFAULT_TIMEZONE));
            binding.tvEmiStatus.setText(emi.getStatus());

            String breakdown = "Principal: " + CurrencyUtils.formatPaise(emi.getPrincipalDuePaise(), cur)
                    + " | Interest: " + CurrencyUtils.formatPaise(emi.getInterestDuePaise(), cur)
                    + " | Total: " + CurrencyUtils.formatPaise(emi.getTotalDuePaise(), cur)
                    + "
Closing Balance: " + CurrencyUtils.formatPaise(emi.getClosingPrincipalPaise(), cur);
            binding.tvEmiBreakdown.setText(breakdown);

            boolean isPaid = AppConstants.EMI_STATUS_PAID.equals(emi.getStatus());
            binding.tvEmiRemaining.setText(isPaid
                    ? "Paid: " + CurrencyUtils.formatPaise(emi.getAmountPaidPaise(), cur)
                    : "Remaining: " + CurrencyUtils.formatPaise(emi.getRemainingAmountPaise(), cur));

            binding.btnPayEmi.setVisibility(isPaid ? View.GONE : View.VISIBLE);
            binding.btnPayEmi.setOnClickListener(v -> listener.onPayClick(emi));

            int tc, bg;
            if (isPaid) {
                tc = R.color.status_paid; bg = R.color.status_paid_bg;
            } else if (AppConstants.EMI_STATUS_OVERDUE.equals(emi.getStatus())) {
                tc = R.color.status_overdue; bg = R.color.status_overdue_bg;
            } else {
                tc = R.color.status_upcoming; bg = R.color.status_upcoming_bg;
            }
            binding.tvEmiStatus.setTextColor(ContextCompat.getColor(ctx, tc));
            binding.tvEmiStatus.setBackgroundColor(ContextCompat.getColor(ctx, bg));
        }
    }

    private static final DiffUtil.ItemCallback<EmiSchedule> DIFF = new DiffUtil.ItemCallback<EmiSchedule>() {
        @Override
        public boolean areItemsTheSame(@NonNull EmiSchedule o, @NonNull EmiSchedule n) {
            return o.getEmiId().equals(n.getEmiId());
        }
        @Override
        public boolean areContentsTheSame(@NonNull EmiSchedule o, @NonNull EmiSchedule n) {
            return o.getAmountPaidPaise() == n.getAmountPaidPaise()
                    && String.valueOf(o.getStatus()).equals(String.valueOf(n.getStatus()));
        }
    };
}
