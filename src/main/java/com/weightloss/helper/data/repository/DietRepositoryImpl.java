package com.weightloss.helper.data.repository;

import android.content.Context;

import com.weightloss.helper.data.local.AppDatabase;
import com.weightloss.helper.data.local.EntityMapper;
import com.weightloss.helper.data.local.entity.DietRecordEntity;
import com.weightloss.helper.domain.model.DailyDietContext;
import com.weightloss.helper.domain.model.DietEntry;
import com.weightloss.helper.domain.repository.DietRepository;
import com.weightloss.helper.domain.repository.RepositoryCallback;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class DietRepositoryImpl extends BaseRepository
        implements DietRepository {

    public DietRepositoryImpl(Context context) {
        super(context);
    }

    @Override
    public void saveDiet(DietEntry entry, RepositoryCallback<Long> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                postSuccess(callback, database.dietRecordDao()
                        .insert(EntityMapper.toEntity(entry)));
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    @Override
    public void loadDiets(
            long startInclusive,
            long endExclusive,
            RepositoryCallback<List<DietEntry>> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                List<DietEntry> entries = new ArrayList<>();
                for (DietRecordEntity entity : database.dietRecordDao()
                        .getBetween(startInclusive, endExclusive)) {
                    entries.add(EntityMapper.toDomain(entity));
                }
                postSuccess(callback, entries);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    @Override
    public void loadTodayContext(DailyDietCallback callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                ZoneId zone = ZoneId.systemDefault();
                LocalDate today = LocalDate.now(zone);
                long start = today.atStartOfDay(zone).toInstant().toEpochMilli();
                long end = today.plusDays(1)
                        .atStartOfDay(zone).toInstant().toEpochMilli();
                List<DietRecordEntity> records =
                        database.dietRecordDao().getBetween(start, end);
                double total = 0;
                List<String> items = new ArrayList<>(records.size());
                for (DietRecordEntity record : records) {
                    total += record.calories;
                    items.add(String.format(
                            Locale.CHINA,
                            "%s %s 约 %.0f 千卡",
                            record.mealType == null || record.mealType.isEmpty()
                                    ? "餐次未知"
                                    : record.mealType,
                            record.foodName,
                            record.calories));
                }
                DailyDietContext context = new DailyDietContext(total, items);
                mainHandler.post(() -> callback.onLoaded(context));
            } catch (RuntimeException error) {
                mainHandler.post(() -> callback.onError(error));
            }
        });
    }
}
