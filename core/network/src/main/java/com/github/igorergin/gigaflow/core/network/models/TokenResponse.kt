package com.github.igorergin.gigaflow.core.network.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@OptIn(kotlinx.serialization.InternalSerializationApi::class)
@Serializable
data class TokenResponse(
    @SerialName("access_token")
    val accessToken: String,

    @SerialName("expires_at")
    val expiresAt: Long
)