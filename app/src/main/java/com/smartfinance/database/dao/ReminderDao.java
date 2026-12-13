package com.smartfinance.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartfinance.database.entities.ReminderEntity;

import java.util.List;

@Dao
public interface ReminderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(ReminderEntity entity);

    @Query("SELECT * FROM reminders WHERE emiId = :emiId AND status = 'SCHEDULED'")
    List<ReminderEntity> getScheduledForEmiSync(String emiId);

    @Query("SELECT * FROM reminders WHERE status = 'SCHEDULED'")
    List<ReminderEntity> getAllScheduledSync();

    @Query("UPDATE reminders SET status = :status, updatedAt = :updatedAt WHERE reminderId = :reminderId")
    void updateStatus(String reminderId, String status, long updatedAt);

    @Query("UPDATE reminders SET status = 'CANCELLED', updatedAt = :updatedAt WHERE emiId = :emiId AND status = 'SCHEDULED'")
    void cancelForEmi(String emiId, long updatedAt);

    @Query("DELETE FROM reminders WHERE userId = :userId")
    void clearForUser(String userId);
}
