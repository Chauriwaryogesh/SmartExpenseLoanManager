package com.smartfinance.utils;

import com.smartfinance.constants.AppConstants;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class DateUtils {
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private DateUtils() {}

    public static ZoneId resolveZoneId(String timezone) {
        try {
            return ZoneId.of(timezone != null && !timezone.isEmpty() ? timezone : AppConstants.DEFAULT_TIMEZONE);
        } catch (Exception e) {
            return ZoneId.of(AppConstants.DEFAULT_TIMEZONE);
        }
    }

    public static LocalDate today(String timezone) {
        return LocalDate.now(resolveZoneId(timezone));
    }

    public static String formatEpochMillis(long epochMillis, String timezone) {
        if (epochMillis <= 0L) {
            return "";
        }
        return Instant.ofEpochMilli(epochMillis)
                .atZone(resolveZoneId(timezone))
                .toLocalDate()
                .format(DISPLAY_DATE);
    }
}
