package com.weightloss.helper.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Single local profile used by onboarding and recommendation calculations.
 */
@Entity(tableName = "user_profiles")
public final class UserProfileEntity {

    public static final long SINGLE_PROFILE_ID = 1L;

    @PrimaryKey
    public long id = SINGLE_PROFILE_ID;

    public String gender = "";

    public int age;

    @ColumnInfo(name = "height_cm")
    public double heightCm;

    @ColumnInfo(name = "start_weight")
    public double startWeight;

    @ColumnInfo(name = "target_weight")
    public double targetWeight;

    @ColumnInfo(name = "target_date")
    public long targetDate;

    @ColumnInfo(name = "daily_calorie_limit")
    public double dailyCalorieLimit;

    @ColumnInfo(name = "activity_level")
    public String activityLevel = "";

    @ColumnInfo(name = "is_taking_meds")
    public boolean isTakingMeds;

    public double bmr;

    public double tdee;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;
}
