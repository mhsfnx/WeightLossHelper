package com.weightloss.helper.domain.model;

/**
 * App-facing diet record.
 */
public final class DietEntry {

    private final long id;
    private final String foodName;
    private final double calories;
    private final double protein;
    private final double fat;
    private final double carbs;
    private final long recordDate;
    private final String mealType;
    private final long createdAt;

    public DietEntry(
            long id,
            String foodName,
            double calories,
            double protein,
            double fat,
            double carbs,
            long recordDate,
            String mealType,
            long createdAt) {
        this.id = id;
        this.foodName = foodName;
        this.calories = calories;
        this.protein = protein;
        this.fat = fat;
        this.carbs = carbs;
        this.recordDate = recordDate;
        this.mealType = mealType;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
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

    public long getRecordDate() {
        return recordDate;
    }

    public String getMealType() {
        return mealType;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
