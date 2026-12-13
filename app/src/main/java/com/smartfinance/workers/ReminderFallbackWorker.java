package com.smartfinance.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.database.AppDatabase;
import com.smartfinance.database.entities.EmiScheduleEntity;
import com.smartfinance.notifications.NotificationHelper;
import com.smartfinance.notifications.ReminderScheduler;

public class ReminderFallbackWorker extends Worker {

    public ReminderFallbackWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Data data = getInputData();
        String reminderId = data.getString(ReminderScheduler.EXTRA_REMINDER_ID);
        String emiId = data.getString(ReminderScheduler.EXTRA_EMI_ID);
        String loanId = data.getString(ReminderScheduler.EXTRA_LOAN_ID);
        String title = data.getString(ReminderScheduler.EXTRA_TITLE);
        String message = data.getString(ReminderScheduler.EXTRA_MESSAGE);
        String channel = data.getString(ReminderScheduler.EXTRA_CHANNEL_ID);
        int reqCode = data.getInt(ReminderScheduler.EXTRA_REQUEST_CODE, 2001);

        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        if (emiId != null && !emiId.isEmpty()) {
            EmiScheduleEntity emi = db.emiScheduleDao().getByIdSync(emiId);
            if (emi != null && (AppConstants.EMI_STATUS_PAID.equals(emi.status)
                    || AppConstants.EMI_STATUS_CANCELLED.equals(emi.status))) {
                return Result.success();
            }
        }
        NotificationHelper.showNotification(
                getApplicationContext(),
                reqCode,
                channel != null ? channel : NotificationHelper.CHANNEL_DUE_REMINDERS,
                title != null ? title : "Payment Reminder",
                message != null ? message : "You have an upcoming payment.",
                loanId
        );
        if (reminderId != null) {
            db.reminderDao().updateStatus(reminderId, "SENT", System.currentTimeMillis());
        }
        return Result.success();
    }
}
