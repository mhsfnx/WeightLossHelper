package com.weightloss.helper.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * A durable local image associated with a chat history row.
 */
@Entity(
        tableName = "chat_image_attachments",
        foreignKeys = @ForeignKey(
                entity = ChatHistoryEntity.class,
                parentColumns = "id",
                childColumns = "message_id",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("message_id")})
public final class ChatImageEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "message_id")
    public long messageId;

    @ColumnInfo(name = "storage_key")
    @NonNull
    public String storageKey = "";

    @ColumnInfo(name = "sort_order")
    public int sortOrder;

    @ColumnInfo(name = "created_at")
    public long createdAt;
}
