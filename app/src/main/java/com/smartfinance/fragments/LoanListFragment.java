package com.smartfinance.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.smartfinance.R;
import com.smartfinance.activities.AddEditLoanActivity;
import com.smartfinance.activities.LoanDetailsActivity;
import com.smartfinance.adapters.LoanAdapter;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.FragmentLoanListBinding;
import com.smartfinance.utils.Resource;
import com.smartfinance.viewmodels.LoanViewModel;
import com.smartfinance.viewmodels.ProfileViewModel;

public class LoanListFragment extends Fragment {
    private FragmentLoanListBinding binding;
    private LoanViewModel loanViewModel;
    private LoanAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLoanListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loanViewModel = new ViewModelProvider(requireActivity()).get(LoanViewModel.class);
        ProfileViewModel profileViewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);

        adapter = new LoanAdapter(loan -> {
            Intent intent = new Intent(requireContext(), LoanDetailsActivity.class);
            intent.putExtra(AppConstants.EXTRA_LOAN_ID, loan.getLoanId());
            startActivity(intent);
        });

        binding.rvLoans.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvLoans.setAdapter(adapter);

        profileViewModel.observeProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null) {
                adapter.setFormattingPreferences(profile.getCurrency(), profile.getTimezone());
            }
        });

        loanViewModel.getFilteredLoans().observe(getViewLifecycleOwner(), loans -> {
            adapter.submitList(loans);
            boolean empty = loans == null || loans.isEmpty();
            binding.layoutLoansEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvLoans.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        loanViewModel.getRefreshState().observe(getViewLifecycleOwner(), res -> {
            if (res != null && res.getStatus() != Resource.Status.LOADING) {
                binding.swipeRefreshLoans.setRefreshing(false);
            }
        });

        setupSearchAndFilters();
        binding.swipeRefreshLoans.setOnRefreshListener(() -> loanViewModel.refreshFromCloud());
        binding.btnEmptyAddLoan.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditLoanActivity.class)));

        loanViewModel.refreshFromCloud();
    }

    private void setupSearchAndFilters() {
        binding.etSearchLoans.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                loanViewModel.setSearchQuery(s != null ? s.toString() : "");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipStatusActive) loanViewModel.setStatusFilter(AppConstants.LOAN_STATUS_ACTIVE);
            else if (id == R.id.chipStatusOverdue) loanViewModel.setStatusFilter(AppConstants.LOAN_STATUS_OVERDUE);
            else if (id == R.id.chipStatusPaid) loanViewModel.setStatusFilter(AppConstants.LOAN_STATUS_PAID);
            else if (id == R.id.chipStatusClosed) loanViewModel.setStatusFilter(AppConstants.LOAN_STATUS_CLOSED);
            else loanViewModel.setStatusFilter("ALL");
        });

        binding.chipGroupType.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipTypeCreditCard) loanViewModel.setTypeFilter(AppConstants.LOAN_TYPE_CREDIT_CARD);
            else if (id == R.id.chipTypeJumbo) loanViewModel.setTypeFilter(AppConstants.LOAN_TYPE_CREDIT_CARD_JUMBO);
            else if (id == R.id.chipTypePolicy) loanViewModel.setTypeFilter(AppConstants.LOAN_TYPE_INSURANCE_POLICY);
            else if (id == R.id.chipTypePersonal) loanViewModel.setTypeFilter(AppConstants.LOAN_TYPE_PERSONAL);
            else if (id == R.id.chipTypeHome) loanViewModel.setTypeFilter(AppConstants.LOAN_TYPE_HOME);
            else if (id == R.id.chipTypeVehicle) loanViewModel.setTypeFilter(AppConstants.LOAN_TYPE_VEHICLE);
            else if (id == R.id.chipTypeCustom) loanViewModel.setTypeFilter(AppConstants.LOAN_TYPE_CUSTOM);
            else loanViewModel.setTypeFilter("ALL");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
