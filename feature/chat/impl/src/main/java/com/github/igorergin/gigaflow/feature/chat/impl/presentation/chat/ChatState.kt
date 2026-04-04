package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat

import com.github.igorergin.gigaflow.core.mvi.UiState
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatError
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatMessage

data class ChatState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val error: ChatError? = null
) : UiState