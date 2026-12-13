package com.smartfinance.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.database.AppDatabase;
import com.smartfinance.database.entities.UserProfileEntity;
import com.smartfinance.notifications.ReminderScheduler;

public class RescheduleRemindersWorker extends Worker {

    public RescheduleRemindersWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return Result.success();
        }
        UserProfileEntity profile = AppDatabase.getInstance(getApplicationContext())
                .userProfileDao().getByIdSync(user.getUid());
        String currency = profile != null && profile.currency != null ? profile.currency : AppConstants.DEFAULT_CURRENCY;
        String tz = profile != null && profile.timezone != null ? profile.timezone : AppConstants.DEFAULT_TIMEZONE;

        ReminderScheduler.rescheduleAllPendingReminders(getApplicationContext(), user.getUid(), currency, tz);
        return Result.success();
    }
}
