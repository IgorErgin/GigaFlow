package com.github.igorergin.gigaflow.feature.profile.api.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val photoUrl: String?,
    val tokensCount: Int
)