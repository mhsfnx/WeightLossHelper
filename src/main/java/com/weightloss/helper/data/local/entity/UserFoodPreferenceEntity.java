package com.weightloss.helper.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Compact local food-preference profile derived from the user's eating history.
 */
@Entity(
        tableName = "user_food_preferences",
        indices = {@Index(value = "food_name", unique = true)})
public final class UserFoodPreferenceEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "food_name")
    public String foodName = "";

    public String category = "";

    @ColumnInfo(name = "preference_score")
    public double preferenceScore;

    @ColumnInfo(name = "mention_count")
    public int mentionCount;

    @ColumnInfo(name = "last_mentioned_at")
    public long lastMentionedAt;

    @ColumnInfo(name = "is_favorite")
    public boolean isFavorite;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;
}
