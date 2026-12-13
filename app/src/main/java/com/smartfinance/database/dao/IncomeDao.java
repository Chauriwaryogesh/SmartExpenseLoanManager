package com.smartfinance.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartfinance.database.entities.IncomeEntity;

import java.util.List;

@Dao
public interface IncomeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(IncomeEntity entity);

    @Query("SELECT * FROM incomes WHERE userId = :userId ORDER BY transactionDate DESC, createdAt DESC")
    LiveData<List<IncomeEntity>> observeAll(String userId);

    @Query("SELECT * FROM incomes WHERE userId = :userId AND transactionDate BETWEEN :startMs AND :endMs ORDER BY transactionDate DESC")
    LiveData<List<IncomeEntity>> observeByDateRange(String userId, long startMs, long endMs);

    @Query("DELETE FROM incomes WHERE incomeId = :incomeId")
    void deleteById(String incomeId);
}
