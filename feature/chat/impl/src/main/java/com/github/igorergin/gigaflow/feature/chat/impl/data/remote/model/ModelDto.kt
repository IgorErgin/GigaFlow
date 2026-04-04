package com.github.igorergin.gigaflow.feature.chat.impl.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ModelDto(
    @SerialName("id") val id: String,
    @SerialName("object") val obj: String,
    @SerialName("owned_by") val ownedBy: String
)