package com.weightloss.helper.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * One estimated food entry.
 */
@Entity(
        tableName = "diet_records",
        indices = {@Index(value = "record_date")})
public final class DietRecordEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "food_name")
    public String foodName = "";

    public double calories;

    public double protein;

    public double fat;

    public double carbs;

    @ColumnInfo(name = "record_date")
    public long recordDate;

    @ColumnInfo(name = "meal_type")
    public String mealType = "";

    @ColumnInfo(name = "created_at")
    public long createdAt;
}
