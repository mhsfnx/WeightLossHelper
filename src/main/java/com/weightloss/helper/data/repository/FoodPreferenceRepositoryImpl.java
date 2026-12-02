package com.weightloss.helper.data.repository;

import android.content.Context;

import com.weightloss.helper.data.local.AppDatabase;
import com.weightloss.helper.data.local.entity.UserFoodPreferenceEntity;
import com.weightloss.helper.domain.repository.FoodPreferenceRepository;

import java.util.ArrayList;
import java.util.List;

public final class FoodPreferenceRepositoryImpl extends BaseRepository
        implements FoodPreferenceRepository {

    public FoodPreferenceRepositoryImpl(Context context) {
        super(context);
    }

    @Override
    public void loadTopFavoriteFoodNames(int limit, FoodPreferenceCallback callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                List<UserFoodPreferenceEntity> rows =
                        database.userFoodPreferenceDao().getTopFavorites(limit);
                List<String> names = new ArrayList<>(rows.size());
                for (UserFoodPreferenceEntity row : rows) {
                    if (row.foodName != null && !row.foodName.trim().isEmpty()) {
                        names.add(row.foodName.trim());
                    }
                }
                mainHandler.post(() -> callback.onLoaded(names));
            } catch (RuntimeException error) {
                mainHandler.post(() -> callback.onError(error));
            }
        });
    }
}
