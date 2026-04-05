package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist

import com.github.igorergin.gigaflow.core.mvi.UiIntent

sealed interface ChatListIntent : UiIntent {
    data class ChatClicked(val chatId: String) : ChatListIntent
    data class DeleteChatClicked(val chatId: String) : ChatListIntent
    data object CreateNewChatClicked : ChatListIntent
    data class SearchQueryChanged(val query: String) : ChatListIntent
}