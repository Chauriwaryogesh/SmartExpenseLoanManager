package com.smartfinance.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartfinance.database.entities.ExpenseEntity;

import java.util.List;

@Dao
public interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(ExpenseEntity entity);

    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY transactionDate DESC, createdAt DESC")
    LiveData<List<ExpenseEntity>> observeAll(String userId);

    @Query("SELECT * FROM expenses WHERE userId = :userId AND transactionDate BETWEEN :startMs AND :endMs ORDER BY transactionDate DESC")
    LiveData<List<ExpenseEntity>> observeByDateRange(String userId, long startMs, long endMs);

    @Query("DELETE FROM expenses WHERE expenseId = :expenseId")
    void deleteById(String expenseId);
}
