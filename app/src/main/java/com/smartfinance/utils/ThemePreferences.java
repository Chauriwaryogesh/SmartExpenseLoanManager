package com.smartfinance.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.smartfinance.constants.AppConstants;

public final class ThemePreferences {
    private ThemePreferences() {}

    public static boolean isDarkModeEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(AppConstants.PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(AppConstants.KEY_DARK_MODE, false);
    }

    public static void setDarkModeEnabled(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(AppConstants.PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(AppConstants.KEY_DARK_MODE, enabled).apply();
        applyTheme(enabled);
    }

    public static void applySavedTheme(Context context) {
        applyTheme(isDarkModeEnabled(context));
    }

    private static void applyTheme(boolean darkEnabled) {
        AppCompatDelegate.setDefaultNightMode(
                darkEnabled ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
