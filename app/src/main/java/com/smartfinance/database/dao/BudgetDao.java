package com.smartfinance.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartfinance.database.entities.BudgetEntity;

import java.util.List;

@Dao
public interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(BudgetEntity entity);

    @Query("SELECT * FROM budgets WHERE userId = :userId AND yearMonth = :yearMonth ORDER BY CASE WHEN category = 'TOTAL' THEN 0 ELSE 1 END, category ASC")
    LiveData<List<BudgetEntity>> observeForMonth(String userId, String yearMonth);

    @Query("DELETE FROM budgets WHERE budgetId = :budgetId")
    void deleteById(String budgetId);
}
