package com.smartfinance.reports;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import androidx.annotation.NonNull;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.models.Expense;
import com.smartfinance.models.Income;
import com.smartfinance.models.Loan;
import com.smartfinance.models.Payment;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Generates real financial CSV and PDF reports from Room/Firestore data.
 */
public final class ReportGenerator {

    private ReportGenerator() {}

    public static File exportFinancialCsv(@NonNull Context context,
                                          @NonNull String reportTitle,
                                          @NonNull List<Loan> loans,
                                          @NonNull List<Income> incomes,
                                          @NonNull List<Expense> expenses,
                                          @NonNull List<Payment> payments) throws IOException {
        File dir = new File(context.getFilesDir(), "exports");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, "SmartFinance_Report_" + System.currentTimeMillis() + ".csv");

        try (FileWriter fw = new FileWriter(file)) {
            fw.append("Report,").append(escapeCsv(reportTitle)).append("

");

            fw.append("LOANS
");
            fw.append("Loan Name,Type,Lender,Principal (INR),Outstanding (INR),Total Paid (INR),Interest Rate %,Status
");
            for (Loan l : loans) {
                fw.append(escapeCsv(l.getLoanName())).append(",")
                        .append(escapeCsv(l.getLoanType())).append(",")
                        .append(escapeCsv(l.getLenderName())).append(",")
                        .append(CurrencyUtils.paiseToRupees(l.getPrincipalAmountPaise()).toPlainString()).append(",")
                        .append(CurrencyUtils.paiseToRupees(l.getOutstandingPrincipalPaise()).toPlainString()).append(",")
                        .append(CurrencyUtils.paiseToRupees(l.getTotalPaidPaise()).toPlainString()).append(",")
                        .append(escapeCsv(l.getInterestRate())).append(",")
                        .append(escapeCsv(l.getLoanStatus())).append("
");
            }

            fw.append("
PAYMENTS
");
            fw.append("Date,Loan Name,Amount (INR),Principal (INR),Interest (INR),Method,Status,Reference
");
            for (Payment p : payments) {
                fw.append(DateUtils.formatEpochMillis(p.getPaymentDate(), AppConstants.DEFAULT_TIMEZONE)).append(",")
                        .append(escapeCsv(p.getLoanName())).append(",")
                        .append(CurrencyUtils.paiseToRupees(p.getPaymentAmountPaise()).toPlainString()).append(",")
                        .append(CurrencyUtils.paiseToRupees(p.getPrincipalAmountPaise()).toPlainString()).append(",")
                        .append(CurrencyUtils.paiseToRupees(p.getInterestAmountPaise()).toPlainString()).append(",")
                        .append(escapeCsv(p.getPaymentMethod())).append(",")
                        .append(escapeCsv(p.getPaymentStatus())).append(",")
                        .append(escapeCsv(p.getTransactionReference())).append("
");
            }

            fw.append("
INCOMES
");
            fw.append("Date,Title,Category,Amount (INR),Method
");
            for (Income i : incomes) {
                fw.append(DateUtils.formatEpochMillis(i.getTransactionDate(), AppConstants.DEFAULT_TIMEZONE)).append(",")
                        .append(escapeCsv(i.getTitle())).append(",")
                        .append(escapeCsv(i.getCategory())).append(",")
                        .append(CurrencyUtils.paiseToRupees(i.getAmountPaise()).toPlainString()).append(",")
                        .append(escapeCsv(i.getPaymentMethod())).append("
");
            }

            fw.append("
EXPENSES
");
            fw.append("Date,Title,Category,Amount (INR),Method
");
            for (Expense e : expenses) {
                fw.append(DateUtils.formatEpochMillis(e.getTransactionDate(), AppConstants.DEFAULT_TIMEZONE)).append(",")
                        .append(escapeCsv(e.getTitle())).append(",")
                        .append(escapeCsv(e.getCategory())).append(",")
                        .append(CurrencyUtils.paiseToRupees(e.getAmountPaise()).toPlainString()).append(",")
                        .append(escapeCsv(e.getPaymentMethod())).append("
");
            }
        }
        return file;
    }

    public static File exportSummaryPdf(@NonNull Context context,
                                        @NonNull String reportTitle,
                                        @NonNull String dateRangeLabel,
                                        @NonNull List<String> summaryLines) throws IOException {
        PdfDocument doc = new PdfDocument();
        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = doc.startPage(info);
        Canvas canvas = page.getCanvas();

        Paint headerBg = new Paint();
        headerBg.setColor(Color.parseColor("#0F4C81"));
        canvas.drawRect(0, 0, 595, 96, headerBg);

        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        titlePaint.setTextSize(18f);
        canvas.drawText(reportTitle, 36, 44, titlePaint);

        Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subPaint.setColor(Color.parseColor("#D3E4FF"));
        subPaint.setTextSize(12f);
        canvas.drawText("Smart Expense & Loan Manager • Period: " + dateRangeLabel, 36, 72, subPaint);

        Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bodyPaint.setColor(Color.parseColor("#191C20"));
        bodyPaint.setTextSize(12f);

        int y = 132;
        for (String line : summaryLines) {
            if (y > 800) break;
            canvas.drawText(line, 36, y, bodyPaint);
            y += 24;
        }

        doc.finishPage(page);
        File dir = new File(context.getFilesDir(), "exports");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, "SmartFinance_Summary_" + System.currentTimeMillis() + ".pdf");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            doc.writeTo(fos);
        } finally {
            doc.close();
        }
        return file;
    }

    private static String escapeCsv(String val) {
        if (val == null) return "";
        String escaped = val.replace(""", """");
        return """ + escaped + """;
    }
}
