package com.weightloss.helper.domain.repository;

import com.weightloss.helper.domain.model.DailyDietContext;
import com.weightloss.helper.domain.model.DietEntry;

import java.util.List;

public interface DietRepository {

    void saveDiet(DietEntry entry, RepositoryCallback<Long> callback);

    void loadDiets(
            long startInclusive,
            long endExclusive,
            RepositoryCallback<List<DietEntry>> callback);

    void loadTodayContext(DailyDietCallback callback);

    interface DailyDietCallback {
        void onLoaded(DailyDietContext context);

        void onError(Throwable error);
    }
}
