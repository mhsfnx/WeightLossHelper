package com.weightloss.helper.data.repository;

import android.content.Context;

import com.weightloss.helper.data.local.AiModelPreferences;
import com.weightloss.helper.data.local.ApiKeyStore;
import com.weightloss.helper.data.local.AppDatabase;
import com.weightloss.helper.data.local.storage.ChatImageStore;
import com.weightloss.helper.domain.repository.LocalDataAdminRepository;
import com.weightloss.helper.domain.repository.RepositoryCallback;

import java.io.IOException;

public final class LocalDataAdminRepositoryImpl extends BaseRepository
        implements LocalDataAdminRepository {

    private final ChatImageStore chatImageStore;
    private final ApiKeyStore apiKeyStore;
    private final AiModelPreferences aiModelPreferences;

    public LocalDataAdminRepositoryImpl(
            Context context,
            ChatImageStore chatImageStore,
            ApiKeyStore apiKeyStore,
            AiModelPreferences aiModelPreferences) {
        super(context);
        this.chatImageStore = chatImageStore;
        this.apiKeyStore = apiKeyStore;
        this.aiModelPreferences = aiModelPreferences;
    }

    @Override
    public void clearAllData(RepositoryCallback<Void> callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    database.chatImageDao().clearAll();
                    database.chatHistoryDao().clearAll();
                    database.weightRecordDao().clearAll();
                    database.dietRecordDao().clearAll();
                    database.exerciseRecordDao().clearAll();
                    database.userFoodPreferenceDao().clearAll();
                    database.userProfileDao().clearAll();
                });
                chatImageStore.deleteAllSync();
                apiKeyStore.clearAll();
                aiModelPreferences.clearAll();
                postSuccess(callback, null);
            } catch (IOException | RuntimeException error) {
                postError(callback, error);
            }
        });
    }
}
