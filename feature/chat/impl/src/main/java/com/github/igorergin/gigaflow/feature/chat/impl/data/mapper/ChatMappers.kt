package com.github.igorergin.gigaflow.feature.chat.impl.data.mapper

import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatMessage
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.MessageRole
import com.github.igorergin.gigaflow.feature.chat.impl.data.local.entity.MessageEntity
import com.github.igorergin.gigaflow.feature.chat.impl.data.remote.model.GigaChatMessageDto


internal fun MessageEntity.toDomain() = ChatMessage(
    id = id,
    role = when (role.lowercase()) {
        "user" -> MessageRole.USER
        "assistant" -> MessageRole.ASSISTANT
        "system" -> MessageRole.SYSTEM
        else -> MessageRole.USER
    },
    content = content,
    createdAt = timestamp
)


internal fun ChatMessage.toEntity(chatId: String) = MessageEntity(
    id = id,
    chatId = chatId,
    role = role.name.lowercase(),
    content = content,
    timestamp = createdAt
)


internal fun ChatMessage.toDto() = GigaChatMessageDto(
    role = role.name.lowercase(),
    content = content
)