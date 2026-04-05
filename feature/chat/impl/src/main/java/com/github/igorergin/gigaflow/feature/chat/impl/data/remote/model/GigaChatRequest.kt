package com.github.igorergin.gigaflow.feature.chat.impl.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GigaChatRequest(
    @SerialName("model") val model: String,
    @SerialName("messages") val messages: List<GigaChatMessageDto>,
    @SerialName("temperature") val temperature: Float? = null,
    @SerialName("top_p") val topP: Float? = null,
    @SerialName("n") val n: Int? = null,
    @SerialName("stream") val stream: Boolean? = false,
    @SerialName("max_tokens") val maxTokens: Int? = null,
    @SerialName("repetition_penalty") val repetitionPenalty: Float? = null,

    @SerialName("function_call") val functionCall: String? = "auto"
)