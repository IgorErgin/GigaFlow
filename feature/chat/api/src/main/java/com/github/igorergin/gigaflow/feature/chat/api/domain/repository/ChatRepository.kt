package com.github.igorergin.gigaflow.feature.chat.api.domain.repository

import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatMessage
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatSession
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    /**
     * Получить список всех чатов, отсортированный по дате обновления.
     */
    fun observeChats(): Flow<List<ChatSession>>

    /**
     * Отправка сообщения и получение ответа от AI в конкретный чат.
     */
    suspend fun sendMessage(chatId: String, content: String): Result<ChatMessage>

    /**
     * Наблюдение за историей сообщений конкретного чата.
     */
    fun observeMessages(chatId: String): Flow<List<ChatMessage>>

    /**
     * Удаление конкретного чата.
     */
    suspend fun deleteChat(chatId: String)
}