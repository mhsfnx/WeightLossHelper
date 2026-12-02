package com.weightloss.helper.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.weightloss.helper.data.local.AppDatabase;
import com.weightloss.helper.domain.repository.RepositoryCallback;

/**
 * Shared asynchronous execution and main-thread callback delivery for local repositories.
 */
abstract class BaseRepository {

    protected final AppDatabase database;
    protected final Handler mainHandler = new Handler(Looper.getMainLooper());

    protected BaseRepository(Context context) {
        database = AppDatabase.getInstance(context.getApplicationContext());
    }

    protected <T> void postSuccess(RepositoryCallback<T> callback, T result) {
        mainHandler.post(() -> callback.onComplete(result, null));
    }

    protected <T> void postError(RepositoryCallback<T> callback, Throwable error) {
        mainHandler.post(() -> callback.onComplete(null, error));
    }
}
