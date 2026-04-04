package com.github.igorergin.gigaflow.feature.chat.impl.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.entity.ChatEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ChatDao {
    /**
     * Возвращает список всех чатов, отсортированный по времени последнего обновления (сначала новые).
     */

    @Query("SELECT * FROM chats ORDER BY updatedAt DESC")
    fun observeAllChats(): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE id = :chatId")
    suspend fun getChatById(chatId: String): ChatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity)

    @Query("DELETE FROM chats WHERE id = :chatId")
    suspend fun deleteChat(chatId: String)


    @Query("UPDATE chats SET updatedAt = :timestamp WHERE id = :chatId")
    suspend fun updateChatTimestamp(chatId: String, timestamp: Long)
}