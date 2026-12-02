package com.weightloss.helper.data.local.storage;

import android.graphics.Bitmap;
import android.net.Uri;

import com.weightloss.helper.domain.model.ChatImageAttachment;

import java.io.IOException;
import java.util.List;

/**
 * Persists chat image bytes independently from Room and chat UI state.
 */
public interface ChatImageStore {

    void persistAll(List<Uri> sourceUris, PersistCallback callback);

    void loadThumbnail(
            String storageKey,
            int requestedSize,
            ThumbnailCallback callback);

    Uri uriFor(ChatImageAttachment image);

    void deleteAllSync() throws IOException;

    interface PersistCallback {
        void onSaved(List<ChatImageAttachment> images);

        void onError(Throwable error);
    }

    interface ThumbnailCallback {
        void onLoaded(Bitmap bitmap);
    }
}
