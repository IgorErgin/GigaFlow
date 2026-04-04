package com.github.igorergin.gigaflow.feature.chat.api.domain.repository

import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow


interface ChatRepository {

    /**
     * Отправка сообщения и получение ответа от AI.
     */
    suspend fun sendMessage(content: String): Result<ChatMessage>

    /**
     * Наблюдение за историей сообщений текущего чата.
     */
    fun observeMessages(): Flow<List<ChatMessage>>

    /**
     * Очистка истории текущего чата.
     */
    suspend fun clearHistory()
}