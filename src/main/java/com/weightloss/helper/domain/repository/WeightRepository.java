package com.weightloss.helper.domain.repository;

import com.weightloss.helper.domain.model.WeightEntry;

import java.util.List;

public interface WeightRepository {

    void saveWeight(WeightEntry entry, RepositoryCallback<Long> callback);

    void loadLatestWeight(RepositoryCallback<WeightEntry> callback);

    void loadWeights(
            long startInclusive,
            long endExclusive,
            RepositoryCallback<List<WeightEntry>> callback);
}
