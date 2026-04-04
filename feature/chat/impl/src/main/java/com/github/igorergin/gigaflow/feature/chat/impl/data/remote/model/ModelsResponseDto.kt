package com.github.igorergin.gigaflow.feature.chat.impl.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ModelsResponseDto(
    @SerialName("object") val obj: String,
    @SerialName("data") val data: List<ModelDto>
)