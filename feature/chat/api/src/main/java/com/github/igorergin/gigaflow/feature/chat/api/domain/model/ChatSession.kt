package com.github.igorergin.gigaflow.feature.chat.api.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class ChatSession(
    val id: String,
    val title: String,
    val updatedAt: Long,
    val modelId: String
)