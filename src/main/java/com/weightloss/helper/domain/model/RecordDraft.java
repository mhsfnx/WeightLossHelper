package com.weightloss.helper.domain.model;

/**
 * Validated record extracted from a DeepSeek function call.
 */
public final class RecordDraft {

    public enum Type {
        WEIGHT,
        DIET,
        EXERCISE
    }

    private final Type type;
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

    private RecordDraft(
            Type type,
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

    public static RecordDraft weight(long recordDate, double weight) {
        return new RecordDraft(Type.WEIGHT, recordDate, weight,
                "", 0, 0, 0, 0, "", "", 0, 0);
    }

    public static RecordDraft diet(
            long recordDate,
            String foodName,
            double calories,
            double protein,
            double fat,
            double carbs,
            String mealType) {
        return new RecordDraft(Type.DIET, recordDate, 0,
                foodName, calories, protein, fat, carbs, mealType, "", 0, 0);
    }

    public static RecordDraft exercise(
            long recordDate,
            String activityName,
            double durationMinutes,
            double caloriesBurned) {
        return new RecordDraft(Type.EXERCISE, recordDate, 0,
                "", 0, 0, 0, 0, "",
                activityName, durationMinutes, caloriesBurned);
    }

    public Type getType() {
        return type;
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
