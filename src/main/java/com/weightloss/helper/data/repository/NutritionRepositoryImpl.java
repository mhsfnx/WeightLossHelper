package com.weightloss.helper.data.repository;

import android.content.Context;

import com.weightloss.helper.data.local.AppDatabase;
import com.weightloss.helper.data.local.dao.NutritionSummaryRow;
import com.weightloss.helper.domain.model.NutritionSummary;
import com.weightloss.helper.domain.repository.NutritionRepository;
import com.weightloss.helper.domain.repository.RepositoryCallback;

public final class NutritionRepositoryImpl extends BaseRepository
        implements NutritionRepository {

    public NutritionRepositoryImpl(Context context) {
        super(context);
    }

    @Override
    public void loadSummary(
            long startInclusive,
            long endExclusive,
            RepositoryCallback<NutritionSummary> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                NutritionSummaryRow row = database.nutritionDao()
                        .totalBetween(startInclusive, endExclusive);
                NutritionSummary summary = row == null
                        ? NutritionSummary.empty()
                        : new NutritionSummary(
                        row.proteinGrams,
                        row.fatGrams,
                        row.carbsGrams);
                postSuccess(callback, summary);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }
}
