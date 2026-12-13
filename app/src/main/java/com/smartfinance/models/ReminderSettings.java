package com.smartfinance.models;

import android.content.Context;
import android.content.SharedPreferences;

import com.smartfinance.constants.AppConstants;

public class ReminderSettings {
    public boolean remindersEnabled = true;
    public boolean remind7DaysBefore = true;
    public boolean remind3DaysBefore = true;
    public boolean remind1DayBefore = true;
    public boolean remindDueToday = true;
    public boolean overdueRemindersEnabled = true;
    public boolean incomeExpenseReminderEnabled = false;
    public int preferredHour = 9;
    public int preferredMinute = 0;

    public static ReminderSettings load(Context context) {
        SharedPreferences p = context.getSharedPreferences(AppConstants.PREFS_NAME, Context.MODE_PRIVATE);
        ReminderSettings s = new ReminderSettings();
        s.remindersEnabled = p.getBoolean("rem_enabled", true);
        s.remind7DaysBefore = p.getBoolean("rem_7d", true);
        s.remind3DaysBefore = p.getBoolean("rem_3d", true);
        s.remind1DayBefore = p.getBoolean("rem_1d", true);
        s.remindDueToday = p.getBoolean("rem_0d", true);
        s.overdueRemindersEnabled = p.getBoolean("rem_overdue", true);
        s.incomeExpenseReminderEnabled = p.getBoolean("rem_daily_finance", false);
        s.preferredHour = p.getInt("rem_hour", 9);
        s.preferredMinute = p.getInt("rem_minute", 0);
        return s;
    }

    public void save(Context context) {
        SharedPreferences p = context.getSharedPreferences(AppConstants.PREFS_NAME, Context.MODE_PRIVATE);
        p.edit()
                .putBoolean("rem_enabled", remindersEnabled)
                .putBoolean("rem_7d", remind7DaysBefore)
                .putBoolean("rem_3d", remind3DaysBefore)
                .putBoolean("rem_1d", remind1DayBefore)
                .putBoolean("rem_0d", remindDueToday)
                .putBoolean("rem_overdue", overdueRemindersEnabled)
                .putBoolean("rem_daily_finance", incomeExpenseReminderEnabled)
                .putInt("rem_hour", preferredHour)
                .putInt("rem_minute", preferredMinute)
                .apply();
    }
}
