package com.smartfinance.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.smartfinance.models.Budget;

@Entity(tableName = "budgets", indices = {@Index(value = {"userId", "yearMonth"})})
public class BudgetEntity {
    @PrimaryKey @NonNull public String budgetId;
    @NonNull public String userId;
    public String yearMonth;
    public String category;
    public long limitAmountPaise;
    public int alert50;
    public int alert75;
    public int alert90;
    public int alert100;
    public long updatedAt;

    public BudgetEntity(@NonNull String budgetId, @NonNull String userId) {
        this.budgetId = budgetId;
        this.userId = userId;
    }

    public static BudgetEntity fromModel(Budget m) {
        BudgetEntity e = new BudgetEntity(m.getBudgetId(), m.getUserId());
        e.yearMonth = m.getYearMonth();
        e.category = m.getCategory();
        e.limitAmountPaise = m.getLimitAmountPaise();
        e.alert50 = m.getAlert50();
        e.alert75 = m.getAlert75();
        e.alert90 = m.getAlert90();
        e.alert100 = m.getAlert100();
        e.updatedAt = m.getUpdatedAt();
        return e;
    }

    public Budget toModel() {
        Budget m = new Budget();
        m.setBudgetId(budgetId);
        m.setUserId(userId);
        m.setYearMonth(yearMonth);
        m.setCategory(category);
        m.setLimitAmountPaise(limitAmountPaise);
        m.setAlert50(alert50);
        m.setAlert75(alert75);
        m.setAlert90(alert90);
        m.setAlert100(alert100);
        m.setUpdatedAt(updatedAt);
        return m;
    }
}
