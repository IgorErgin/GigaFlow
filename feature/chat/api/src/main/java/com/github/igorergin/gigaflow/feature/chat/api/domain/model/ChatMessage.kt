package com.github.igorergin.gigaflow.feature.chat.api.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class ChatMessage(
    val id: String,
    val role: MessageRole,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)