package com.smartfinance.reports;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import androidx.annotation.NonNull;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.models.Payment;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;

/**
 * Generates professional user-recorded payment receipt PDFs using Android PdfDocument API.
 */
public final class PdfReceiptGenerator {

    private static final String DISCLAIMER =
            "This is a user-generated payment record and not a bank-issued payment confirmation.";

    private PdfReceiptGenerator() {}

    public static File generateReceiptPdf(@NonNull Context context,
                                          @NonNull Payment payment,
                                          @NonNull String userName,
                                          @NonNull String currencyCode,
                                          @NonNull String timezone,
                                          boolean saveToExportsDir) throws IOException {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint headerBg = new Paint();
        headerBg.setColor(Color.parseColor("#0F4C81"));
        canvas.drawRect(0, 0, 595, 110, headerBg);

        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setTextSize(20f);
        canvas.drawText("Smart Expense & Loan Manager", 40, 48, titlePaint);

        Paint subTitlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subTitlePaint.setColor(Color.parseColor("#D3E4FF"));
        subTitlePaint.setTextSize(13f);
        canvas.drawText("PAYMENT RECORD RECEIPT (USER-RECORDED)", 40, 76, subTitlePaint);

        String receiptNo = "RCPT-" + (payment.getPaymentId() != null && payment.getPaymentId().length() >= 8
                ? payment.getPaymentId().substring(0, 8).toUpperCase(Locale.ROOT) : "00000000");

        Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(Color.parseColor("#475569"));
        labelPaint.setTextSize(12f);

        Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        valuePaint.setColor(Color.parseColor("#191C20"));
        valuePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        valuePaint.setTextSize(12f);

        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#CBD5E1"));
        linePaint.setStrokeWidth(1f);

        int y = 148;
        y = drawRow(canvas, "Receipt Number", receiptNo, y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Payment ID", safe(payment.getPaymentId()), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "User Name", safe(userName), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Loan Name", safe(payment.getLoanName()), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Lender Name", safe(payment.getLenderName()), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Loan Reference", safe(payment.getLoanReference()), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Payment Date", DateUtils.formatEpochMillis(payment.getPaymentDate(), timezone), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Payment Time", safe(payment.getPaymentTime()), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Amount Paid", CurrencyUtils.formatPaise(payment.getPaymentAmountPaise(), currencyCode), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Principal Component", CurrencyUtils.formatPaise(payment.getPrincipalAmountPaise(), currencyCode), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Interest Component", CurrencyUtils.formatPaise(payment.getInterestAmountPaise(), currencyCode), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Late Fees", CurrencyUtils.formatPaise(payment.getLateFeePaise(), currencyCode), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Payment Method", safe(payment.getPaymentMethod()), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Transaction Reference", safe(payment.getTransactionReference()), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Outstanding Balance After Payment",
                CurrencyUtils.formatPaise(payment.getOutstandingAfterPaymentPaise(), currencyCode), y, labelPaint, valuePaint, linePaint);
        y = drawRow(canvas, "Payment Status", safe(payment.getPaymentStatus()) + " (User-Recorded)", y, labelPaint, valuePaint, linePaint);

        // Mandatory Disclaimer Box
        Paint boxBg = new Paint();
        boxBg.setColor(Color.parseColor("#FEF3E2"));
        canvas.drawRect(40, y + 24, 555, y + 84, boxBg);

        Paint disclaimerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        disclaimerPaint.setColor(Color.parseColor("#9A3412"));
        disclaimerPaint.setTextSize(11f);
        disclaimerPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.ITALIC));
        canvas.drawText("Disclaimer:", 52, y + 46, disclaimerPaint);
        canvas.drawText(DISCLAIMER, 52, y + 66, disclaimerPaint);

        document.finishPage(page);

        File dir = saveToExportsDir
                ? new File(context.getFilesDir(), "exports")
                : new File(context.getCacheDir(), "receipts");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File outFile = new File(dir, receiptNo + ".pdf");
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            document.writeTo(fos);
        } finally {
            document.close();
        }
        return outFile;
    }

    private static int drawRow(Canvas canvas, String label, String value, int y,
                               Paint labelPaint, Paint valuePaint, Paint linePaint) {
        canvas.drawText(label, 40, y, labelPaint);
        canvas.drawText(value, 260, y, valuePaint);
        canvas.drawLine(40, y + 10, 555, y + 10, linePaint);
        return y + 32;
    }

    private static String safe(String s) {
        return (s != null && !s.trim().isEmpty()) ? s.trim() : "-";
    }
}
