package com.smartfinance.notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.smartfinance.constants.AppConstants;
import com.smartfinance.database.AppDatabase;
import com.smartfinance.database.dao.EmiScheduleDao;
import com.smartfinance.database.dao.LoanDao;
import com.smartfinance.database.dao.ReminderDao;
import com.smartfinance.database.entities.EmiScheduleEntity;
import com.smartfinance.database.entities.LoanEntity;
import com.smartfinance.database.entities.ReminderEntity;
import com.smartfinance.models.EmiSchedule;
import com.smartfinance.models.Loan;
import com.smartfinance.models.Reminder;
import com.smartfinance.models.ReminderSettings;
import com.smartfinance.utils.CurrencyUtils;
import com.smartfinance.utils.DateUtils;
import com.smartfinance.workers.ReminderFallbackWorker;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Offline-capable local reminder scheduler using AlarmManager with automatic
 * WorkManager fallback when Android 12+ exact-alarm permission is unavailable.
 */
public final class ReminderScheduler {

    public static final String EXTRA_REMINDER_ID = "extra_reminder_id";
    public static final String EXTRA_EMI_ID = "extra_emi_id";
    public static final String EXTRA_LOAN_ID = "extra_loan_id";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_MESSAGE = "extra_message";
    public static final String EXTRA_CHANNEL_ID = "extra_channel_id";
    public static final String EXTRA_REQUEST_CODE = "extra_request_code";

    private ReminderScheduler() {}

