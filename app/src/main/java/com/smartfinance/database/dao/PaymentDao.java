package com.smartfinance.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartfinance.database.entities.PaymentEntity;

import java.util.List;

@Dao
public interface PaymentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(PaymentEntity entity);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<PaymentEntity> entities);

    @Query("SELECT * FROM payments WHERE userId = :userId ORDER BY paymentDate DESC, createdAt DESC")
    LiveData<List<PaymentEntity>> observeAllPayments(String userId);

    @Query("SELECT * FROM payments WHERE loanId = :loanId ORDER BY paymentDate DESC, createdAt DESC")
    LiveData<List<PaymentEntity>> observePaymentsForLoan(String loanId);

    @Query("SELECT * FROM payments WHERE paymentId = :paymentId LIMIT 1")
    LiveData<PaymentEntity> observeById(String paymentId);

    @Query("SELECT * FROM payments WHERE paymentId = :paymentId LIMIT 1")
    PaymentEntity getByIdSync(String paymentId);

    @Query("SELECT * FROM payments WHERE idempotencyKey = :key LIMIT 1")
    PaymentEntity getByIdempotencyKeySync(String key);

    @Query("DELETE FROM payments WHERE userId = :userId")
    void clearForUser(String userId);
}
