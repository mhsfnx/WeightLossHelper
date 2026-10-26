package com.weightloss.helper.data.local.dao;

import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Upsert;

import com.weightloss.helper.data.local.entity.UserFoodPreferenceEntity;

import java.util.List;

@Dao
public interface UserFoodPreferenceDao {

    @Upsert
    void upsert(UserFoodPreferenceEntity preference);

    @Query("SELECT * FROM user_food_preferences "
            + "WHERE is_favorite = 1 "
            + "ORDER BY preference_score DESC, last_mentioned_at DESC LIMIT :limit")
    List<UserFoodPreferenceEntity> getTopFavorites(int limit);

    @Query("SELECT * FROM user_food_preferences "
            + "WHERE food_name = :foodName LIMIT 1")
    UserFoodPreferenceEntity getByName(String foodName);

    @Query("DELETE FROM user_food_preferences")
    void clearAll();
}
