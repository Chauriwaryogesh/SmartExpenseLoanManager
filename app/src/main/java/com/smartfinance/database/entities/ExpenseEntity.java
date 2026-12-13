package com.smartfinance.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.smartfinance.models.Expense;

@Entity(tableName = "expenses", indices = {@Index(value = {"userId", "transactionDate"})})
public class ExpenseEntity {
    @PrimaryKey @NonNull public String expenseId;
    @NonNull public String userId;
    public String title;
    public long amountPaise;
    public String category;
    public String paymentMethod;
    public long transactionDate;
    public String transactionTime;
    public String description;
    public boolean recurring;
    public long createdAt;
    public long updatedAt;

    public ExpenseEntity(@NonNull String expenseId, @NonNull String userId) {
        this.expenseId = expenseId;
        this.userId = userId;
    }

    public static ExpenseEntity fromModel(Expense m) {
        ExpenseEntity e = new ExpenseEntity(m.getExpenseId(), m.getUserId());
        e.title = m.getTitle();
        e.amountPaise = m.getAmountPaise();
        e.category = m.getCategory();
        e.paymentMethod = m.getPaymentMethod();
        e.transactionDate = m.getTransactionDate();
        e.transactionTime = m.getTransactionTime();
        e.description = m.getDescription();
        e.recurring = m.isRecurring();
        e.createdAt = m.getCreatedAt();
        e.updatedAt = m.getUpdatedAt();
        return e;
    }

    public Expense toModel() {
        Expense m = new Expense();
        m.setExpenseId(expenseId);
        m.setUserId(userId);
        m.setTitle(title);
        m.setAmountPaise(amountPaise);
        m.setCategory(category);
        m.setPaymentMethod(paymentMethod);
        m.setTransactionDate(transactionDate);
        m.setTransactionTime(transactionTime);
        m.setDescription(description);
        m.setRecurring(recurring);
        m.setCreatedAt(createdAt);
        m.setUpdatedAt(updatedAt);
        return m;
    }
}
