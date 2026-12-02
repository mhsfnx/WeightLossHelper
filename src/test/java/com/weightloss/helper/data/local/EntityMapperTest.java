package com.weightloss.helper.data.local;

import com.weightloss.helper.data.local.entity.ChatHistoryEntity;
import com.weightloss.helper.data.local.entity.ChatImageEntity;
import com.weightloss.helper.data.local.entity.DietRecordEntity;
import com.weightloss.helper.data.local.entity.ExerciseRecordEntity;
import com.weightloss.helper.data.local.entity.UserProfileEntity;
import com.weightloss.helper.data.local.entity.WeightRecordEntity;
import com.weightloss.helper.domain.model.ChatMessage;
import com.weightloss.helper.domain.model.DietEntry;
import com.weightloss.helper.domain.model.ExerciseEntry;
import com.weightloss.helper.domain.model.UserProfile;
import com.weightloss.helper.domain.model.WeightEntry;

import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public final class EntityMapperTest {

    @Test
    public void mapsEntityFieldsToDomainModels() {
        UserProfileEntity profileEntity = new UserProfileEntity();
        profileEntity.id = 1L;
        profileEntity.gender = "女";
        profileEntity.age = 24;
        profileEntity.heightCm = 165;
        profileEntity.startWeight = 70;
        profileEntity.targetWeight = 60;
        profileEntity.targetDate = 123L;
        profileEntity.dailyCalorieLimit = 1700;
        profileEntity.activityLevel = "轻度活动";
        profileEntity.isTakingMeds = true;
        profileEntity.bmr = 1400;
        profileEntity.tdee = 1900;
        profileEntity.updatedAt = 456L;

        UserProfile profile = EntityMapper.toDomain(profileEntity);
        assertEquals("女", profile.getGender());
        assertEquals(24, profile.getAge());
        assertEquals(165d, profile.getHeightCm(), 0.001d);
        assertEquals(1700d, profile.getDailyCalorieLimit(), 0.001d);
        assertEquals(true, profile.isTakingMeds());

        WeightRecordEntity weightEntity = new WeightRecordEntity();
        weightEntity.id = 2L;
        weightEntity.weight = 68.5;
        weightEntity.recordDate = 1000L;
        weightEntity.createdAt = 2000L;
        WeightEntry weight = EntityMapper.toDomain(weightEntity);
        assertEquals(68.5d, weight.getWeight(), 0.001d);
        assertEquals(1000L, weight.getRecordDate());

        DietRecordEntity dietEntity = new DietRecordEntity();
        dietEntity.id = 3L;
        dietEntity.foodName = "面";
        dietEntity.calories = 480;
        dietEntity.mealType = "午餐";
        dietEntity.recordDate = 3000L;
        DietEntry diet = EntityMapper.toDomain(dietEntity);
        assertEquals("面", diet.getFoodName());
        assertEquals(480d, diet.getCalories(), 0.001d);

        ExerciseRecordEntity exerciseEntity = new ExerciseRecordEntity();
        exerciseEntity.id = 4L;
        exerciseEntity.activityName = "跑步";
        exerciseEntity.durationMinutes = 30;
        exerciseEntity.caloriesBurned = 260;
        ExerciseEntry exercise = EntityMapper.toDomain(exerciseEntity);
        assertEquals("跑步", exercise.getActivityName());
        assertEquals(260d, exercise.getCaloriesBurned(), 0.001d);

        ChatHistoryEntity chatEntity = new ChatHistoryEntity();
        chatEntity.id = 5L;
        chatEntity.role = ChatMessage.ROLE_USER;
        chatEntity.content = "今天 72.5 kg";
        ChatImageEntity chatImage = new ChatImageEntity();
        chatImage.messageId = 5L;
        chatImage.storageKey = "chat_123.img";
        chatImage.sortOrder = 0;
        ChatMessage message = EntityMapper.toDomain(
                chatEntity,
                Collections.singletonList(chatImage));
        assertEquals("今天 72.5 kg", message.getContent());
        assertTrue(message.hasImages());
        assertEquals("chat_123.img", message.getImages().get(0).getStorageKey());
    }
}
