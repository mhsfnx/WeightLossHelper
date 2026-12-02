package com.weightloss.helper.domain.repository;

import java.util.List;

public interface FoodPreferenceRepository {

    void loadTopFavoriteFoodNames(int limit, FoodPreferenceCallback callback);

    interface FoodPreferenceCallback {
        void onLoaded(List<String> favoriteFoods);

        void onError(Throwable error);
    }
}
