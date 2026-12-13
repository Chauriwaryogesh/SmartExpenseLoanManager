package com.smartfinance.notifications;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.smartfinance.R;
import com.smartfinance.activities.LoanDetailsActivity;
import com.smartfinance.activities.MainActivity;
import com.smartfinance.constants.AppConstants;

public final class NotificationHelper {
    public static final String CHANNEL_DUE_REMINDERS = "emi_due_reminders";
    public static final String CHANNEL_OVERDUE_REMINDERS = "emi_overdue_reminders";
    public static final String CHANNEL_DAILY_FINANCE = "daily_finance_reminders";

    private NotificationHelper() {}

    public static void createChannels(@NonNull Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) return;

        NotificationChannel due = new NotificationChannel(
                CHANNEL_DUE_REMINDERS, "EMI & Payment Due Reminders", NotificationManager.IMPORTANCE_HIGH);
        due.setDescription("Upcoming loan EMI and credit card payment reminders.");

        NotificationChannel overdue = new NotificationChannel(
                CHANNEL_OVERDUE_REMINDERS, "Overdue Payment Alerts", NotificationManager.IMPORTANCE_HIGH);
        overdue.setDescription("Alerts when an EMI or payment becomes overdue.");

        NotificationChannel daily = new NotificationChannel(
                CHANNEL_DAILY_FINANCE, "Daily Income & Expense Reminders", NotificationManager.IMPORTANCE_DEFAULT);
        daily.setDescription("Optional daily reminder to log expenses and income.");

        manager.createNotificationChannel(due);
        manager.createNotificationChannel(overdue);
        manager.createNotificationChannel(daily);
    }

    public static boolean hasNotificationPermission(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    public static void showNotification(@NonNull Context context,
                                        int notificationId,
                                        @NonNull String channelId,
                                        @NonNull String title,
                                        @NonNull String message,
                                        @Nullable String loanId) {
        if (!hasNotificationPermission(context)) {
            return;
        }
        Intent openIntent;
        if (loanId != null && !loanId.isEmpty()) {
            openIntent = new Intent(context, LoanDetailsActivity.class);
            openIntent.putExtra(AppConstants.EXTRA_LOAN_ID, loanId);
        } else {
            openIntent = new Intent(context, MainActivity.class);
        }
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_app_logo)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManagerCompat.from(context).notify(notificationId, builder.build());
    }
}
