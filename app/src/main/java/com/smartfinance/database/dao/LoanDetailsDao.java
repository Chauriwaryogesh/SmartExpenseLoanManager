package com.smartfinance.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartfinance.database.entities.LoanDetailsEntity;

@Dao
public interface LoanDetailsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(LoanDetailsEntity details);

    @Query("SELECT * FROM loan_details WHERE loanId = :loanId LIMIT 1")
    LiveData<LoanDetailsEntity> observeByLoanId(String loanId);

    @Query("SELECT * FROM loan_details WHERE loanId = :loanId LIMIT 1")
    LoanDetailsEntity getByLoanIdSync(String loanId);

    @Query("DELETE FROM loan_details WHERE userId = :userId")
    void clearForUser(String userId);
}
