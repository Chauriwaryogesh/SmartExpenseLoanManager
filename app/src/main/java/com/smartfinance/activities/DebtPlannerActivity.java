package com.smartfinance.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.smartfinance.calculators.DebtPlanner;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityDebtPlannerBinding;
import com.smartfinance.models.Loan;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;
import com.smartfinance.viewmodels.LoanViewModel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DebtPlannerActivity extends AppCompatActivity {

    private ActivityDebtPlannerBinding binding;
    private List<Loan> activeLoans = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDebtPlannerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarDebtPlanner.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarDebtPlanner.setNavigationOnClickListener(v -> finish());

        LoanViewModel loanViewModel = new ViewModelProvider(this).get(LoanViewModel.class);
        loanViewModel.observeActiveLoans().observe(this, loans -> {
            activeLoans = loans != null ? loans : new ArrayList<>();
            if (!activeLoans.isEmpty()) runSimulation();
        });

        binding.btnRunDebtPlan.setOnClickListener(v -> runSimulation());
    }

    private void runSimulation() {
        if (activeLoans.isEmpty()) {
            binding.tvDebtPlanOutput.setText("No active loans found. Add loans first to simulate repayment strategies.");
            return;
        }
        long extraPaise = 0L;
        try {
            String raw = binding.etExtraMonthly.getText() != null ? binding.etExtraMonthly.getText().toString().trim() : "";
            if (!raw.isEmpty()) extraPaise = CurrencyUtils.rupeesToPaise(new BigDecimal(raw));
        } catch (Exception ignored) {}

        LocalDate today = DateUtils.today(AppConstants.DEFAULT_TIMEZONE);
        DebtPlanner.PlanResult normal = DebtPlanner.simulate(activeLoans, 0L, DebtPlanner.Strategy.NORMAL, today, 0L);
        DebtPlanner.PlanResult avalanche = DebtPlanner.simulate(activeLoans, extraPaise, DebtPlanner.Strategy.AVALANCHE, today, normal.totalInterestPaise);
        DebtPlanner.PlanResult snowball = DebtPlanner.simulate(activeLoans, extraPaise, DebtPlanner.Strategy.SNOWBALL, today, normal.totalInterestPaise);

        String cur = AppConstants.DEFAULT_CURRENCY;
        StringBuilder sb = new StringBuilder();
        sb.append("1. NORMAL EMI STRATEGY
")
                .append("Debt-Free Date: ").append(normal.debtFreeDate).append(" (").append(normal.totalMonthsToDebtFree).append(" mo)
")
                .append("Estimated Interest: ").append(CurrencyUtils.formatPaise(normal.totalInterestPaise, cur)).append("

");

        sb.append("2. DEBT AVALANCHE (Highest Rate First)
")
                .append("Debt-Free Date: ").append(avalanche.debtFreeDate).append(" (").append(avalanche.totalMonthsToDebtFree).append(" mo)
")
                .append("Estimated Interest: ").append(CurrencyUtils.formatPaise(avalanche.totalInterestPaise, cur)).append("
")
                .append("Estimated Interest Saved: ").append(CurrencyUtils.formatPaise(avalanche.interestSavedVsNormalPaise, cur)).append("
")
                .append("Payoff Order: ").append(formatOrder(avalanche.payoffOrder)).append("

");

        sb.append("3. DEBT SNOWBALL (Smallest Balance First)
")
                .append("Debt-Free Date: ").append(snowball.debtFreeDate).append(" (").append(snowball.totalMonthsToDebtFree).append(" mo)
")
                .append("Estimated Interest: ").append(CurrencyUtils.formatPaise(snowball.totalInterestPaise, cur)).append("
")
                .append("Estimated Interest Saved: ").append(CurrencyUtils.formatPaise(snowball.interestSavedVsNormalPaise, cur)).append("
")
                .append("Payoff Order: ").append(formatOrder(snowball.payoffOrder));

        binding.tvDebtPlanOutput.setText(sb.toString());
    }

    private String formatOrder(List<DebtPlanner.LoanPayoffSummary> order) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < order.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(order.get(i).loanName).append(" (").append(order.get(i).estimatedClosureDate).append(")");
        }
        return sb.toString();
    }
}
