package com.weightloss.helper.domain.ai;

import com.weightloss.helper.domain.model.ChatMessage;
import com.weightloss.helper.domain.model.DailyDietContext;
import com.weightloss.helper.domain.model.AiTimeContext;
import com.weightloss.helper.domain.model.RecordReference;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Business-level context sent to any text-model provider.
 */
public final class AiChatRequest {

    private final List<ChatMessage> conversation;
    private final List<String> favoriteFoods;
    private final List<RecordReference> recentRecords;
    private final DailyDietContext dailyDietContext;
    private final AiTimeContext timeContext;

    public AiChatRequest(
            List<ChatMessage> conversation,
            List<String> favoriteFoods,
            List<RecordReference> recentRecords,
            DailyDietContext dailyDietContext) {
        this(
                conversation,
                favoriteFoods,
                recentRecords,
                dailyDietContext,
                AiTimeContext.now());
    }

    public AiChatRequest(
            List<ChatMessage> conversation,
            List<String> favoriteFoods,
            List<RecordReference> recentRecords,
            DailyDietContext dailyDietContext,
            AiTimeContext timeContext) {
        this.conversation = new ArrayList<>(conversation);
        this.favoriteFoods = new ArrayList<>(favoriteFoods);
        this.recentRecords = new ArrayList<>(recentRecords);
        this.dailyDietContext = dailyDietContext;
        this.timeContext = timeContext;
    }

    public List<ChatMessage> getConversation() {
        return Collections.unmodifiableList(conversation);
    }

    public List<String> getFavoriteFoods() {
        return Collections.unmodifiableList(favoriteFoods);
    }

    public List<RecordReference> getRecentRecords() {
        return Collections.unmodifiableList(recentRecords);
    }

    public DailyDietContext getDailyDietContext() {
        return dailyDietContext;
    }

    public AiTimeContext getTimeContext() {
        return timeContext;
    }
}
