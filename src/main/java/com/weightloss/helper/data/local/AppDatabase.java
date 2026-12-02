package com.weightloss.helper.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.weightloss.helper.data.local.dao.ChatHistoryDao;
import com.weightloss.helper.data.local.dao.ChatImageDao;
import com.weightloss.helper.data.local.dao.DietRecordDao;
import com.weightloss.helper.data.local.dao.ExerciseRecordDao;
import com.weightloss.helper.data.local.dao.NutritionDao;
import com.weightloss.helper.data.local.dao.UserFoodPreferenceDao;
import com.weightloss.helper.data.local.dao.UserProfileDao;
import com.weightloss.helper.data.local.dao.WeightRecordDao;
import com.weightloss.helper.data.local.entity.ChatHistoryEntity;
import com.weightloss.helper.data.local.entity.ChatImageEntity;
import com.weightloss.helper.data.local.entity.DietRecordEntity;
import com.weightloss.helper.data.local.entity.ExerciseRecordEntity;
import com.weightloss.helper.data.local.entity.UserFoodPreferenceEntity;
import com.weightloss.helper.data.local.entity.UserProfileEntity;
import com.weightloss.helper.data.local.entity.WeightRecordEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Offline Room database. Android creates it in the app's private data directory.
 */
@Database(
        entities = {
                UserProfileEntity.class,
                WeightRecordEntity.class,
                DietRecordEntity.class,
                ChatHistoryEntity.class,
                ChatImageEntity.class,
                UserFoodPreferenceEntity.class,
                ExerciseRecordEntity.class
        },
        version = 5,
        exportSchema = true)
public abstract class AppDatabase extends RoomDatabase {

    public static final String DATABASE_NAME = "weight_loss_helper.db";
    public static final ExecutorService DATABASE_EXECUTOR =
            Executors.newSingleThreadExecutor();

    private static volatile AppDatabase instance;

    public abstract UserProfileDao userProfileDao();

    public abstract WeightRecordDao weightRecordDao();

    public abstract DietRecordDao dietRecordDao();

    public abstract ExerciseRecordDao exerciseRecordDao();

    public abstract NutritionDao nutritionDao();

    public abstract ChatHistoryDao chatHistoryDao();

    public abstract ChatImageDao chatImageDao();

    public abstract UserFoodPreferenceDao userFoodPreferenceDao();

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `user_food_preferences` ("
                            + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                            + "`food_name` TEXT, "
                            + "`category` TEXT, "
                            + "`preference_score` REAL NOT NULL, "
                            + "`mention_count` INTEGER NOT NULL, "
                            + "`last_mentioned_at` INTEGER NOT NULL, "
                            + "`is_favorite` INTEGER NOT NULL, "
                            + "`updated_at` INTEGER NOT NULL)");
            database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS "
                            + "`index_user_food_preferences_food_name` "
                            + "ON `user_food_preferences` (`food_name`)");
        }
    };

    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `exercise_records` ("
                            + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                            + "`activity_name` TEXT, "
                            + "`duration_minutes` REAL NOT NULL, "
                            + "`calories_burned` REAL NOT NULL, "
                            + "`record_date` INTEGER NOT NULL, "
                            + "`created_at` INTEGER NOT NULL)");
            database.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_exercise_records_record_date` "
                            + "ON `exercise_records` (`record_date`)");
        }
    };

    public static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE `user_profiles` "
                            + "ADD COLUMN `target_date` INTEGER NOT NULL DEFAULT 0");
            database.execSQL(
                    "ALTER TABLE `user_profiles` "
                            + "ADD COLUMN `daily_calorie_limit` REAL NOT NULL DEFAULT 0");
        }
    };

    public static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `chat_image_attachments` ("
                            + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                            + "`message_id` INTEGER NOT NULL, "
                            + "`storage_key` TEXT NOT NULL, "
                            + "`sort_order` INTEGER NOT NULL, "
                            + "`created_at` INTEGER NOT NULL, "
                            + "FOREIGN KEY(`message_id`) REFERENCES `chat_history`(`id`) "
                            + "ON UPDATE NO ACTION ON DELETE CASCADE)");
            database.execSQL(
                    "CREATE INDEX IF NOT EXISTS "
                            + "`index_chat_image_attachments_message_id` "
                            + "ON `chat_image_attachments` (`message_id`)");
        }
    };

    public static AppDatabase getInstance(Context context) {
        AppDatabase local = instance;
        if (local == null) {
            synchronized (AppDatabase.class) {
                local = instance;
                if (local == null) {
                    Context appContext = context.getApplicationContext();
                    local = Room.databaseBuilder(
                                    appContext,
                                    AppDatabase.class,
                                    DATABASE_NAME)
                            .addMigrations(
                                    MIGRATION_1_2,
                                    MIGRATION_2_3,
                                    MIGRATION_3_4,
                                    MIGRATION_4_5)
                            .build();
                    instance = local;
                }
            }
        }
        return local;
    }
}
