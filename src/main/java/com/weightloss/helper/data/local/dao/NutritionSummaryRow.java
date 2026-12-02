package com.weightloss.helper.data.local.dao;

import androidx.room.ColumnInfo;

/**
 * Room projection for aggregate nutrition query results.
 */
public final class NutritionSummaryRow {

    @ColumnInfo(name = "protein_grams")
    public double proteinGrams;

    @ColumnInfo(name = "fat_grams")
    public double fatGrams;

    @ColumnInfo(name = "carbs_grams")
    public double carbsGrams;
}
