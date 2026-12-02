package com.weightloss.helper.data.repository;

import android.content.Context;

import com.weightloss.helper.data.local.AppDatabase;
import com.weightloss.helper.data.local.EntityMapper;
import com.weightloss.helper.data.local.entity.UserProfileEntity;
import com.weightloss.helper.domain.model.UserProfile;
import com.weightloss.helper.domain.model.WeightEntry;
import com.weightloss.helper.domain.repository.ProfileRepository;
import com.weightloss.helper.domain.repository.RepositoryCallback;

/**
 * Room implementation of profile persistence.
 */
public final class ProfileRepositoryImpl extends BaseRepository
        implements ProfileRepository {

    public ProfileRepositoryImpl(Context context) {
        super(context);
    }

    @Override
    public void loadProfile(RepositoryCallback<UserProfile> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                postSuccess(callback, EntityMapper.toDomain(
                        database.userProfileDao()
                                .getById(UserProfileEntity.SINGLE_PROFILE_ID)));
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    @Override
    public void saveProfile(UserProfile profile, RepositoryCallback<Long> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                postSuccess(callback, database.userProfileDao()
                        .save(EntityMapper.toEntity(profile)));
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }

    @Override
    public void saveProfileAndWeight(
            UserProfile profile,
            WeightEntry weight,
            RepositoryCallback<Void> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    database.userProfileDao().save(EntityMapper.toEntity(profile));
                    database.weightRecordDao().insert(EntityMapper.toEntity(weight));
                });
                postSuccess(callback, null);
            } catch (RuntimeException error) {
                postError(callback, error);
            }
        });
    }
}
