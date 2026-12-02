package com.weightloss.helper.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.weightloss.helper.data.local.entity.ChatImageEntity;

import java.util.List;

@Dao
public interface ChatImageDao {

    @Insert
    List<Long> insertAll(List<ChatImageEntity> images);

    @Query("SELECT * FROM chat_image_attachments "
            + "WHERE message_id IN (:messageIds) "
            + "ORDER BY message_id ASC, sort_order ASC")
    List<ChatImageEntity> getForMessageIds(List<Long> messageIds);

    @Query("DELETE FROM chat_image_attachments")
    void clearAll();
}
