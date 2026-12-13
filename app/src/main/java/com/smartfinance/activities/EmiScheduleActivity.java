package com.smartfinance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.smartfinance.adapters.EmiScheduleAdapter;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityEmiScheduleBinding;
import com.smartfinance.utils.Resource;
import com.smartfinance.viewmodels.EmiPaymentViewModel;

public class EmiScheduleActivity extends AppCompatActivity {

    public static final String EXTRA_EMI_ID = "extra_emi_id";
    public static final String EXTRA_EMI_DUE_PAISE = "extra_emi_due_paise";
    public static final String EXTRA_EMI_PRINCIPAL_PAISE = "extra_emi_principal_paise";
    public static final String EXTRA_EMI_INTEREST_PAISE = "extra_emi_interest_paise";

    private ActivityEmiScheduleBinding binding;
    private EmiPaymentViewModel viewModel;
    private String loanId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEmiScheduleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loanId = getIntent().getStringExtra(AppConstants.EXTRA_LOAN_ID);
        if (loanId == null || loanId.isEmpty()) {
            finish();
            return;
        }

        binding.toolbarEmiSchedule.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarEmiSchedule.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(EmiPaymentViewModel.class);
        EmiScheduleAdapter adapter = new EmiScheduleAdapter(emi -> {
            Intent intent = new Intent(this, RecordPaymentActivity.class);
            intent.putExtra(AppConstants.EXTRA_LOAN_ID, loanId);
            intent.putExtra(EXTRA_EMI_ID, emi.getEmiId());
            intent.putExtra(EXTRA_EMI_DUE_PAISE, emi.getRemainingAmountPaise());
            intent.putExtra(EXTRA_EMI_PRINCIPAL_PAISE, Math.max(0L, emi.getPrincipalDuePaise() - emi.getPrincipalPaidPaise()));
            intent.putExtra(EXTRA_EMI_INTEREST_PAISE, Math.max(0L, emi.getInterestDuePaise() - emi.getInterestPaidPaise()));
            startActivity(intent);
        });

        binding.rvEmiSchedule.setLayoutManager(new LinearLayoutManager(this));
        binding.rvEmiSchedule.setAdapter(adapter);

        viewModel.observeEmiSchedule(loanId).observe(this, list -> {
            adapter.submitList(list);
            boolean empty = list == null || list.isEmpty();
            binding.tvEmiEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvEmiSchedule.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        viewModel.getScheduleGenState().observe(this, res -> {
            if (res != null && res.getStatus() == Resource.Status.SUCCESS) {
                Snackbar.make(binding.getRoot(), "Schedule updated (" + res.getData() + " installments).", Snackbar.LENGTH_SHORT).show();
            }
        });

        binding.btnGenerateSchedule.setOnClickListener(v -> viewModel.generateSchedule(loanId));
    }
}
