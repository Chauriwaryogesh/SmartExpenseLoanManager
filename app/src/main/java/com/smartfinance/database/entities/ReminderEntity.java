package com.smartfinance.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.smartfinance.models.Reminder;

@Entity(
        tableName = "reminders",
        indices = {@Index(value = {"emiId"}), @Index(value = {"userId", "status"})}
)
public class ReminderEntity {
    @PrimaryKey
    @NonNull
    public String reminderId;
    @NonNull
    public String userId;
    public String loanId;
    public String emiId;
    public String title;
    public String message;
    public long triggerAtMillis;
    public String reminderType;
    public String status;
    public int requestCode;
    public long updatedAt;

    public ReminderEntity(@NonNull String reminderId, @NonNull String userId) {
        this.reminderId = reminderId;
        this.userId = userId;
    }

    public static ReminderEntity fromModel(Reminder m) {
        ReminderEntity e = new ReminderEntity(m.getReminderId(), m.getUserId());
        e.loanId = m.getLoanId();
        e.emiId = m.getEmiId();
        e.title = m.getTitle();
        e.message = m.getMessage();
        e.triggerAtMillis = m.getTriggerAtMillis();
        e.reminderType = m.getReminderType();
        e.status = m.getStatus();
        e.requestCode = m.getRequestCode();
        e.updatedAt = m.getUpdatedAt();
        return e;
    }

    public Reminder toModel() {
        Reminder m = new Reminder();
        m.setReminderId(reminderId);
        m.setUserId(userId);
        m.setLoanId(loanId);
        m.setEmiId(emiId);
        m.setTitle(title);
        m.setMessage(message);
        m.setTriggerAtMillis(triggerAtMillis);
        m.setReminderType(reminderType);
        m.setStatus(status);
        m.setRequestCode(requestCode);
        m.setUpdatedAt(updatedAt);
        return m;
    }
}
