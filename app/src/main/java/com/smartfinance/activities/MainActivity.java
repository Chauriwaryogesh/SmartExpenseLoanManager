package com.smartfinance.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.Snackbar;
import com.smartfinance.R;
import com.smartfinance.databinding.ActivityMainBinding;
import com.smartfinance.databinding.BottomSheetQuickActionsBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupNavigation();
        binding.fabQuickActions.setOnClickListener(v -> showQuickActionsSheet());
    }

    private void setupNavigation() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment == null) return;
        navController = navHostFragment.getNavController();
        NavigationUI.setupWithNavController(binding.bottomNavigationView, navController);
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            if (destination.getLabel() != null) {
                binding.topAppBar.setTitle(destination.getLabel());
            }
        });
    }

    private void showQuickActionsSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        BottomSheetQuickActionsBinding sheetBinding = BottomSheetQuickActionsBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheetBinding.getRoot());

        sheetBinding.btnQuickAddLoan.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, AddEditLoanActivity.class));
        });
        sheetBinding.btnQuickRecordPayment.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, RecordPaymentActivity.class));
        });
        sheetBinding.btnQuickAddIncome.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, AddEditIncomeActivity.class));
        });
        sheetBinding.btnQuickAddExpense.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, AddEditExpenseActivity.class));
        });
        sheetBinding.btnQuickAddBudget.setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(this, MonthlyBudgetActivity.class));
        });

        dialog.show();
    }
}
