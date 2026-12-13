package com.smartfinance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityLoanDetailsBinding;
import com.smartfinance.models.Loan;
import com.smartfinance.models.LoanDetails;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;
import com.smartfinance.utils.LoanDisplayUtils;
import com.smartfinance.utils.Resource;
import com.smartfinance.viewmodels.LoanViewModel;

public class LoanDetailsActivity extends AppCompatActivity {

    private ActivityLoanDetailsBinding binding;
    private LoanViewModel loanViewModel;
    private String loanId;
    private Loan currentLoan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoanDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loanId = getIntent().getStringExtra(AppConstants.EXTRA_LOAN_ID);
        if (loanId == null || loanId.isEmpty()) {
            finish();
            return;
        }

        binding.toolbarLoanDetails.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarLoanDetails.setNavigationOnClickListener(v -> finish());

        loanViewModel = new ViewModelProvider(this).get(LoanViewModel.class);
        loanViewModel.refreshDetailsFromCloud(loanId);

        loanViewModel.observeLoanById(loanId).observe(this, this::renderLoan);
        loanViewModel.observeLoanDetails(loanId).observe(this, this::renderSpecializedDetails);

        loanViewModel.getCloseLoanState().observe(this, res -> {
            if (res == null) return;
            if (res.getStatus() == Resource.Status.SUCCESS && Boolean.TRUE.equals(res.getData())) {
                Snackbar.make(binding.getRoot(), "Loan closed safely. Financial history preserved.", Snackbar.LENGTH_LONG).show();
            } else if (res.getStatus() == Resource.Status.ERROR) {
                Snackbar.make(binding.getRoot(),
                        res.getMessage() != null ? res.getMessage() : "Unable to close loan.",
                        Snackbar.LENGTH_LONG).show();
            }
        });

