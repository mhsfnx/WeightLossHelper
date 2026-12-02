package com.weightloss.helper.data.repository;

import android.content.Context;

import com.weightloss.helper.data.local.AppDatabase;
import com.weightloss.helper.data.local.EntityMapper;
import com.weightloss.helper.data.local.entity.WeightRecordEntity;
import com.weightloss.helper.domain.model.WeightEntry;
import com.weightloss.helper.domain.repository.RepositoryCallback;
import com.weightloss.helper.domain.repository.WeightRepository;

import java.util.ArrayList;
import java.util.List;

public final class WeightRepositoryImpl extends BaseRepository
        implements WeightRepository {

    public WeightRepositoryImpl(Context context) {
        super(context);
    }

    @Override
    public void saveWeight(WeightEntry entry, RepositoryCallback<Long> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                postSuccess(callback, database.weightRecordDao()
                        .insert(EntityMapper.toEntity(entry)));
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    @Override
    public void loadLatestWeight(RepositoryCallback<WeightEntry> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                postSuccess(callback, EntityMapper.toDomain(
                        database.weightRecordDao().getLatest()));
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    @Override
    public void loadWeights(
            long startInclusive,
            long endExclusive,
            RepositoryCallback<List<WeightEntry>> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                List<WeightEntry> entries = new ArrayList<>();
                for (WeightRecordEntity entity : database.weightRecordDao()
                        .getBetween(startInclusive, endExclusive)) {
                    entries.add(EntityMapper.toDomain(entity));
                }
                postSuccess(callback, entries);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }
}
