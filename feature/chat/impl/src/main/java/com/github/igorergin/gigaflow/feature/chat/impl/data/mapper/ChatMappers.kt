package com.github.igorergin.gigaflow.feature.chat.impl.data.mapper

import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatMessage
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatSession
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.MessageRole
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.entity.ChatEntity
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.entity.MessageEntity
import com.github.igorergin.gigaflow.feature.chat.impl.data.remote.model.GigaChatMessageDto


fun MessageEntity.toDomain() = ChatMessage(
    id = id,
    role = when (role.lowercase()) {
        "user" -> MessageRole.USER
        "assistant" -> MessageRole.ASSISTANT
        "system" -> MessageRole.SYSTEM
        "function" -> MessageRole.FUNCTION
        else -> MessageRole.USER
    },
    content = content,
    createdAt = timestamp
)


fun ChatMessage.toEntity(chatId: String) = MessageEntity(
    id = id,
    chatId = chatId,
    role = role.name.lowercase(),
    content = content,
    timestamp = createdAt
)


fun ChatMessage.toDto() = GigaChatMessageDto(
    role = role.name.lowercase(),
    content = content
)

fun ChatEntity.toDomain() = ChatSession(
    id = id,
    title = title,
    updatedAt = updatedAt,
    modelId = modelId
)