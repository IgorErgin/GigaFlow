package com.github.igorergin.gigaflow.feature.chat.impl.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface MessageDao {
    /**
     * Наблюдение за сообщениями конкретного чата в хронологическом порядке.
     */
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    fun observeMessagesForChat(chatId: String): Flow<List<MessageEntity>>

    /**
     * Одноразовый запрос сообщений.
     */
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    suspend fun getMessagesForChat(chatId: String): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)
}