package com.smartfinance.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.database.AppDatabase;
import com.smartfinance.database.entities.EmiScheduleEntity;
import com.smartfinance.utils.AppExecutors;

public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;
        String reminderId = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_ID);
        String emiId = intent.getStringExtra(ReminderScheduler.EXTRA_EMI_ID);
        String loanId = intent.getStringExtra(ReminderScheduler.EXTRA_LOAN_ID);
        String title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE);
        String message = intent.getStringExtra(ReminderScheduler.EXTRA_MESSAGE);
        String channelId = intent.getStringExtra(ReminderScheduler.EXTRA_CHANNEL_ID);
        int requestCode = intent.getIntExtra(ReminderScheduler.EXTRA_REQUEST_CODE, 1001);

        PendingResult pendingResult = goAsync();
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(context);
                if (emiId != null && !emiId.isEmpty()) {
                    EmiScheduleEntity emi = db.emiScheduleDao().getByIdSync(emiId);
                    if (emi != null && (AppConstants.EMI_STATUS_PAID.equals(emi.status)
                            || AppConstants.EMI_STATUS_CANCELLED.equals(emi.status))) {
                        if (reminderId != null) {
                            db.reminderDao().updateStatus(reminderId, "CANCELLED", System.currentTimeMillis());
                        }
                        return;
                    }
                }
                NotificationHelper.showNotification(
                        context,
                        requestCode,
                        channelId != null ? channelId : NotificationHelper.CHANNEL_DUE_REMINDERS,
                        title != null ? title : "Payment Reminder",
                        message != null ? message : "You have an upcoming loan payment.",
                        loanId
                );
                if (reminderId != null) {
                    db.reminderDao().updateStatus(reminderId, "SENT", System.currentTimeMillis());
                }
            } finally {
                pendingResult.finish();
            }
        });
    }
}
