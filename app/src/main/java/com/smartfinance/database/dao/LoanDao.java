package com.smartfinance.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartfinance.database.entities.LoanEntity;

import java.util.List;

@Dao
public interface LoanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(LoanEntity loan);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<LoanEntity> loans);

    @Query("SELECT * FROM loans WHERE userId = :userId ORDER BY updatedAt DESC")
    LiveData<List<LoanEntity>> observeAllLoans(String userId);

    @Query("SELECT * FROM loans WHERE userId = :userId AND loanStatus IN ('ACTIVE', 'OVERDUE') ORDER BY nextDueDate ASC")
    LiveData<List<LoanEntity>> observeActiveLoans(String userId);

    @Query("SELECT * FROM loans WHERE loanId = :loanId LIMIT 1")
    LiveData<LoanEntity> observeLoanById(String loanId);

    @Query("SELECT * FROM loans WHERE loanId = :loanId LIMIT 1")
    LoanEntity getLoanByIdSync(String loanId);

    @Query("SELECT COALESCE(SUM(outstandingPrincipalPaise), 0) FROM loans WHERE userId = :userId AND loanStatus IN ('ACTIVE', 'OVERDUE')")
    LiveData<Long> observeTotalOutstandingPaise(String userId);

    @Query("SELECT COALESCE(SUM(principalAmountPaise), 0) FROM loans WHERE userId = :userId AND loanStatus != 'CANCELLED'")
    LiveData<Long> observeTotalPrincipalPaise(String userId);

    @Query("SELECT COALESCE(SUM(totalPaidPaise), 0) FROM loans WHERE userId = :userId")
    LiveData<Long> observeTotalRepaidPaise(String userId);

    @Query("DELETE FROM loans WHERE userId = :userId")
    void clearForUser(String userId);
}
