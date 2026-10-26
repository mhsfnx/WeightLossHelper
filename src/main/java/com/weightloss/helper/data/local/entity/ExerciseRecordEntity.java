package com.weightloss.helper.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * One locally stored exercise session and its estimated calorie expenditure.
 */
@Entity(
        tableName = "exercise_records",
        indices = {@Index(value = "record_date")})
public final class ExerciseRecordEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "activity_name")
    public String activityName = "";

    @ColumnInfo(name = "duration_minutes")
    public double durationMinutes;

    @ColumnInfo(name = "calories_burned")
    public double caloriesBurned;

    @ColumnInfo(name = "record_date")
    public long recordDate;

    @ColumnInfo(name = "created_at")
    public long createdAt;
}
