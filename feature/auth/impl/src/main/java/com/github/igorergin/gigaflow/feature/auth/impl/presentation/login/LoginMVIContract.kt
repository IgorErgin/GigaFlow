package com.github.igorergin.gigaflow.feature.auth.impl.presentation.login

import com.github.igorergin.gigaflow.core.mvi.UiEffect
import com.github.igorergin.gigaflow.core.mvi.UiIntent
import com.github.igorergin.gigaflow.core.mvi.UiState

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
) : UiState


sealed interface LoginIntent : UiIntent {
    data class EmailChanged(val email: String) : LoginIntent
    data class PasswordChanged(val password: String) : LoginIntent
    data object SignInClicked : LoginIntent
    data object SignUpClicked : LoginIntent
    data object ErrorDismissed : LoginIntent
    data object GoogleSignInClicked : LoginIntent
    data class OnGoogleTokenReceived(val idToken: String) : LoginIntent
    data class OnGoogleSignInError(val error: String) : LoginIntent

}


sealed interface LoginEffect : UiEffect {
    data object NavigateToChatList : LoginEffect
    data class ShowSnackbar(val message: String) : LoginEffect
    data object LaunchGoogleSignIn : LoginEffect

}