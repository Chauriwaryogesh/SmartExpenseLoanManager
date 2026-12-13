package com.smartfinance.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartfinance.database.entities.UserProfileEntity;

@Dao
public interface UserProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(UserProfileEntity profile);

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    LiveData<UserProfileEntity> observeById(String userId);

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    UserProfileEntity getByIdSync(String userId);

    @Query("DELETE FROM user_profiles WHERE userId = :userId")
    void deleteById(String userId);

    @Query("DELETE FROM user_profiles")
    void clearAll();
}
