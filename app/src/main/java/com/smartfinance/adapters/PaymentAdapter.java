package com.smartfinance.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ItemPaymentRowBinding;
import com.smartfinance.models.Payment;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;

public class PaymentAdapter extends ListAdapter<Payment, PaymentAdapter.PayVH> {

    public interface OnPaymentClickListener {
        void onPaymentClick(@NonNull Payment payment);
    }

    private final OnPaymentClickListener listener;

    public PaymentAdapter(@NonNull OnPaymentClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public PayVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new PayVH(ItemPaymentRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull PayVH holder, int position) {
        holder.bind(getItem(position));
    }

    class PayVH extends RecyclerView.ViewHolder {
        private final ItemPaymentRowBinding binding;
        PayVH(ItemPaymentRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        void bind(Payment p) {
            String cur = AppConstants.DEFAULT_CURRENCY;
            binding.tvPayRowLoanName.setText(p.getLoanName() != null ? p.getLoanName() : "Loan Payment");
            binding.tvPayRowAmount.setText(CurrencyUtils.formatPaise(p.getPaymentAmountPaise(), cur));
            binding.tvPayRowMeta.setText(
                    DateUtils.formatEpochMillis(p.getPaymentDate(), AppConstants.DEFAULT_TIMEZONE)
                            + " " + (p.getPaymentTime() != null ? p.getPaymentTime() : "")
                            + " • " + p.getPaymentMethod() + " • " + p.getPaymentStatus());
            binding.tvPayRowSplit.setText(
                    "Principal: " + CurrencyUtils.formatPaise(p.getPrincipalAmountPaise(), cur)
                            + " | Interest: " + CurrencyUtils.formatPaise(p.getInterestAmountPaise(), cur)
                            + (p.getTransactionReference() != null && !p.getTransactionReference().isEmpty()
                            ? " | Ref: " + p.getTransactionReference() : ""));
            binding.getRoot().setOnClickListener(v -> listener.onPaymentClick(p));
        }
    }

    private static final DiffUtil.ItemCallback<Payment> DIFF = new DiffUtil.ItemCallback<Payment>() {
        @Override
        public boolean areItemsTheSame(@NonNull Payment o, @NonNull Payment n) {
            return o.getPaymentId().equals(n.getPaymentId());
        }
        @Override
        public boolean areContentsTheSame(@NonNull Payment o, @NonNull Payment n) {
            return String.valueOf(o.getPaymentStatus()).equals(String.valueOf(n.getPaymentStatus()))
                    && o.getPaymentAmountPaise() == n.getPaymentAmountPaise();
        }
    };
}