    public static boolean canScheduleExactAlarms(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            return am != null && am.canScheduleExactAlarms();
        }
        return true;
    }

    /**
     * Pure calculation helper for unit testing trigger timestamps (dayOffset: -7, -3, -1, 0, +1, +3).
     */
    public static long computeTriggerMillis(long dueDateMillis, int dayOffset,
                                            int preferredHour, int preferredMinute, String timezone) {
        ZoneId zone = DateUtils.resolveZoneId(timezone);
        LocalDate dueDate = Instant.ofEpochMilli(dueDateMillis).atZone(zone).toLocalDate();
        LocalDate triggerDate = dueDate.plusDays(dayOffset);
        return triggerDate.atTime(LocalTime.of(preferredHour, preferredMinute))
                .atZone(zone)
                .toInstant()
                .toEpochMilli();
    }

    public static int deterministicRequestCode(@NonNull String reminderId) {
        return Math.abs(reminderId.hashCode());
    }

    public static void scheduleRemindersForEmi(@NonNull Context context,
                                               @NonNull Loan loan,
                                               @NonNull EmiSchedule emi,
                                               @NonNull String currencyCode,
                                               @NonNull String timezone) {
        ReminderSettings settings = ReminderSettings.load(context);
        if (!settings.remindersEnabled) return;
        if (AppConstants.EMI_STATUS_PAID.equals(emi.getStatus())
                || AppConstants.EMI_STATUS_CANCELLED.equals(emi.getStatus())) {
            cancelRemindersForEmi(context, emi.getEmiId());
            return;
        }

        List<int[]> offsets = new ArrayList<>();
        if (settings.remind7DaysBefore) offsets.add(new int[]{-7, 0});
        if (settings.remind3DaysBefore) offsets.add(new int[]{-3, 0});
        if (settings.remind1DayBefore) offsets.add(new int[]{-1, 0});
        if (settings.remindDueToday) offsets.add(new int[]{0, 0});
        if (settings.overdueRemindersEnabled) {
            offsets.add(new int[]{1, 1});
            offsets.add(new int[]{3, 1});
        }

        long now = System.currentTimeMillis();
        String amountStr = CurrencyUtils.formatPaise(emi.getRemainingAmountPaise(), currencyCode);
        ReminderDao reminderDao = AppDatabase.getInstance(context).reminderDao();

        for (int[] spec : offsets) {
            int dayOffset = spec[0];
            boolean isOverdue = spec[1] == 1;
            long triggerAt = computeTriggerMillis(
                    emi.getDueDate(), dayOffset, settings.preferredHour, settings.preferredMinute, timezone);
            if (triggerAt <= now) continue;

            String type = typeForOffset(dayOffset);
            String reminderId = emi.getEmiId() + "_" + type;
            int requestCode = deterministicRequestCode(reminderId);
            String title = isOverdue ? "Overdue Payment Reminder" : "Upcoming Payment Reminder";
            String message = buildMessage(loan.getLoanName(), amountStr, dayOffset);
            String channel = isOverdue
                    ? NotificationHelper.CHANNEL_OVERDUE_REMINDERS
                    : NotificationHelper.CHANNEL_DUE_REMINDERS;

            Reminder reminder = new Reminder();
            reminder.setReminderId(reminderId);
            reminder.setUserId(loan.getUserId());
            reminder.setLoanId(loan.getLoanId());
            reminder.setEmiId(emi.getEmiId());
            reminder.setTitle(title);
            reminder.setMessage(message);
            reminder.setTriggerAtMillis(triggerAt);
            reminder.setReminderType(type);
            reminder.setStatus("SCHEDULED");
            reminder.setRequestCode(requestCode);
            reminder.setUpdatedAt(now);

            reminderDao.upsert(ReminderEntity.fromModel(reminder));
            scheduleSingleTrigger(context, reminder, channel);
        }
    }

    public static void cancelRemindersForEmi(@NonNull Context context, @NonNull String emiId) {
        ReminderDao dao = AppDatabase.getInstance(context).reminderDao();
        List<ReminderEntity> scheduled = dao.getScheduledForEmiSync(emiId);
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        WorkManager wm = WorkManager.getInstance(context);

        for (ReminderEntity r : scheduled) {
            Intent intent = new Intent(context, ReminderReceiver.class);
            PendingIntent pi = PendingIntent.getBroadcast(
                    context, r.requestCode, intent,
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
            if (pi != null && am != null) {
                am.cancel(pi);
                pi.cancel();
            }
            wm.cancelUniqueWork("rem_" + r.reminderId);
        }
        dao.cancelForEmi(emiId, System.currentTimeMillis());
    }

    public static void rescheduleAllPendingReminders(@NonNull Context context,
                                                     @NonNull String userId,
                                                     @NonNull String currencyCode,
                                                     @NonNull String timezone) {
        AppDatabase db = AppDatabase.getInstance(context);
        EmiScheduleDao emiDao = db.emiScheduleDao();
        LoanDao loanDao = db.loanDao();

        List<EmiScheduleEntity> pendingEmis = emiDao.getAllPendingSync(userId);
        for (EmiScheduleEntity emiEntity : pendingEmis) {
            LoanEntity loanEntity = loanDao.getLoanByIdSync(emiEntity.loanId);
            if (loanEntity != null && !AppConstants.LOAN_STATUS_CLOSED.equals(loanEntity.loanStatus)) {
                scheduleRemindersForEmi(context, loanEntity.toModel(), emiEntity.toModel(), currencyCode, timezone);
            }
        }
    }

    private static void scheduleSingleTrigger(@NonNull Context context,
                                              @NonNull Reminder reminder,
                                              @NonNull String channelId) {
        long delayMs = Math.max(0L, reminder.getTriggerAtMillis() - System.currentTimeMillis());
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (am != null && canScheduleExactAlarms(context)) {
            Intent intent = new Intent(context, ReminderReceiver.class);
            intent.putExtra(EXTRA_REMINDER_ID, reminder.getReminderId());
            intent.putExtra(EXTRA_EMI_ID, reminder.getEmiId());
            intent.putExtra(EXTRA_LOAN_ID, reminder.getLoanId());
            intent.putExtra(EXTRA_TITLE, reminder.getTitle());
            intent.putExtra(EXTRA_MESSAGE, reminder.getMessage());
            intent.putExtra(EXTRA_CHANNEL_ID, channelId);
            intent.putExtra(EXTRA_REQUEST_CODE, reminder.getRequestCode());

            PendingIntent pi = PendingIntent.getBroadcast(
                    context,
                    reminder.getRequestCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.getTriggerAtMillis(), pi);
        } else {
            // WorkManager fallback when exact alarm permission is unavailable
            Data input = new Data.Builder()
                    .putString(EXTRA_REMINDER_ID, reminder.getReminderId())
                    .putString(EXTRA_EMI_ID, reminder.getEmiId())
                    .putString(EXTRA_LOAN_ID, reminder.getLoanId())
                    .putString(EXTRA_TITLE, reminder.getTitle())
                    .putString(EXTRA_MESSAGE, reminder.getMessage())
                    .putString(EXTRA_CHANNEL_ID, channelId)
                    .putInt(EXTRA_REQUEST_CODE, reminder.getRequestCode())
                    .build();

            OneTimeWorkRequest work = new OneTimeWorkRequest.Builder(ReminderFallbackWorker.class)
                    .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                    .setInputData(input)
                    .build();
            WorkManager.getInstance(context)
                    .enqueueUniqueWork("rem_" + reminder.getReminderId(), ExistingWorkPolicy.REPLACE, work);
        }
    }

    private static String typeForOffset(int dayOffset) {
        if (dayOffset == -7) return "BEFORE_7_DAYS";
        if (dayOffset == -3) return "BEFORE_3_DAYS";
        if (dayOffset == -1) return "BEFORE_1_DAY";
        if (dayOffset == 0) return "DUE_TODAY";
        if (dayOffset == 1) return "OVERDUE_1";
        return "OVERDUE_3";
    }

    private static String buildMessage(String loanName, String amountStr, int dayOffset) {
        if (dayOffset == -7) return "Your " + loanName + " payment of " + amountStr + " is due in 7 days.";
        if (dayOffset == -3) return "Your " + loanName + " payment of " + amountStr + " is due in 3 days.";
        if (dayOffset == -1) return "Your " + loanName + " payment of " + amountStr + " is due tomorrow.";
        if (dayOffset == 0) return "Your " + loanName + " payment of " + amountStr + " is due today.";
        return "Your " + loanName + " payment of " + amountStr + " is overdue. Please update your payment record.";
    }
}
