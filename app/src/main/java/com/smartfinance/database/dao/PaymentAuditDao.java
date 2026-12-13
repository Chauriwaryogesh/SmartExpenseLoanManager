package com.smartfinance.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;

import com.smartfinance.database.entities.PaymentAuditEntity;

@Dao
public interface PaymentAuditDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(PaymentAuditEntity audit);
}
