package com.weightloss.helper.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Locally persisted AI conversation message.
 */
@Entity(
        tableName = "chat_history",
        indices = {@Index(value = "timestamp")})
public final class ChatHistoryEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String role = "";

    public String content = "";

    public long timestamp;

    @ColumnInfo(name = "created_at")
    public long createdAt;
}
