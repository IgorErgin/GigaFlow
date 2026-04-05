package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist

import com.github.igorergin.gigaflow.core.mvi.UiState
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatSession

data class ChatListState(
    val chats: List<ChatSession> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true
) : UiState
