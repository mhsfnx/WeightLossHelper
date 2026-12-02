package com.weightloss.helper.domain.model;

/**
 * App-facing exercise record.
 */
public final class ExerciseEntry {

    private final long id;
    private final String activityName;
    private final double durationMinutes;
    private final double caloriesBurned;
    private final long recordDate;
    private final long createdAt;

    public ExerciseEntry(
            long id,
            String activityName,
            double durationMinutes,
            double caloriesBurned,
            long recordDate,
            long createdAt) {
        this.id = id;
        this.activityName = activityName;
        this.durationMinutes = durationMinutes;
        this.caloriesBurned = caloriesBurned;
        this.recordDate = recordDate;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public String getActivityName() {
        return activityName;
    }

    public double getDurationMinutes() {
        return durationMinutes;
    }

    public double getCaloriesBurned() {
        return caloriesBurned;
    }

    public long getRecordDate() {
        return recordDate;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
