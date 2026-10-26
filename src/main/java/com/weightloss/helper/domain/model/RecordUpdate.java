package com.weightloss.helper.domain.model;

/**
 * A complete replacement for an existing local record selected by its database ID.
 */
public final class RecordUpdate {

    private final RecordDraft.Type type;
    private final long recordId;
    private final long recordDate;
    private final double weight;
    private final String foodName;
    private final double calories;
    private final double protein;
    private final double fat;
    private final double carbs;
    private final String mealType;
    private final String activityName;
    private final double durationMinutes;
    private final double caloriesBurned;

    private RecordUpdate(
            RecordDraft.Type type,
            long recordId,
            long recordDate,
            double weight,
            String foodName,
            double calories,
            double protein,
            double fat,
            double carbs,
            String mealType,
            String activityName,
            double durationMinutes,
            double caloriesBurned) {
        this.type = type;
        this.recordId = recordId;
        this.recordDate = recordDate;
        this.weight = weight;
        this.foodName = foodName;
        this.calories = calories;
        this.protein = protein;
        this.fat = fat;
        this.carbs = carbs;
        this.mealType = mealType;
        this.activityName = activityName;
        this.durationMinutes = durationMinutes;
        this.caloriesBurned = caloriesBurned;
    }

    public static RecordUpdate weight(long recordId, long recordDate, double weight) {
        return new RecordUpdate(RecordDraft.Type.WEIGHT, recordId, recordDate,
                weight, "", 0, 0, 0, 0, "", "", 0, 0);
    }

    public static RecordUpdate diet(
            long recordId,
            long recordDate,
            String foodName,
            double calories,
            double protein,
            double fat,
            double carbs,
            String mealType) {
        return new RecordUpdate(RecordDraft.Type.DIET, recordId, recordDate,
                0, foodName, calories, protein, fat, carbs, mealType, "", 0, 0);
    }

    public static RecordUpdate exercise(
            long recordId,
            long recordDate,
            String activityName,
            double durationMinutes,
            double caloriesBurned) {
        return new RecordUpdate(RecordDraft.Type.EXERCISE, recordId, recordDate,
                0, "", 0, 0, 0, 0, "",
                activityName, durationMinutes, caloriesBurned);
    }

    public RecordDraft.Type getType() {
        return type;
    }

    public long getRecordId() {
        return recordId;
    }

    public long getRecordDate() {
        return recordDate;
    }

    public double getWeight() {
        return weight;
    }

    public String getFoodName() {
        return foodName;
    }

    public double getCalories() {
        return calories;
    }

    public double getProtein() {
        return protein;
    }

    public double getFat() {
        return fat;
    }

    public double getCarbs() {
        return carbs;
    }

    public String getMealType() {
        return mealType;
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
}
