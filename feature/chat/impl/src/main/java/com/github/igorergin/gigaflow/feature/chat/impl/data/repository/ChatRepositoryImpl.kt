package com.github.igorergin.gigaflow.feature.chat.impl.data.repository

import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatMessage
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatSession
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
class ChatRepositoryImpl @Inject constructor(
    private val api: GigaChatService,
    private val chatDao: ChatDao,
    private val messageDao: MessageDao
) : ChatRepository {

    override fun observeChats(): Flow<List<ChatSession>> {
        return chatDao.observeAllChats().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeMessages(chatId: String): Flow<List<ChatMessage>> {
        return messageDao.observeMessagesForChat(chatId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun sendMessage(chatId: String, content: String): Result<ChatMessage> {
        return try {
            ensureChatExists(chatId, content)

            val userMessage = ChatMessage(
                id = UUID.randomUUID().toString(),
                role = MessageRole.USER,
                content = content
            )
            messageDao.insertMessage(userMessage.toEntity(chatId))
            chatDao.updateChatTimestamp(chatId, System.currentTimeMillis())

            val history = messageDao.getMessagesForChat(chatId).map { it.toDomain() }

            val request = GigaChatRequest(
                model = "GigaChat",
                messages = history.map { it.toDto() }
            )

            val response = api.completions(
                requestId = UUID.randomUUID().toString(),
                request = request
            )

            val assistantDto = response.choices.firstOrNull()?.message
                ?: throw Exception("Пустой ответ от GigaChat")

            val assistantMessage = ChatMessage(
                id = UUID.randomUUID().toString(),
                role = MessageRole.ASSISTANT,
                content = assistantDto.content
            )

            messageDao.insertMessage(assistantMessage.toEntity(chatId))
            chatDao.updateChatTimestamp(chatId, System.currentTimeMillis())

            Result.success(assistantMessage)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteChat(chatId: String) {
        chatDao.deleteChat(chatId)
    }

    private suspend fun ensureChatExists(chatId: String, firstMessage: String) {
        val chat = chatDao.getChatById(chatId)
        if (chat == null) {
            // Формируем красивый заголовок из первого сообщения
            val title = if (firstMessage.length > 30) {
                firstMessage.take(30) + "..."
            } else {
                firstMessage
            }

            chatDao.insertChat(
                ChatEntity(
                    id = chatId,
                    title = title,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    modelId = "GigaChat"
                )
            )
        }
    }
}