        binding.btnEditLoan.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditLoanActivity.class);
            intent.putExtra(AppConstants.EXTRA_LOAN_ID, loanId);
            startActivity(intent);
        });

        binding.btnCloseLoan.setOnClickListener(v -> confirmCloseLoan());
        binding.btnViewEmiSchedule.setOnClickListener(v ->
                {
            Intent intent = new Intent(this, EmiScheduleActivity.class);
            intent.putExtra(AppConstants.EXTRA_LOAN_ID, loanId);
            startActivity(intent);
        });
        binding.btnRecordPayment.setOnClickListener(v ->
                {
            Intent intent = new Intent(this, RecordPaymentActivity.class);
            intent.putExtra(AppConstants.EXTRA_LOAN_ID, loanId);
            startActivity(intent);
        });
    }

    private void renderLoan(Loan loan) {
        if (loan == null) return;
        currentLoan = loan;
        String cur = AppConstants.DEFAULT_CURRENCY;
        String tz = AppConstants.DEFAULT_TIMEZONE;

        binding.tvDetailLoanName.setText(loan.getLoanName());
        String typeLabel = LoanDisplayUtils.loanTypeLabel(loan.getLoanType(), loan.getCustomCategoryName());
        binding.tvDetailMeta.setText(typeLabel + " • " + loan.getLenderName() + " • " + loan.getLoanStatus());
        binding.tvDetailOutstanding.setText(CurrencyUtils.formatPaise(loan.getOutstandingPrincipalPaise(), cur));
        binding.progressDetailRepayment.setProgress(loan.calculateRepaymentProgressPercent());

        StringBuilder sb = new StringBuilder();
        sb.append("Principal: ").append(CurrencyUtils.formatPaise(loan.getPrincipalAmountPaise(), cur)).append("
");
        sb.append("Disbursed: ").append(CurrencyUtils.formatPaise(loan.getDisbursedAmountPaise(), cur)).append("
");
        sb.append("Total Repaid: ").append(CurrencyUtils.formatPaise(loan.getTotalPaidPaise(), cur)).append("
");
        sb.append("Interest Rate: ").append(loan.getInterestRate()).append("% (").append(loan.getInterestCalculationType()).append(")
");
        sb.append("Frequency: ").append(loan.getRepaymentFrequency()).append(" | Tenure: ").append(loan.getTenure()).append("
");
        sb.append("EMI / Due: ").append(loan.getEmiAmountPaise() > 0 ? CurrencyUtils.formatPaise(loan.getEmiAmountPaise(), cur) : "Flexible").append("
");
        sb.append("Disbursement Date: ").append(DateUtils.formatEpochMillis(loan.getDisbursementDate(), tz)).append("
");
        sb.append("First Due Date: ").append(DateUtils.formatEpochMillis(loan.getFirstDueDate(), tz));
        if (loan.getAccountReference() != null && !loan.getAccountReference().isEmpty()) {
            sb.append("
Reference: ").append(loan.getAccountReference());
        }
        if (loan.getNotes() != null && !loan.getNotes().isEmpty()) {
            sb.append("
Notes: ").append(loan.getNotes());
        }
        binding.tvDetailTermsBody.setText(sb.toString());

        boolean isClosed = AppConstants.LOAN_STATUS_CLOSED.equals(loan.getLoanStatus());
        binding.btnCloseLoan.setEnabled(!isClosed);
        binding.btnCloseLoan.setText(isClosed ? "Closed" : "Close Loan");
    }

    private void renderSpecializedDetails(LoanDetails d) {
        if (d == null || currentLoan == null) {
            binding.cardSpecializedDetails.setVisibility(View.GONE);
            return;
        }
        String cur = AppConstants.DEFAULT_CURRENCY;
        StringBuilder sb = new StringBuilder();

        if (AppConstants.LOAN_TYPE_CREDIT_CARD.equals(currentLoan.getLoanType())) {
            binding.tvSpecializedTitle.setText("Credit Card Statement Info");
            sb.append("Card: ").append(nonEmpty(d.getCardName())).append(" (•••• ").append(nonEmpty(d.getLastFourDigits())).append(")
");
            sb.append("Card Holder: ").append(nonEmpty(d.getCardHolderName())).append("
");
            sb.append("Credit Limit: ").append(CurrencyUtils.formatPaise(d.getCreditLimitPaise(), cur)).append("
");
            sb.append("Total Amount Due: ").append(CurrencyUtils.formatPaise(d.getTotalAmountDuePaise(), cur)).append("
");
            sb.append("Minimum Amount Due: ").append(CurrencyUtils.formatPaise(d.getMinimumAmountDuePaise(), cur)).append("
");
            sb.append("Billing Cycle: ").append(nonEmpty(d.getBillingCycle()))
                    .append(" (Stmt Day: ").append(d.getStatementDateDay())
                    .append(", Due Day: ").append(d.getPaymentDueDateDay()).append(")");
        } else if (AppConstants.LOAN_TYPE_CREDIT_CARD_JUMBO.equals(currentLoan.getLoanType())) {
            binding.tvSpecializedTitle.setText("Credit Card Jumbo Loan (" + nonEmpty(d.getJumboMode()) + ")");
            if (AppConstants.JUMBO_MODE_FIXED_EMI.equals(d.getJumboMode())) {
                sb.append("Fixed EMI: ").append(CurrencyUtils.formatPaise(d.getFixedEmiAmountPaise(), cur)).append("
");
                sb.append("Number of EMIs: ").append(d.getNumberOfEmis()).append("
");
                sb.append("Total Repayment: ").append(CurrencyUtils.formatPaise(d.getTotalRepaymentAmountPaise(), cur));
            } else {
                sb.append("Processing Fees: ").append(CurrencyUtils.formatPaise(d.getProcessingFeesPaise(), cur)).append("
");
                sb.append("Other Charges: ").append(CurrencyUtils.formatPaise(d.getOtherChargesPaise(), cur));
            }
        } else if (AppConstants.LOAN_TYPE_INSURANCE_POLICY.equals(currentLoan.getLoanType())) {
            binding.tvSpecializedTitle.setText("Insurance Policy Loan Info");
            sb.append("Policy Name: ").append(nonEmpty(d.getPolicyName())).append("
");
            sb.append("Policy Number: ").append(nonEmpty(d.getPolicyNumber())).append("
");
            sb.append("Policy Holder: ").append(nonEmpty(d.getPolicyHolder())).append("
");
            sb.append("Repayment Structure: ").append(nonEmpty(d.getPolicyRepaymentStructure())).append("
");
            sb.append("Interest Frequency: ").append(nonEmpty(d.getInterestPaymentFrequency())).append("
");
            sb.append("Principal Frequency: ").append(nonEmpty(d.getPrincipalRepaymentFrequency()));
        } else {
            binding.cardSpecializedDetails.setVisibility(View.GONE);
            return;
        }

        binding.tvSpecializedBody.setText(sb.toString());
        binding.cardSpecializedDetails.setVisibility(View.VISIBLE);
    }

    private void confirmCloseLoan() {
        EditText reasonInput = new EditText(this);
        reasonInput.setHint("Closure reason (e.g., Paid in full / Foreclosed)");
        new MaterialAlertDialogBuilder(this)
                .setTitle("Close Loan?")
                .setMessage("Closing this loan marks it CLOSED and preserves all payment history and audit records.")
                .setView(reasonInput)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Close Loan", (dialog, which) -> {
                    String reason = reasonInput.getText().toString().trim();
                    loanViewModel.closeLoan(loanId, reason.isEmpty() ? "Closed by user" : reason);
                })
                .show();
    }

    private String nonEmpty(String s) {
        return (s != null && !s.isEmpty()) ? s : "-";
    }
}
