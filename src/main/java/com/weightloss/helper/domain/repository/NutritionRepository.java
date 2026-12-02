package com.weightloss.helper.domain.repository;

import com.weightloss.helper.domain.model.NutritionSummary;

public interface NutritionRepository {

    void loadSummary(
            long startInclusive,
            long endExclusive,
            RepositoryCallback<NutritionSummary> callback);
}
