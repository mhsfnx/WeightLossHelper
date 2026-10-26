package com.weightloss.helper.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.weightloss.helper.data.local.entity.ExerciseRecordEntity;

import java.util.List;

@Dao
public interface ExerciseRecordDao {

    @Insert
    long insert(ExerciseRecordEntity record);

    @Update
    int update(ExerciseRecordEntity record);

    @Query("SELECT * FROM exercise_records WHERE id = :id LIMIT 1")
    ExerciseRecordEntity getById(long id);

    @Query("SELECT * FROM exercise_records "
            + "WHERE record_date BETWEEN :startInclusive AND :endExclusive "
            + "ORDER BY record_date ASC, id ASC")
    List<ExerciseRecordEntity> getBetween(long startInclusive, long endExclusive);

    @Query("SELECT * FROM exercise_records "
            + "ORDER BY record_date DESC, id DESC LIMIT :limit")
    List<ExerciseRecordEntity> getRecent(int limit);

    @Query("DELETE FROM exercise_records")
    void clearAll();
}
