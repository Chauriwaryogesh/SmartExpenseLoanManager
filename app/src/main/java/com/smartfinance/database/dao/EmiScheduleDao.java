package com.smartfinance.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartfinance.database.entities.EmiScheduleEntity;

import java.util.List;

@Dao
public interface EmiScheduleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(EmiScheduleEntity entity);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<EmiScheduleEntity> entities);

    @Query("SELECT * FROM emi_schedules WHERE loanId = :loanId ORDER BY installmentNumber ASC")
    LiveData<List<EmiScheduleEntity>> observeByLoanId(String loanId);

    @Query("SELECT * FROM emi_schedules WHERE loanId = :loanId ORDER BY installmentNumber ASC")
    List<EmiScheduleEntity> getByLoanIdSync(String loanId);

    @Query("SELECT * FROM emi_schedules WHERE emiId = :emiId LIMIT 1")
    EmiScheduleEntity getByIdSync(String emiId);

    @Query("SELECT * FROM emi_schedules WHERE userId = :userId AND status NOT IN ('PAID', 'CANCELLED') AND dueDate <= :endDateMillis ORDER BY dueDate ASC")
    LiveData<List<EmiScheduleEntity>> observeUpcomingAndOverdue(String userId, long endDateMillis);

    @Query("SELECT * FROM emi_schedules WHERE userId = :userId AND status NOT IN ('PAID', 'CANCELLED') ORDER BY dueDate ASC")
    List<EmiScheduleEntity> getAllPendingSync(String userId);

    @Query("DELETE FROM emi_schedules WHERE loanId = :loanId AND amountPaidPaise = 0")
    void deleteUnpaidForLoan(String loanId);

    @Query("DELETE FROM emi_schedules WHERE userId = :userId")
    void clearForUser(String userId);
}
