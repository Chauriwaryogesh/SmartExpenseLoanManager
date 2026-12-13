package com.smartfinance.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityReceiptPreviewBinding;
import com.smartfinance.models.Payment;
import com.smartfinance.reports.PdfReceiptGenerator;
import com.smartfinance.viewmodels.EmiPaymentViewModel;
import com.smartfinance.viewmodels.ProfileViewModel;

import java.io.File;

public class ReceiptPreviewActivity extends AppCompatActivity {

    private ActivityReceiptPreviewBinding binding;
    private File currentPdfFile;
    private Payment currentPayment;
    private String userName = "User";
    private String currency = AppConstants.DEFAULT_CURRENCY;
    private String timezone = AppConstants.DEFAULT_TIMEZONE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReceiptPreviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarReceiptPreview.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarReceiptPreview.setNavigationOnClickListener(v -> finish());

        String paymentId = getIntent().getStringExtra(PaymentDetailsActivity.EXTRA_PAYMENT_ID);
        if (paymentId == null || paymentId.isEmpty()) {
            finish();
            return;
        }

        EmiPaymentViewModel paymentViewModel = new ViewModelProvider(this).get(EmiPaymentViewModel.class);
        ProfileViewModel profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        profileViewModel.observeProfile().observe(this, profile -> {
            if (profile != null) {
                if (profile.getFullName() != null && !profile.getFullName().isEmpty()) userName = profile.getFullName();
                if (profile.getCurrency() != null) currency = profile.getCurrency();
                if (profile.getTimezone() != null) timezone = profile.getTimezone();
                if (currentPayment != null) renderReceiptPreview();
            }
        });

        paymentViewModel.observePaymentById(paymentId).observe(this, payment -> {
            if (payment != null) {
                currentPayment = payment;
                renderReceiptPreview();
            }
        });

        binding.btnShareReceipt.setOnClickListener(v -> sharePdf());
        binding.btnDownloadReceipt.setOnClickListener(v -> saveCopy());
    }

    private void renderReceiptPreview() {
        try {
            currentPdfFile = PdfReceiptGenerator.generateReceiptPdf(
                    this, currentPayment, userName, currency, timezone, false);
            try (ParcelFileDescriptor fd = ParcelFileDescriptor.open(currentPdfFile, ParcelFileDescriptor.MODE_READ_ONLY);
                 PdfRenderer renderer = new PdfRenderer(fd);
                 PdfRenderer.Page page = renderer.openPage(0)) {
                Bitmap bitmap = Bitmap.createBitmap(page.getWidth() * 2, page.getHeight() * 2, Bitmap.Config.ARGB_8888);
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                binding.ivReceiptPdfPage.setImageBitmap(bitmap);
            }
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "Failed to generate receipt preview.", Snackbar.LENGTH_LONG).show();
        }
    }

    private void sharePdf() {
        if (currentPdfFile == null || !currentPdfFile.exists()) return;
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", currentPdfFile);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, "Share Payment Receipt PDF"));
    }

    private void saveCopy() {
        if (currentPayment == null) return;
        try {
            File saved = PdfReceiptGenerator.generateReceiptPdf(
                    this, currentPayment, userName, currency, timezone, true);
            Snackbar.make(binding.getRoot(), "Receipt saved: " + saved.getName(), Snackbar.LENGTH_LONG).show();
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "Could not save receipt copy.", Snackbar.LENGTH_LONG).show();
        }
    }
}
