package com.weightloss.helper.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.weightloss.helper.data.local.entity.ChatHistoryEntity;

import java.util.List;

@Dao
public interface ChatHistoryDao {

    @Insert
    long insert(ChatHistoryEntity message);

    @Query("SELECT * FROM chat_history "
            + "ORDER BY timestamp DESC, id DESC LIMIT :limit")
    List<ChatHistoryEntity> getRecent(int limit);

    @Query("DELETE FROM chat_history")
    void clearAll();
}
