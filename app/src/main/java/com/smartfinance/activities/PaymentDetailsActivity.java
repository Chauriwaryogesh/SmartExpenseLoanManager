package com.smartfinance.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityPaymentDetailsBinding;
import com.smartfinance.models.Payment;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;
import com.smartfinance.utils.Resource;
import com.smartfinance.viewmodels.EmiPaymentViewModel;

public class PaymentDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_PAYMENT_ID = "extra_payment_id";

    private ActivityPaymentDetailsBinding binding;
    private EmiPaymentViewModel viewModel;
    private String paymentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        paymentId = getIntent().getStringExtra(EXTRA_PAYMENT_ID);
        if (paymentId == null || paymentId.isEmpty()) {
            finish();
            return;
        }

        binding.toolbarPaymentDetails.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarPaymentDetails.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(EmiPaymentViewModel.class);
        viewModel.observePaymentById(paymentId).observe(this, this::renderPayment);

        viewModel.getReversePaymentState().observe(this, res -> {
            if (res == null) return;
            if (res.getStatus() == Resource.Status.SUCCESS && Boolean.TRUE.equals(res.getData())) {
                Snackbar.make(binding.getRoot(), "Payment reversed safely with audit record.", Snackbar.LENGTH_LONG).show();
            } else if (res.getStatus() == Resource.Status.ERROR) {
                Snackbar.make(binding.getRoot(),
                        res.getMessage() != null ? res.getMessage() : "Unable to reverse payment.",
                        Snackbar.LENGTH_LONG).show();
            }
        });

        binding.btnGenerateReceipt.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReceiptPreviewActivity.class);
            intent.putExtra(EXTRA_PAYMENT_ID, paymentId);
            startActivity(intent);
        });

        binding.btnReversePayment.setOnClickListener(v -> confirmReverse());
    }

    private void renderPayment(Payment p) {
        if (p == null) return;
        String cur = AppConstants.DEFAULT_CURRENCY;
        binding.tvPayDetailAmount.setText(CurrencyUtils.formatPaise(p.getPaymentAmountPaise(), cur));

        StringBuilder sb = new StringBuilder();
        sb.append("Loan: ").append(safe(p.getLoanName())).append("
");
        sb.append("Lender: ").append(safe(p.getLenderName())).append("
");
        sb.append("Date & Time: ").append(DateUtils.formatEpochMillis(p.getPaymentDate(), AppConstants.DEFAULT_TIMEZONE))
                .append(" ").append(safe(p.getPaymentTime())).append("
");
        sb.append("Type: ").append(safe(p.getPaymentType())).append("
");
        sb.append("Method: ").append(safe(p.getPaymentMethod())).append("
");
        sb.append("Principal Paid: ").append(CurrencyUtils.formatPaise(p.getPrincipalAmountPaise(), cur)).append("
");
        sb.append("Interest Paid: ").append(CurrencyUtils.formatPaise(p.getInterestAmountPaise(), cur)).append("
");
        sb.append("Late Fee: ").append(CurrencyUtils.formatPaise(p.getLateFeePaise(), cur)).append("
");
        sb.append("Outstanding After Payment: ").append(CurrencyUtils.formatPaise(p.getOutstandingAfterPaymentPaise(), cur)).append("
");
        sb.append("Transaction Ref: ").append(safe(p.getTransactionReference())).append("
");
        sb.append("Bank Ref: ").append(safe(p.getBankReference())).append("
");
        sb.append("Status: ").append(safe(p.getPaymentStatus())).append(" (User-Recorded)
");
        sb.append("Notes: ").append(safe(p.getNotes()));
        binding.tvPayDetailBody.setText(sb.toString());

        boolean isReversed = AppConstants.PAYMENT_STATUS_REVERSED.equals(p.getPaymentStatus());
        binding.btnReversePayment.setEnabled(!isReversed);
        binding.btnReversePayment.setText(isReversed ? "Already Reversed" : "Reverse Payment (Audited)");
    }

    private void confirmReverse() {
        EditText reasonInput = new EditText(this);
        reasonInput.setHint("Reason for reversal (required for audit trail)");
        new MaterialAlertDialogBuilder(this)
                .setTitle("Reverse Payment?")
                .setMessage("This will mark the payment REVERSED, create an immutable audit event, and restore the affected EMI and loan balance.")
                .setView(reasonInput)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reverse", (d, w) -> {
                    String reason = reasonInput.getText().toString().trim();
                    viewModel.reversePayment(paymentId, reason.isEmpty() ? "Reversed by user" : reason);
                })
                .show();
    }

    private String safe(String s) {
        return (s != null && !s.isEmpty()) ? s : "-";
    }
}
