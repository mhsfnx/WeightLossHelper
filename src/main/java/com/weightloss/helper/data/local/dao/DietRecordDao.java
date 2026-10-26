package com.weightloss.helper.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.weightloss.helper.data.local.entity.DietRecordEntity;

import java.util.List;

@Dao
public interface DietRecordDao {

    @Insert
    long insert(DietRecordEntity record);

    @Update
    int update(DietRecordEntity record);

    @Delete
    void delete(DietRecordEntity record);

    @Query("SELECT * FROM diet_records ORDER BY record_date DESC, id DESC")
    List<DietRecordEntity> getAll();

    @Query("SELECT * FROM diet_records WHERE id = :id LIMIT 1")
    DietRecordEntity getById(long id);

    @Query("SELECT * FROM diet_records "
            + "ORDER BY record_date DESC, id DESC LIMIT :limit")
    List<DietRecordEntity> getRecent(int limit);

    @Query("SELECT * FROM diet_records "
            + "WHERE record_date BETWEEN :startInclusive AND :endExclusive "
            + "ORDER BY record_date ASC, id ASC")
    List<DietRecordEntity> getBetween(long startInclusive, long endExclusive);

    @Query("SELECT COALESCE(SUM(calories), 0) FROM diet_records "
            + "WHERE record_date BETWEEN :startInclusive AND :endExclusive")
    double totalCaloriesBetween(long startInclusive, long endExclusive);

    @Query("DELETE FROM diet_records")
    void clearAll();
}
