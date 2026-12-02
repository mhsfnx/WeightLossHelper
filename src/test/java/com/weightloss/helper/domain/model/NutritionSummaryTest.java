package com.weightloss.helper.domain.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class NutritionSummaryTest {

    @Test
    public void preservesNutrientTotalsAndDetectsData() {
        NutritionSummary summary = new NutritionSummary(35, 18, 62);

        assertEquals(35d, summary.getProteinGrams(), 0.001d);
        assertEquals(18d, summary.getFatGrams(), 0.001d);
        assertEquals(62d, summary.getCarbsGrams(), 0.001d);
        assertTrue(summary.hasAnyIntake());
    }

    @Test
    public void clampsNegativeValuesAndRecognizesEmptySummary() {
        NutritionSummary summary = new NutritionSummary(-1, -2, -3);

        assertEquals(0d, summary.getProteinGrams(), 0.001d);
        assertEquals(0d, summary.getFatGrams(), 0.001d);
        assertEquals(0d, summary.getCarbsGrams(), 0.001d);
        assertFalse(summary.hasAnyIntake());
    }
}
