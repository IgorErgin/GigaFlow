package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat

import com.github.igorergin.gigaflow.core.mvi.UiEffect
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatError

sealed interface ChatEffect : UiEffect {
    data class ShowError(val error: ChatError) : ChatEffect
    data object ScrollToBottom : ChatEffect
}