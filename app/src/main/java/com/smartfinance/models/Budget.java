package com.smartfinance.models;

public class Budget {
    private String budgetId;
    private String userId;
    private String yearMonth; // Format: YYYY-MM
    private String category;  // TOTAL or Food, Travel, Shopping, etc.
    private long limitAmountPaise;
    private int alert50 = 50;
    private int alert75 = 75;
    private int alert90 = 90;
    private int alert100 = 100;
    private long updatedAt;

    public Budget() {}

    public String getBudgetId() { return budgetId; }
    public void setBudgetId(String budgetId) { this.budgetId = budgetId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getYearMonth() { return yearMonth; }
    public void setYearMonth(String yearMonth) { this.yearMonth = yearMonth; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getLimitAmountPaise() { return limitAmountPaise; }
    public void setLimitAmountPaise(long limitAmountPaise) { this.limitAmountPaise = limitAmountPaise; }

    public int getAlert50() { return alert50; }
    public void setAlert50(int alert50) { this.alert50 = alert50; }

    public int getAlert75() { return alert75; }
    public void setAlert75(int alert75) { this.alert75 = alert75; }

    public int getAlert90() { return alert90; }
    public void setAlert90(int alert90) { this.alert90 = alert90; }

    public int getAlert100() { return alert100; }
    public void setAlert100(int alert100) { this.alert100 = alert100; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
