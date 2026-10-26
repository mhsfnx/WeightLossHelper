package com.weightloss.helper.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.weightloss.helper.data.local.AppDatabase;
import com.weightloss.helper.data.local.entity.ChatHistoryEntity;
import com.weightloss.helper.data.local.entity.DietRecordEntity;
import com.weightloss.helper.data.local.entity.ExerciseRecordEntity;
import com.weightloss.helper.data.local.entity.UserFoodPreferenceEntity;
import com.weightloss.helper.data.local.entity.UserProfileEntity;
import com.weightloss.helper.data.local.entity.WeightRecordEntity;
import com.weightloss.helper.domain.model.ChatMessage;
import com.weightloss.helper.domain.model.RecordDraft;
import com.weightloss.helper.domain.model.RecordReference;
import com.weightloss.helper.domain.model.RecordUpdate;
import com.weightloss.helper.domain.model.ProfileUpdate;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * App-facing access to all local records.
 */
public final class LocalDataRepository {

    private static final DateTimeFormatter RECORD_TIME_FORMAT =
            DateTimeFormatter.ofPattern("MM-dd HH:mm", Locale.CHINA);

    private final AppDatabase database;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public LocalDataRepository(Context context) {
        database = AppDatabase.getInstance(context);
    }

    public void saveProfile(UserProfileEntity profile, ResultCallback<Long> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                long id = database.userProfileDao().save(profile);
                postSuccess(callback, id);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    public void loadProfile(ResultCallback<UserProfileEntity> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                UserProfileEntity profile = database.userProfileDao()
                        .getById(UserProfileEntity.SINGLE_PROFILE_ID);
                postSuccess(callback, profile);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    public void saveProfileAndWeight(
            UserProfileEntity profile,
            WeightRecordEntity weightRecord,
            ResultCallback<Void> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    database.userProfileDao().save(profile);
                    database.weightRecordDao().insert(weightRecord);
                });
                postSuccess(callback, null);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    public void saveWeightRecord(WeightRecordEntity record, ResultCallback<Long> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                long id = database.weightRecordDao().insert(record);
                postSuccess(callback, id);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    public void loadLatestWeight(ResultCallback<WeightRecordEntity> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                postSuccess(callback, database.weightRecordDao().getLatest());
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    public void loadWeightRecords(
            long startInclusive,
            long endExclusive,
            ResultCallback<List<WeightRecordEntity>> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                postSuccess(callback, database.weightRecordDao()
                        .getBetween(startInclusive, endExclusive));
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    public void saveDietRecord(DietRecordEntity record, ResultCallback<Long> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                long id = database.dietRecordDao().insert(record);
                postSuccess(callback, id);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    public void loadDietRecords(
            long startInclusive,
            long endExclusive,
            ResultCallback<List<DietRecordEntity>> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                postSuccess(callback, database.dietRecordDao()
                        .getBetween(startInclusive, endExclusive));
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    public void loadExerciseRecords(
            long startInclusive,
            long endExclusive,
            ResultCallback<List<ExerciseRecordEntity>> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                postSuccess(callback, database.exerciseRecordDao()
                        .getBetween(startInclusive, endExclusive));
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    public void applyAiOperations(
            List<RecordDraft> drafts,
            List<RecordUpdate> updates,
            ProfileUpdate profileUpdate,
            ResultCallback<Void> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                long now = System.currentTimeMillis();
                database.runInTransaction(() -> {
                    for (RecordDraft draft : drafts) {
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

    public void saveFoodPreference(
            UserFoodPreferenceEntity preference,
            ResultCallback<Void> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                database.userFoodPreferenceDao().upsert(preference);
                postSuccess(callback, null);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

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

    public void saveChatMessage(ChatMessage message, ChatMessageCallback callback) {
        long now = System.currentTimeMillis();
        ChatHistoryEntity entity = new ChatHistoryEntity();
        entity.role = message.getRole();
        entity.content = message.getContent();
        entity.timestamp = now;
        entity.createdAt = now;

        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                database.chatHistoryDao().insert(entity);
                mainHandler.post(() -> callback.onComplete(null));
            } catch (RuntimeException error) {
                mainHandler.post(() -> callback.onComplete(error));
            }
        });
    }

    public void loadRecentChatMessages(int limit, ChatHistoryCallback callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                List<ChatHistoryEntity> rows = database.chatHistoryDao().getRecent(limit);
                Collections.reverse(rows);
                List<ChatMessage> messages = new ArrayList<>(rows.size());
                for (ChatHistoryEntity row : rows) {
                    messages.add(new ChatMessage(row.role, row.content));
                }
                mainHandler.post(() -> callback.onLoaded(messages));
            } catch (RuntimeException error) {
                mainHandler.post(() -> callback.onError(error));
            }
        });
    }

    public void loadRecentRecordReferences(int limit, RecordReferenceCallback callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                List<RecordReference> references = new ArrayList<>();
                for (WeightRecordEntity record
                        : database.weightRecordDao().getRecent(limit)) {
                    references.add(new RecordReference(
                            RecordDraft.Type.WEIGHT,
                            record.id,
                            record.recordDate,
                            "体重记录 ID=" + record.id + "，"
                                    + formatTime(record.recordDate) + "，"
                                    + String.format(Locale.CHINA, "%.1f kg", record.weight)));
                }
                for (DietRecordEntity record
                        : database.dietRecordDao().getRecent(limit)) {
                    references.add(new RecordReference(
                            RecordDraft.Type.DIET,
                            record.id,
                            record.recordDate,
                            "饮食记录 ID=" + record.id + "，"
                                    + formatTime(record.recordDate) + "，"
                                    + record.foodName + "，"
                                    + String.format(Locale.CHINA, "%.0f 千卡", record.calories)
                                    + "，" + record.mealType));
                }
                for (ExerciseRecordEntity record
                        : database.exerciseRecordDao().getRecent(limit)) {
                    references.add(new RecordReference(
                            RecordDraft.Type.EXERCISE,
                            record.id,
                            record.recordDate,
                            "运动记录 ID=" + record.id + "，"
                                    + formatTime(record.recordDate) + "，"
                                    + record.activityName + "，"
                                    + String.format(Locale.CHINA, "%.0f 分钟", record.durationMinutes)
                                    + "，"
                                    + String.format(Locale.CHINA, "%.0f 千卡", record.caloriesBurned)));
                }
                references.sort(Comparator.comparingLong(RecordReference::getRecordDate)
                        .reversed());
                if (references.size() > limit) {
                    references = new ArrayList<>(references.subList(0, limit));
                }
                List<RecordReference> result = references;
                mainHandler.post(() -> callback.onLoaded(result));
            } catch (RuntimeException error) {
                mainHandler.post(() -> callback.onError(error));
            }
        });
    }

    public void clearAllData(ResultCallback<Void> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    database.chatHistoryDao().clearAll();
                    database.weightRecordDao().clearAll();
                    database.dietRecordDao().clearAll();
                    database.exerciseRecordDao().clearAll();
                    database.userFoodPreferenceDao().clearAll();
                    database.userProfileDao().clearAll();
                });
                postSuccess(callback, null);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    private <T> void postSuccess(ResultCallback<T> callback, T result) {
        mainHandler.post(() -> callback.onComplete(result, null));
    }

    private <T> void postError(ResultCallback<T> callback, RuntimeException error) {
        mainHandler.post(() -> callback.onComplete(null, error));
    }

    public interface ResultCallback<T> {
        void onComplete(T result, Throwable error);
    }

    public interface ChatHistoryCallback {
        void onLoaded(List<ChatMessage> messages);

        void onError(Throwable error);
    }

    public interface ChatMessageCallback {
        void onComplete(Throwable error);
    }

    public interface FoodPreferenceCallback {
        void onLoaded(List<String> favoriteFoods);

        void onError(Throwable error);
    }

    public interface RecordReferenceCallback {
        void onLoaded(List<RecordReference> references);

        void onError(Throwable error);
    }

    private String formatTime(long timestamp) {
        return Instant.ofEpochMilli(timestamp)
                .atZone(ZoneId.systemDefault())
                .format(RECORD_TIME_FORMAT);
    }
}
