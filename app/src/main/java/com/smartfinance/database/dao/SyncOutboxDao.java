package com.smartfinance.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartfinance.database.entities.SyncOutboxEntity;

import java.util.List;

@Dao
public interface SyncOutboxDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(SyncOutboxEntity entry);

    @Query("SELECT * FROM sync_outbox WHERE syncStatus IN ('PENDING', 'FAILED') ORDER BY createdAt ASC")
    List<SyncOutboxEntity> getPendingOperationsSync();

    @Query("SELECT COUNT(*) FROM sync_outbox WHERE syncStatus IN ('PENDING', 'FAILED')")
    LiveData<Integer> observePendingCount();

    @Query("UPDATE sync_outbox SET syncStatus = :status, retryCount = :retryCount, lastError = :lastError WHERE operationId = :operationId")
    void updateStatus(String operationId, String status, int retryCount, String lastError);

    @Query("DELETE FROM sync_outbox WHERE userId = :userId")
    void clearForUser(String userId);
}
