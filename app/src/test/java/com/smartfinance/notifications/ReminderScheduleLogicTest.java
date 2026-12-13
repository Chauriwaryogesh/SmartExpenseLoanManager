package com.smartfinance.notifications;

import com.smartfinance.constants.AppConstants;

import org.junit.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public class ReminderScheduleLogicTest {

    @Test
    public void computeTriggerMillis_matchesExactSpecExample_Jan20_2027() {
        ZoneId ist = ZoneId.of(AppConstants.DEFAULT_TIMEZONE);
        long dueMillis = LocalDate.of(2027, 1, 20).atStartOfDay(ist).toInstant().toEpochMilli();

        long rem7 = ReminderScheduler.computeTriggerMillis(dueMillis, -7, 9, 0, AppConstants.DEFAULT_TIMEZONE);
        long rem3 = ReminderScheduler.computeTriggerMillis(dueMillis, -3, 9, 0, AppConstants.DEFAULT_TIMEZONE);
        long rem1 = ReminderScheduler.computeTriggerMillis(dueMillis, -1, 9, 0, AppConstants.DEFAULT_TIMEZONE);
        long rem0 = ReminderScheduler.computeTriggerMillis(dueMillis, 0, 9, 0, AppConstants.DEFAULT_TIMEZONE);
        long ov1 = ReminderScheduler.computeTriggerMillis(dueMillis, 1, 9, 0, AppConstants.DEFAULT_TIMEZONE);
        long ov3 = ReminderScheduler.computeTriggerMillis(dueMillis, 3, 9, 0, AppConstants.DEFAULT_TIMEZONE);

        assertEquals(LocalDate.of(2027, 1, 13), Instant.ofEpochMilli(rem7).atZone(ist).toLocalDate());
        assertEquals(LocalDate.of(2027, 1, 17), Instant.ofEpochMilli(rem3).atZone(ist).toLocalDate());
        assertEquals(LocalDate.of(2027, 1, 19), Instant.ofEpochMilli(rem1).atZone(ist).toLocalDate());
        assertEquals(LocalDate.of(2027, 1, 20), Instant.ofEpochMilli(rem0).atZone(ist).toLocalDate());
        assertEquals(LocalDate.of(2027, 1, 21), Instant.ofEpochMilli(ov1).atZone(ist).toLocalDate());
        assertEquals(LocalDate.of(2027, 1, 23), Instant.ofEpochMilli(ov3).atZone(ist).toLocalDate());

        ZonedDateTime zdt = Instant.ofEpochMilli(rem3).atZone(ist);
        assertEquals(9, zdt.getHour());
        assertEquals(0, zdt.getMinute());
    }
}
