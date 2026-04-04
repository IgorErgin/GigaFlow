package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat

import com.github.igorergin.gigaflow.core.mvi.UiIntent

sealed interface ChatIntent : UiIntent {
    data class InputTextChanged(val text: String) : ChatIntent
    data object SendMessageClicked : ChatIntent
    data object ClearHistoryClicked : ChatIntent
    data object ErrorDismissed : ChatIntent
}