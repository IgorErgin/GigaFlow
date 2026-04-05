package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist

import com.github.igorergin.gigaflow.core.mvi.UiEffect

sealed interface ChatListEffect : UiEffect {
    data class NavigateToChat(val chatId: String) : ChatListEffect
}