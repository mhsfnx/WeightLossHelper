package com.weightloss.helper.domain.repository;

import com.weightloss.helper.domain.model.ChatMessage;
import com.weightloss.helper.domain.model.RecordReference;

import java.util.List;

public interface ChatRepository {

    void saveMessage(ChatMessage message, MessageCallback callback);

    void loadRecentMessages(int limit, HistoryCallback callback);

    void loadRecentRecordReferences(int limit, RecordReferenceCallback callback);

    interface MessageCallback {
        void onComplete(Throwable error);
    }

    interface HistoryCallback {
        void onLoaded(List<ChatMessage> messages);

        void onError(Throwable error);
    }

    interface RecordReferenceCallback {
        void onLoaded(List<RecordReference> references);

        void onError(Throwable error);
    }
}
