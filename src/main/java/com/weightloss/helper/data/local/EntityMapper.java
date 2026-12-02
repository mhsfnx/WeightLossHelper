package com.weightloss.helper.data.local;

import com.weightloss.helper.domain.model.DietEntry;
import com.weightloss.helper.domain.model.ExerciseEntry;
import com.weightloss.helper.domain.model.ChatMessage;
import com.weightloss.helper.domain.model.ChatImageAttachment;
import com.weightloss.helper.domain.model.UserProfile;
import com.weightloss.helper.domain.model.WeightEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts Room entities to app-facing domain models at the data boundary.
 */
public final class EntityMapper {

    private EntityMapper() {
    }

    public static UserProfile toDomain(
            com.weightloss.helper.data.local.entity.UserProfileEntity entity) {
        if (entity == null) {
            return null;
        }
        return new UserProfile(
                entity.id,
                entity.gender,
                entity.age,
                entity.heightCm,
                entity.startWeight,
                entity.targetWeight,
                entity.targetDate,
                entity.dailyCalorieLimit,
                entity.activityLevel,
                entity.isTakingMeds,
                entity.bmr,
                entity.tdee,
                entity.updatedAt);
    }

    public static com.weightloss.helper.data.local.entity.UserProfileEntity toEntity(
            UserProfile profile) {
        com.weightloss.helper.data.local.entity.UserProfileEntity entity =
                new com.weightloss.helper.data.local.entity.UserProfileEntity();
        entity.id = profile.getId();
        entity.gender = profile.getGender();
        entity.age = profile.getAge();
        entity.heightCm = profile.getHeightCm();
        entity.startWeight = profile.getStartWeight();
        entity.targetWeight = profile.getTargetWeight();
        entity.targetDate = profile.getTargetDate();
        entity.dailyCalorieLimit = profile.getDailyCalorieLimit();
        entity.activityLevel = profile.getActivityLevel();
        entity.isTakingMeds = profile.isTakingMeds();
        entity.bmr = profile.getBmr();
        entity.tdee = profile.getTdee();
        entity.updatedAt = profile.getUpdatedAt();
        return entity;
    }

    public static WeightEntry toDomain(
            com.weightloss.helper.data.local.entity.WeightRecordEntity entity) {
        if (entity == null) {
            return null;
        }
        return new WeightEntry(
                entity.id, entity.weight, entity.recordDate, entity.createdAt);
    }

    public static com.weightloss.helper.data.local.entity.WeightRecordEntity toEntity(
            WeightEntry entry) {
        com.weightloss.helper.data.local.entity.WeightRecordEntity entity =
                new com.weightloss.helper.data.local.entity.WeightRecordEntity();
        entity.id = entry.getId();
        entity.weight = entry.getWeight();
        entity.recordDate = entry.getRecordDate();
        entity.createdAt = entry.getCreatedAt();
        return entity;
    }

    public static DietEntry toDomain(
            com.weightloss.helper.data.local.entity.DietRecordEntity entity) {
        if (entity == null) {
            return null;
        }
        return new DietEntry(
                entity.id,
                entity.foodName,
                entity.calories,
                entity.protein,
                entity.fat,
                entity.carbs,
                entity.recordDate,
                entity.mealType,
                entity.createdAt);
    }

    public static com.weightloss.helper.data.local.entity.DietRecordEntity toEntity(
            DietEntry entry) {
        com.weightloss.helper.data.local.entity.DietRecordEntity entity =
                new com.weightloss.helper.data.local.entity.DietRecordEntity();
        entity.id = entry.getId();
        entity.foodName = entry.getFoodName();
        entity.calories = entry.getCalories();
        entity.protein = entry.getProtein();
        entity.fat = entry.getFat();
        entity.carbs = entry.getCarbs();
        entity.recordDate = entry.getRecordDate();
        entity.mealType = entry.getMealType();
        entity.createdAt = entry.getCreatedAt();
        return entity;
    }

    public static ExerciseEntry toDomain(
            com.weightloss.helper.data.local.entity.ExerciseRecordEntity entity) {
        if (entity == null) {
            return null;
        }
        return new ExerciseEntry(
                entity.id,
                entity.activityName,
                entity.durationMinutes,
                entity.caloriesBurned,
                entity.recordDate,
                entity.createdAt);
    }

    public static com.weightloss.helper.data.local.entity.ExerciseRecordEntity toEntity(
            ExerciseEntry entry) {
        com.weightloss.helper.data.local.entity.ExerciseRecordEntity entity =
                new com.weightloss.helper.data.local.entity.ExerciseRecordEntity();
        entity.id = entry.getId();
        entity.activityName = entry.getActivityName();
        entity.durationMinutes = entry.getDurationMinutes();
        entity.caloriesBurned = entry.getCaloriesBurned();
        entity.recordDate = entry.getRecordDate();
        entity.createdAt = entry.getCreatedAt();
        return entity;
    }

    public static ChatMessage toDomain(
            com.weightloss.helper.data.local.entity.ChatHistoryEntity entity) {
        return toDomain(entity, null);
    }

    public static ChatMessage toDomain(
            com.weightloss.helper.data.local.entity.ChatHistoryEntity entity,
            List<com.weightloss.helper.data.local.entity.ChatImageEntity> imageEntities) {
        if (entity == null) {
            return null;
        }
        List<ChatImageAttachment> images = new ArrayList<>();
        if (imageEntities != null) {
            for (com.weightloss.helper.data.local.entity.ChatImageEntity image : imageEntities) {
                images.add(new ChatImageAttachment(
                        image.storageKey,
                        image.sortOrder));
            }
        }
        return new ChatMessage(entity.role, entity.content, images);
    }

    public static com.weightloss.helper.data.local.entity.ChatHistoryEntity toEntity(
            ChatMessage message,
            long timestamp) {
        com.weightloss.helper.data.local.entity.ChatHistoryEntity entity =
                new com.weightloss.helper.data.local.entity.ChatHistoryEntity();
        entity.role = message.getRole();
        entity.content = message.getContent();
        entity.timestamp = timestamp;
        entity.createdAt = timestamp;
        return entity;
    }
}
