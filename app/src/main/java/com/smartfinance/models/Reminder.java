package com.smartfinance.models;

public class Reminder {
    private String reminderId;
    private String userId;
    private String loanId;
    private String emiId;
    private String title;
    private String message;
    private long triggerAtMillis;
    private String reminderType; // BEFORE_7_DAYS, BEFORE_3_DAYS, BEFORE_1_DAY, DUE_TODAY, OVERDUE_1, OVERDUE_3, DAILY_FINANCE
    private String status; // SCHEDULED, SENT, CANCELLED
    private int requestCode;
    private long updatedAt;

    public Reminder() {}

    public String getReminderId() { return reminderId; }
    public void setReminderId(String reminderId) { this.reminderId = reminderId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getLoanId() { return loanId; }
    public void setLoanId(String loanId) { this.loanId = loanId; }

    public String getEmiId() { return emiId; }
    public void setEmiId(String emiId) { this.emiId = emiId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public long getTriggerAtMillis() { return triggerAtMillis; }
    public void setTriggerAtMillis(long triggerAtMillis) { this.triggerAtMillis = triggerAtMillis; }

    public String getReminderType() { return reminderType; }
    public void setReminderType(String reminderType) { this.reminderType = reminderType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getRequestCode() { return requestCode; }
    public void setRequestCode(int requestCode) { this.requestCode = requestCode; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
