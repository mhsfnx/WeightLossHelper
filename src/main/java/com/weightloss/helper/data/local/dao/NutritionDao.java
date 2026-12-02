package com.weightloss.helper.data.local.dao;

import androidx.room.Dao;
import androidx.room.Query;

@Dao
public interface NutritionDao {

    @Query("SELECT "
            + "COALESCE(SUM(protein), 0) AS protein_grams, "
            + "COALESCE(SUM(fat), 0) AS fat_grams, "
            + "COALESCE(SUM(carbs), 0) AS carbs_grams "
            + "FROM diet_records "
            + "WHERE record_date >= :startInclusive "
            + "AND record_date < :endExclusive")
    NutritionSummaryRow totalBetween(long startInclusive, long endExclusive);
}
