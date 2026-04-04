package com.github.igorergin.gigaflow.feature.chat.api.domain.model

sealed interface ChatError {
    data object NetworkError : ChatError
    data object TokenExpired : ChatError
    data class Unknown(val message: String) : ChatError
}