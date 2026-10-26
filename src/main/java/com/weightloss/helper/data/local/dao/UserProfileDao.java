package com.weightloss.helper.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.weightloss.helper.data.local.entity.UserProfileEntity;

@Dao
public interface UserProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long save(UserProfileEntity profile);

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    UserProfileEntity getById(long id);

    @Delete
    void delete(UserProfileEntity profile);

    @Query("DELETE FROM user_profiles")
    void clearAll();
}
