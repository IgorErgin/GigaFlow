package com.github.igorergin.gigaflow.feature.chat.impl.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ChoiceDto(
    @SerialName("message") val message: GigaChatMessageDto,
    @SerialName("index") val index: Int,
    @SerialName("finish_reason") val finishReason: String? = null
)