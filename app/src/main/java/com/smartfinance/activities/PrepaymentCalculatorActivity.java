package com.smartfinance.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.smartfinance.calculators.PrepaymentCalculator;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityPrepaymentCalculatorBinding;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;

import java.math.BigDecimal;

public class PrepaymentCalculatorActivity extends AppCompatActivity {

    private ActivityPrepaymentCalculatorBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPrepaymentCalculatorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarPrepay.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarPrepay.setNavigationOnClickListener(v -> finish());

        binding.btnCalculatePrepay.setOnClickListener(v -> calculate());
    }

    private void calculate() {
        long principal = parsePaise(binding.etPrepPrincipal.getText() != null ? binding.etPrepPrincipal.getText().toString() : "");
        BigDecimal rate = parseDecimal(binding.etPrepRate.getText() != null ? binding.etPrepRate.getText().toString() : "");
        int months = parseInt(binding.etPrepMonths.getText() != null ? binding.etPrepMonths.getText().toString() : "");
        long lumpSum = parsePaise(binding.etPrepLumpSum.getText() != null ? binding.etPrepLumpSum.getText().toString() : "");
        long extraMonthly = parsePaise(binding.etPrepExtraMonthly.getText() != null ? binding.etPrepExtraMonthly.getText().toString() : "");
        boolean reduceTenure = binding.switchReduceTenure.isChecked();

        if (principal <= 0L || months <= 0) {
            binding.tvPrepayResult.setText("Enter valid Outstanding Principal and Remaining Months.");
            return;
        }

        PrepaymentCalculator.PrepaymentResult r = PrepaymentCalculator.simulate(
                principal, rate, months, lumpSum, extraMonthly, reduceTenure,
                DateUtils.today(AppConstants.DEFAULT_TIMEZONE));

        String cur = AppConstants.DEFAULT_CURRENCY;
        String text = "Original Principal: " + CurrencyUtils.formatPaise(r.originalPrincipalPaise, cur)
                + "
New Principal (after lump-sum): " + CurrencyUtils.formatPaise(r.newPrincipalAfterLumpSumPaise, cur)
                + "
Original EMI: " + CurrencyUtils.formatPaise(r.originalEmiPaise, cur)
                + "
Revised EMI: " + CurrencyUtils.formatPaise(r.revisedEmiPaise, cur)
                + "
Original Remaining EMIs: " + r.originalRemainingMonths + " (Maturity: " + r.originalMaturityDate + ")"
                + "
Revised Remaining EMIs: " + r.revisedRemainingMonths + " (Maturity: " + r.revisedMaturityDate + ")"
                + "
Estimated Interest Saved: " + CurrencyUtils.formatPaise(r.estimatedInterestSavedPaise, cur);
        binding.tvPrepayResult.setText(text);
    }

    private long parsePaise(String s) {
        try { return s.trim().isEmpty() ? 0L : CurrencyUtils.rupeesToPaise(new BigDecimal(s.trim())); }
        catch (Exception e) { return 0L; }
    }

    private BigDecimal parseDecimal(String s) {
        try { return s.trim().isEmpty() ? BigDecimal.ZERO : new BigDecimal(s.trim()); }
        catch (Exception e) { return BigDecimal.ZERO; }
    }

    private int parseInt(String s) {
        try { return s.trim().isEmpty() ? 0 : Integer.parseInt(s.trim()); }
        catch (Exception e) { return 0; }
    }
}
