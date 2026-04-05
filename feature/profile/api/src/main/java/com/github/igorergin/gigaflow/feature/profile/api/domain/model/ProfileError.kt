package com.github.igorergin.gigaflow.feature.profile.api.domain.model

sealed interface ProfileError {
    data object NotAuthorized : ProfileError
    data class NetworkError(val message: String) : ProfileError
    data class Unknown(val message: String) : ProfileError
}