package com.weightloss.helper.data.repository;

import android.content.Context;

import com.weightloss.helper.data.local.AppDatabase;
import com.weightloss.helper.data.local.EntityMapper;
import com.weightloss.helper.data.local.entity.ChatHistoryEntity;
import com.weightloss.helper.data.local.entity.ChatImageEntity;
import com.weightloss.helper.data.local.entity.DietRecordEntity;
import com.weightloss.helper.data.local.entity.ExerciseRecordEntity;
import com.weightloss.helper.data.local.entity.WeightRecordEntity;
import com.weightloss.helper.domain.model.ChatMessage;
import com.weightloss.helper.domain.model.RecordDraft;
import com.weightloss.helper.domain.model.RecordReference;
import com.weightloss.helper.domain.repository.ChatRepository;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ChatRepositoryImpl extends BaseRepository
        implements ChatRepository {

    private static final DateTimeFormatter RECORD_TIME_FORMAT =
            DateTimeFormatter.ofPattern("MM-dd HH:mm", Locale.CHINA);

    public ChatRepositoryImpl(Context context) {
        super(context);
    }

    @Override
    public void saveMessage(ChatMessage message, MessageCallback callback) {
        long now = System.currentTimeMillis();
        ChatHistoryEntity entity = EntityMapper.toEntity(message, now);

        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                database.runInTransaction(() -> {
                    long messageId = database.chatHistoryDao().insert(entity);
                    insertImages(messageId, message, now);
                });
                mainHandler.post(() -> callback.onComplete(null));
            } catch (RuntimeException error) {
                mainHandler.post(() -> callback.onComplete(error));
            }
        });
    }

    @Override
    public void loadRecentMessages(int limit, HistoryCallback callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                List<ChatHistoryEntity> rows = database.chatHistoryDao().getRecent(limit);
                Collections.reverse(rows);
                Map<Long, List<ChatImageEntity>> imagesByMessage = loadImages(rows);
                List<ChatMessage> messages = new ArrayList<>(rows.size());
                for (ChatHistoryEntity row : rows) {
                    messages.add(EntityMapper.toDomain(
                            row,
                            imagesByMessage.get(row.id)));
                }
                mainHandler.post(() -> callback.onLoaded(messages));
            } catch (RuntimeException error) {
                mainHandler.post(() -> callback.onError(error));
            }
        });
    }

    private void insertImages(
            long messageId,
            ChatMessage message,
            long createdAt) {
        if (!message.hasImages()) {
            return;
        }
        List<ChatImageEntity> entities = new ArrayList<>(message.getImages().size());
        for (int index = 0; index < message.getImages().size(); index++) {
            ChatImageEntity image = new ChatImageEntity();
            image.messageId = messageId;
            image.storageKey = message.getImages().get(index).getStorageKey();
            image.sortOrder = index;
            image.createdAt = createdAt;
            entities.add(image);
        }
        database.chatImageDao().insertAll(entities);
    }

    private Map<Long, List<ChatImageEntity>> loadImages(List<ChatHistoryEntity> rows) {
        Map<Long, List<ChatImageEntity>> result = new HashMap<>();
        if (rows.isEmpty()) {
            return result;
        }
        List<Long> messageIds = new ArrayList<>(rows.size());
        for (ChatHistoryEntity row : rows) {
            messageIds.add(row.id);
        }
        for (ChatImageEntity image : database.chatImageDao().getForMessageIds(messageIds)) {
            List<ChatImageEntity> images = result.get(image.messageId);
            if (images == null) {
                images = new ArrayList<>();
                result.put(image.messageId, images);
            }
            images.add(image);
        }
        return result;
    }

    @Override
    public void loadRecentRecordReferences(int limit, RecordReferenceCallback callback) {
        AppDatabase.DATABASE_EXECUTOR.execute(() -> {
            try {
                List<RecordReference> references = new ArrayList<>();
                for (WeightRecordEntity record : database.weightRecordDao().getRecent(limit)) {
                    references.add(new RecordReference(
                            RecordDraft.Type.WEIGHT,
                            record.id,
                            record.recordDate,
                            "体重记录 ID=" + record.id + "，"
                                    + formatTime(record.recordDate) + "，"
                                    + String.format(Locale.CHINA, "%.1f kg", record.weight)));
                }
                for (DietRecordEntity record : database.dietRecordDao().getRecent(limit)) {
                    references.add(new RecordReference(
                            RecordDraft.Type.DIET,
                            record.id,
                            record.recordDate,
                            "饮食记录 ID=" + record.id + "，"
                                    + formatTime(record.recordDate) + "，"
                                    + record.foodName + "，"
                                    + String.format(Locale.CHINA, "%.0f 千卡", record.calories)
                                    + "，" + record.mealType));
                }
                for (ExerciseRecordEntity record
                        : database.exerciseRecordDao().getRecent(limit)) {
                    references.add(new RecordReference(
                            RecordDraft.Type.EXERCISE,
                            record.id,
                            record.recordDate,
                            "运动记录 ID=" + record.id + "，"
                                    + formatTime(record.recordDate) + "，"
                                    + record.activityName + "，"
                                    + String.format(Locale.CHINA, "%.0f 分钟", record.durationMinutes)
                                    + "，"
                                    + String.format(Locale.CHINA, "%.0f 千卡", record.caloriesBurned)));
                }
                references.sort(Comparator.comparingLong(RecordReference::getRecordDate)
                        .reversed());
                if (references.size() > limit) {
                    references = new ArrayList<>(references.subList(0, limit));
                }
                List<RecordReference> result = references;
                mainHandler.post(() -> callback.onLoaded(result));
            } catch (RuntimeException error) {
                mainHandler.post(() -> callback.onError(error));
            }
        });
    }

    private String formatTime(long timestamp) {
        return Instant.ofEpochMilli(timestamp)
                .atZone(ZoneId.systemDefault())
                .format(RECORD_TIME_FORMAT);
    }
}
