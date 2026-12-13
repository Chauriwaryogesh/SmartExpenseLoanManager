package com.smartfinance.activities;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.smartfinance.constants.AppConstants;
import com.smartfinance.databinding.ActivityReminderSettingsBinding;
import com.smartfinance.models.ReminderSettings;
import com.smartfinance.notifications.NotificationHelper;
import com.smartfinance.notifications.ReminderScheduler;
import com.smartfinance.utils.AppExecutors;

import java.util.Locale;

public class ReminderSettingsActivity extends AppCompatActivity {

    private ActivityReminderSettingsBinding binding;
    private ReminderSettings settings;

    private final ActivityResultLauncher<String> notifPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> updatePermissionStatus());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReminderSettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarReminderSettings.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        binding.toolbarReminderSettings.setNavigationOnClickListener(v -> finish());

        settings = ReminderSettings.load(this);
        bindSettings();
        updatePermissionStatus();

        binding.btnPreferredTime.setOnClickListener(v ->
                new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                    settings.preferredHour = hourOfDay;
                    settings.preferredMinute = minute;
                    updateTimeButton();
                }, settings.preferredHour, settings.preferredMinute, true).show());

        binding.btnGrantNotifPerm.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        });

        binding.btnGrantExactAlarm.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
            }
        });

        binding.btnSaveReminderSettings.setOnClickListener(v -> saveAndReschedule());
        binding.btnTestNotification.setOnClickListener(v -> {
            NotificationHelper.showNotification(
                    this, 9999, NotificationHelper.CHANNEL_DUE_REMINDERS,
                    "Smart Expense & Loan Manager",
                    "Local payment reminders are active and work offline.",
                    null);
            Snackbar.make(binding.getRoot(), "Test notification sent.", Snackbar.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePermissionStatus();
    }

    private void bindSettings() {
        binding.switchRemindersMaster.setChecked(settings.remindersEnabled);
        binding.cbRemind7Days.setChecked(settings.remind7DaysBefore);
        binding.cbRemind3Days.setChecked(settings.remind3DaysBefore);
        binding.cbRemind1Day.setChecked(settings.remind1DayBefore);
        binding.cbRemindDueToday.setChecked(settings.remindDueToday);
        binding.switchOverdueReminders.setChecked(settings.overdueRemindersEnabled);
        binding.switchDailyFinanceReminder.setChecked(settings.incomeExpenseReminderEnabled);
        updateTimeButton();
    }

    private void updateTimeButton() {
        binding.btnPreferredTime.setText(String.format(
                Locale.ROOT, "Preferred Notification Time: %02d:%02d",
                settings.preferredHour, settings.preferredMinute));
    }

    private void updatePermissionStatus() {
        boolean hasNotif = NotificationHelper.hasNotificationPermission(this);
        boolean hasExact = ReminderScheduler.canScheduleExactAlarms(this);
        binding.tvPermissionStatus.setText(
                "Notifications: " + (hasNotif ? "Granted" : "Not Granted")
                        + " | Exact Alarms: " + (hasExact ? "Granted" : "Using WorkManager Fallback"));
        binding.btnGrantNotifPerm.setEnabled(!hasNotif);
        binding.btnGrantExactAlarm.setEnabled(!hasExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
    }

    private void saveAndReschedule() {
        settings.remindersEnabled = binding.switchRemindersMaster.isChecked();
        settings.remind7DaysBefore = binding.cbRemind7Days.isChecked();
        settings.remind3DaysBefore = binding.cbRemind3Days.isChecked();
        settings.remind1DayBefore = binding.cbRemind1Day.isChecked();
        settings.remindDueToday = binding.cbRemindDueToday.isChecked();
        settings.overdueRemindersEnabled = binding.switchOverdueReminders.isChecked();
        settings.incomeExpenseReminderEnabled = binding.switchDailyFinanceReminder.isChecked();
        settings.save(this);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            AppExecutors.getInstance().diskIO().execute(() ->
                    ReminderScheduler.rescheduleAllPendingReminders(
                            this, user.getUid(), AppConstants.DEFAULT_CURRENCY, AppConstants.DEFAULT_TIMEZONE));
        }
        Snackbar.make(binding.getRoot(), "Reminder settings saved and rescheduled.", Snackbar.LENGTH_SHORT).show();
    }
}
