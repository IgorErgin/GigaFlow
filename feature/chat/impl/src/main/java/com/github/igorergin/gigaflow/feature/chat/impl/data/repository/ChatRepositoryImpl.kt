package com.github.igorergin.gigaflow.feature.chat.impl.data.repository

import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatMessage
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.MessageRole
import com.github.igorergin.gigaflow.feature.chat.api.domain.repository.ChatRepository
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.dao.ChatDao
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.dao.MessageDao
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.entity.ChatEntity
import com.github.igorergin.gigaflow.feature.chat.impl.data.mapper.toDomain
import com.github.igorergin.gigaflow.feature.chat.impl.data.mapper.toDto
import com.github.igorergin.gigaflow.feature.chat.impl.data.mapper.toEntity
import com.github.igorergin.gigaflow.feature.chat.impl.data.remote.GigaChatService
import com.github.igorergin.gigaflow.feature.chat.impl.data.remote.model.GigaChatRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ChatRepositoryImpl @Inject constructor(
    private val api: GigaChatService,
    private val chatDao: ChatDao,
    private val messageDao: MessageDao
) : ChatRepository {

    private val defaultChatId = "default_session"

    override fun observeMessages(): Flow<List<ChatMessage>> {
        return messageDao.observeMessagesForChat(defaultChatId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun sendMessage(content: String): Result<ChatMessage> {
        return try {
            ensureChatExists()

            val userMessage = ChatMessage(
                id = UUID.randomUUID().toString(),
                role = MessageRole.USER,
                content = content
            )
            messageDao.insertMessage(userMessage.toEntity(defaultChatId))
            chatDao.updateChatTimestamp(defaultChatId, System.currentTimeMillis())

            val history = messageDao.getMessagesForChat(defaultChatId).map { it.toDomain() }

            val request = GigaChatRequest(
                model = "GigaChat",
                messages = history.map { it.toDto() }
            )
            val response = api.completions(request)

            val assistantDto = response.choices.firstOrNull()?.message
                ?: throw Exception("Пустой ответ от GigaChat")

            val assistantMessage = ChatMessage(
                id = UUID.randomUUID().toString(),
                role = MessageRole.ASSISTANT,
                content = assistantDto.content
            )

            messageDao.insertMessage(assistantMessage.toEntity(defaultChatId))
            chatDao.updateChatTimestamp(defaultChatId, System.currentTimeMillis())

            Result.success(assistantMessage)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearHistory() {
        chatDao.deleteChat(defaultChatId)
    }


    private suspend fun ensureChatExists() {
        val chat = chatDao.getChatById(defaultChatId)
        if (chat == null) {
            chatDao.insertChat(
                ChatEntity(
                    id = defaultChatId,
                    title = "Новый диалог",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    modelId = "GigaChat"
                )
            )
        }
    }
}