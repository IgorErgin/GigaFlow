package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat

import com.github.igorergin.gigaflow.core.mvi.UiState
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatError
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatMessage

data class ChatState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val error: ChatError? = null,

    val availableModels: List<String> = listOf("GigaChat-2", "GigaChat-2-Pro", "GigaChat-2-Max"),
    val selectedModel: String = "GigaChat-2-Pro",
    val isModelMenuExpanded: Boolean = false
) : UiState