package com.weightloss.helper.data.repository;

import android.content.Context;

import com.weightloss.helper.data.local.AppDatabase;
import com.weightloss.helper.data.local.entity.DietRecordEntity;
import com.weightloss.helper.data.local.entity.ExerciseRecordEntity;
import com.weightloss.helper.data.local.entity.UserFoodPreferenceEntity;
import com.weightloss.helper.data.local.entity.UserProfileEntity;
import com.weightloss.helper.data.local.entity.WeightRecordEntity;
import com.weightloss.helper.domain.model.ProfileUpdate;
import com.weightloss.helper.domain.model.RecordDraft;
import com.weightloss.helper.domain.model.RecordUpdate;
import com.weightloss.helper.domain.repository.AiRecordRepository;
import com.weightloss.helper.domain.repository.RepositoryCallback;

import java.util.List;

/**
 * Executes all AI-issued mutations in one Room transaction.
 */
public final class AiRecordRepositoryImpl extends BaseRepository
        implements AiRecordRepository {

    public AiRecordRepositoryImpl(Context context) {
        super(context);
    }

    @Override
    public void applyOperations(
            List<RecordDraft> inserts,
            List<RecordUpdate> updates,
            ProfileUpdate profileUpdate,
            RepositoryCallback<Void> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                long now = System.currentTimeMillis();
                database.runInTransaction(() -> {
                    for (RecordDraft draft : inserts) {
                        insertDraft(draft, now);
                    }
                    for (RecordUpdate update : updates) {
                        applyUpdate(update, now);
                    }
                    if (profileUpdate != null) {
                        applyProfileUpdate(profileUpdate, now);
                    }
                });
                postSuccess(callback, null);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    private void applyProfileUpdate(ProfileUpdate update, long now) {
        UserProfileEntity profile = database.userProfileDao()
                .getById(UserProfileEntity.SINGLE_PROFILE_ID);
        if (profile == null) {
            profile = new UserProfileEntity();
        }
        if (update.getGender() != null) {
            profile.gender = update.getGender();
        }
        if (update.getAge() != null) {
            profile.age = update.getAge();
        }
        if (update.getHeightCm() != null) {
            profile.heightCm = update.getHeightCm();
        }
        if (update.getTargetWeight() != null) {
            profile.targetWeight = update.getTargetWeight();
        }
        if (update.getTargetDate() != null) {
            profile.targetDate = update.getTargetDate();
        }
        if (update.getDailyCalorieLimit() != null) {
            profile.dailyCalorieLimit = update.getDailyCalorieLimit();
        }
        if (update.getActivityLevel() != null) {
            profile.activityLevel = update.getActivityLevel();
        }
        if (update.getTakingMeds() != null) {
            profile.isTakingMeds = update.getTakingMeds();
        }

        long weightDate = update.getRecordDate() == null ? now : update.getRecordDate();
        double currentWeight;
        if (update.getCurrentWeight() != null) {
            currentWeight = update.getCurrentWeight();
            WeightRecordEntity weight = new WeightRecordEntity();
            weight.weight = currentWeight;
            weight.recordDate = weightDate;
            weight.createdAt = now;
            database.weightRecordDao().insert(weight);
            if (profile.startWeight <= 0) {
                profile.startWeight = currentWeight;
            }
        } else {
            WeightRecordEntity latest = database.weightRecordDao().getLatest();
            currentWeight = latest == null ? 0 : latest.weight;
            if (profile.startWeight <= 0 && currentWeight > 0) {
                profile.startWeight = currentWeight;
            }
        }

        if (profile.age > 0
                && profile.heightCm > 0
                && currentWeight > 0
                && ("男".equals(profile.gender) || "女".equals(profile.gender))) {
            double genderOffset = "女".equals(profile.gender) ? -161d : 5d;
            profile.bmr = 10d * currentWeight
                    + 6.25d * profile.heightCm
                    - 5d * profile.age
                    + genderOffset;
            profile.tdee = profile.bmr * activityFactor(profile.activityLevel);
        }
        profile.updatedAt = now;
        database.userProfileDao().save(profile);
    }

    private double activityFactor(String activityLevel) {
        if ("轻度活动".equals(activityLevel)) {
            return 1.375d;
        }
        if ("中度活动".equals(activityLevel)) {
            return 1.55d;
        }
        if ("高强度活动".equals(activityLevel)) {
            return 1.725d;
        }
        return 1.2d;
    }

    private void insertDraft(RecordDraft draft, long now) {
        if (draft.getType() == RecordDraft.Type.WEIGHT) {
            WeightRecordEntity weight = new WeightRecordEntity();
            weight.weight = draft.getWeight();
            weight.recordDate = draft.getRecordDate();
            weight.createdAt = now;
            database.weightRecordDao().insert(weight);
        } else if (draft.getType() == RecordDraft.Type.DIET) {
            DietRecordEntity diet = new DietRecordEntity();
            diet.foodName = draft.getFoodName();
            diet.calories = draft.getCalories();
            diet.protein = draft.getProtein();
            diet.fat = draft.getFat();
            diet.carbs = draft.getCarbs();
            diet.mealType = draft.getMealType();
            diet.recordDate = draft.getRecordDate();
            diet.createdAt = now;
            database.dietRecordDao().insert(diet);
            updateFoodPreference(draft.getFoodName(), draft.getRecordDate(), now);
        } else if (draft.getType() == RecordDraft.Type.EXERCISE) {
            ExerciseRecordEntity exercise = new ExerciseRecordEntity();
            exercise.activityName = draft.getActivityName();
            exercise.durationMinutes = draft.getDurationMinutes();
            exercise.caloriesBurned = draft.getCaloriesBurned();
            exercise.recordDate = draft.getRecordDate();
            exercise.createdAt = now;
            database.exerciseRecordDao().insert(exercise);
        }
    }

    private void applyUpdate(RecordUpdate update, long now) {
        if (update.getType() == RecordDraft.Type.WEIGHT) {
            WeightRecordEntity weight =
                    database.weightRecordDao().getById(update.getRecordId());
            if (weight == null) {
                throw new IllegalArgumentException("Weight record not found.");
            }
            weight.weight = update.getWeight();
            weight.recordDate = update.getRecordDate();
            database.weightRecordDao().update(weight);
        } else if (update.getType() == RecordDraft.Type.DIET) {
            DietRecordEntity diet =
                    database.dietRecordDao().getById(update.getRecordId());
            if (diet == null) {
                throw new IllegalArgumentException("Diet record not found.");
            }
            diet.foodName = update.getFoodName();
            diet.calories = update.getCalories();
            diet.protein = update.getProtein();
            diet.fat = update.getFat();
            diet.carbs = update.getCarbs();
            diet.mealType = update.getMealType();
            diet.recordDate = update.getRecordDate();
            database.dietRecordDao().update(diet);
            updateFoodPreference(update.getFoodName(), update.getRecordDate(), now);
        } else if (update.getType() == RecordDraft.Type.EXERCISE) {
            ExerciseRecordEntity exercise =
                    database.exerciseRecordDao().getById(update.getRecordId());
            if (exercise == null) {
                throw new IllegalArgumentException("Exercise record not found.");
            }
            exercise.activityName = update.getActivityName();
            exercise.durationMinutes = update.getDurationMinutes();
            exercise.caloriesBurned = update.getCaloriesBurned();
            exercise.recordDate = update.getRecordDate();
            database.exerciseRecordDao().update(exercise);
        }
    }

    private void updateFoodPreference(String rawFoodName, long recordDate, long now) {
        String foodName = rawFoodName.trim();
        if (foodName.isEmpty()) {
            return;
        }
        UserFoodPreferenceEntity preference =
                database.userFoodPreferenceDao().getByName(foodName);
        if (preference == null) {
            preference = new UserFoodPreferenceEntity();
            preference.foodName = foodName;
        }
        preference.mentionCount += 1;
        preference.preferenceScore = Math.min(
                100d, Math.max(20d, preference.preferenceScore * 0.8d + 20d));
        preference.lastMentionedAt = recordDate;
        preference.isFavorite = preference.mentionCount >= 2;
        preference.updatedAt = now;
        database.userFoodPreferenceDao().upsert(preference);
    }
}
