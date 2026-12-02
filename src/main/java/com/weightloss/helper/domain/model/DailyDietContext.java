package com.weightloss.helper.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Compact summary of food already recorded today.
 */
public final class DailyDietContext {

    private final double totalCalories;
    private final List<String> foodItems;

    public DailyDietContext(double totalCalories, List<String> foodItems) {
        this.totalCalories = totalCalories;
        this.foodItems = foodItems == null
                ? Collections.emptyList()
                : new ArrayList<>(foodItems);
    }

    public double getTotalCalories() {
        return totalCalories;
    }

    public List<String> getFoodItems() {
        return Collections.unmodifiableList(foodItems);
    }
}
