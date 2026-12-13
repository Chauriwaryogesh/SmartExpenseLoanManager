package com.smartfinance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.smartfinance.R;
import com.smartfinance.adapters.PaymentAdapter;
import com.smartfinance.databinding.ActivityPaymentHistoryBinding;
import com.smartfinance.viewmodels.EmiPaymentViewModel;

public class PaymentHistoryActivity extends AppCompatActivity {

    private ActivityPaymentHistoryBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarPaymentHistory.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarPaymentHistory.setNavigationOnClickListener(v -> finish());

        EmiPaymentViewModel viewModel = new ViewModelProvider(this).get(EmiPaymentViewModel.class);
        PaymentAdapter adapter = new PaymentAdapter(payment -> {
            Intent intent = new Intent(this, PaymentDetailsActivity.class);
            intent.putExtra(PaymentDetailsActivity.EXTRA_PAYMENT_ID, payment.getPaymentId());
            startActivity(intent);
        });

        binding.rvPayments.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPayments.setAdapter(adapter);

        viewModel.getFilteredPayments().observe(this, list -> {
            adapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            binding.tvPaymentsEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvPayments.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        binding.etSearchPayments.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s != null ? s.toString() : "");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.chipGroupPayMethod.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipMethodUpi) viewModel.setMethodFilter("UPI");
            else if (id == R.id.chipMethodNeft) viewModel.setMethodFilter("NEFT");
            else if (id == R.id.chipMethodImps) viewModel.setMethodFilter("IMPS");
            else if (id == R.id.chipMethodCash) viewModel.setMethodFilter("Cash");
            else viewModel.setMethodFilter("ALL");
        });
    }
}
