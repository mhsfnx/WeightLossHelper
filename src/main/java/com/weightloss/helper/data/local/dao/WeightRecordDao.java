package com.weightloss.helper.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.weightloss.helper.data.local.entity.WeightRecordEntity;

import java.util.List;

@Dao
public interface WeightRecordDao {

    @Insert
    long insert(WeightRecordEntity record);

    @Update
    int update(WeightRecordEntity record);

    @Delete
    void delete(WeightRecordEntity record);

    @Query("SELECT * FROM weight_records ORDER BY record_date DESC, id DESC LIMIT 1")
    WeightRecordEntity getLatest();

    @Query("SELECT * FROM weight_records WHERE id = :id LIMIT 1")
    WeightRecordEntity getById(long id);

    @Query("SELECT * FROM weight_records "
            + "ORDER BY record_date DESC, id DESC LIMIT :limit")
    List<WeightRecordEntity> getRecent(int limit);

    @Query("SELECT * FROM weight_records "
            + "WHERE record_date BETWEEN :startInclusive AND :endExclusive "
            + "ORDER BY record_date ASC, id ASC")
    List<WeightRecordEntity> getBetween(long startInclusive, long endExclusive);

    @Query("DELETE FROM weight_records")
    void clearAll();
}
