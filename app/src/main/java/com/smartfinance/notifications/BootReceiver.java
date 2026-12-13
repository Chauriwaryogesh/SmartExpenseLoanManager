package com.smartfinance.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.smartfinance.workers.RescheduleRemindersWorker;

/**
 * Reschedules all local payment reminders after device reboot, app update,
 * timezone change, or date change.
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) return;
        String action = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_DATE_CHANGED.equals(action)) {
            OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(RescheduleRemindersWorker.class).build();
            WorkManager.getInstance(context)
                    .enqueueUniqueWork("reschedule_all_reminders", ExistingWorkPolicy.REPLACE, request);
        }
    }
}
