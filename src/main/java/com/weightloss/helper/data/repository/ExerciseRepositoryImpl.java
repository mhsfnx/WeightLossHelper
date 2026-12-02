package com.weightloss.helper.data.repository;

import android.content.Context;

import com.weightloss.helper.data.local.AppDatabase;
import com.weightloss.helper.data.local.EntityMapper;
import com.weightloss.helper.data.local.entity.ExerciseRecordEntity;
import com.weightloss.helper.domain.model.ExerciseEntry;
import com.weightloss.helper.domain.repository.ExerciseRepository;
import com.weightloss.helper.domain.repository.RepositoryCallback;

import java.util.ArrayList;
import java.util.List;

public final class ExerciseRepositoryImpl extends BaseRepository
        implements ExerciseRepository {

    public ExerciseRepositoryImpl(Context context) {
        super(context);
    }

    @Override
    public void saveExercise(ExerciseEntry entry, RepositoryCallback<Long> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                postSuccess(callback, database.exerciseRecordDao()
                        .insert(EntityMapper.toEntity(entry)));
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    @Override
    public void loadExercises(
            long startInclusive,
            long endExclusive,
            RepositoryCallback<List<ExerciseEntry>> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                List<ExerciseEntry> entries = new ArrayList<>();
                for (ExerciseRecordEntity entity : database.exerciseRecordDao()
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
