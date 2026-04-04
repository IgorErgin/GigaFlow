package com.github.igorergin.gigaflow.feature.auth.api.domain.model


data class AuthUser(
    val id: String,
    val email: String,
    val displayName: String?,
    val photoUrl: String?
)