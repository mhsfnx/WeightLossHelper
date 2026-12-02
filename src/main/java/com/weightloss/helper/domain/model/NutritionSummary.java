package com.weightloss.helper.domain.model;

/**
 * Aggregated macronutrient intake for a selected time range.
 */
public final class NutritionSummary {

    private final double proteinGrams;
    private final double fatGrams;
    private final double carbsGrams;

    public NutritionSummary(
            double proteinGrams,
            double fatGrams,
            double carbsGrams) {
        this.proteinGrams = Math.max(0, proteinGrams);
        this.fatGrams = Math.max(0, fatGrams);
        this.carbsGrams = Math.max(0, carbsGrams);
    }

    public static NutritionSummary empty() {
        return new NutritionSummary(0, 0, 0);
    }

    public double getProteinGrams() {
        return proteinGrams;
    }

    public double getFatGrams() {
        return fatGrams;
    }

    public double getCarbsGrams() {
        return carbsGrams;
    }

    public boolean hasAnyIntake() {
        return proteinGrams > 0 || fatGrams > 0 || carbsGrams > 0;
    }
}
