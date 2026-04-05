package com.github.igorergin.gigaflow.feature.chat.impl.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GigaChatMessageDto(
    @SerialName("role") val role: String,
    @SerialName("content") val content: String
)