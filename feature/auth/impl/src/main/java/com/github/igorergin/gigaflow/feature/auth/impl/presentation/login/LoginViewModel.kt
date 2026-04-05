package com.github.igorergin.gigaflow.feature.auth.impl.presentation.login

import androidx.lifecycle.viewModelScope
import com.github.igorergin.gigaflow.core.mvi.BaseViewModel
import com.github.igorergin.gigaflow.feature.auth.impl.domain.usecase.ObserveAuthStateUseCase
import com.github.igorergin.gigaflow.feature.auth.impl.domain.usecase.SignInUseCase
import com.github.igorergin.gigaflow.feature.auth.impl.domain.usecase.SignInWithGoogleUseCase
import com.github.igorergin.gigaflow.feature.auth.impl.domain.usecase.SignUpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val observeAuthStateUseCase: ObserveAuthStateUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
) : BaseViewModel<LoginState, LoginIntent, LoginEffect>(LoginState()) {

    init {
        observeAuthState()
    }

    override fun onIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.EmailChanged -> updateState { copy(email = intent.email, error = null) }
            is LoginIntent.PasswordChanged -> updateState {
                copy(
                    password = intent.password,
                    error = null
                )
            }

            is LoginIntent.SignInClicked -> validateAndSignIn()
            is LoginIntent.SignUpClicked -> validateAndSignUp()
            is LoginIntent.GoogleSignInClicked -> triggerGoogleFlow()
            is LoginIntent.OnGoogleTokenReceived -> performGoogleSignIn(intent.idToken)
            is LoginIntent.OnGoogleSignInError -> updateState {
                copy(
                    error = intent.error,
                    isLoading = false
                )
            }

            is LoginIntent.ErrorDismissed -> updateState { copy(error = null) }
        }
    }

    private fun triggerGoogleFlow() {
        sendEffect(LoginEffect.LaunchGoogleSignIn)
    }

    private fun performGoogleSignIn(idToken: String) {
        updateState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            signInWithGoogleUseCase(idToken)
                .onFailure { exception ->
                    updateState { copy(isLoading = false, error = exception.message) }
                }
        }
    }

    private fun observeAuthState() {
        observeAuthStateUseCase()
            .onEach { user ->
                if (user != null) {
                    sendEffect(LoginEffect.NavigateToChatList)
                }
            }
            .launchIn(viewModelScope)
    }

    private fun validateAndSignIn() {
        val email = currentState.email.trim()
        val password = currentState.password

        if (!EMAIL_REGEX.matches(email)) {
            updateState { copy(error = "Некорректный формат E-mail") }
            return
        }

        if (password.length < 6) {
            updateState { copy(error = "Пароль должен быть не менее 6 символов") }
            return
        }

        performAction { signInUseCase(email, password) }
    }

    private fun validateAndSignUp() {
        if (currentState.email.isBlank() || currentState.password.isBlank()) {
            updateState { copy(error = "Заполните все поля") }
            return
        }
        performAction { signUpUseCase(currentState.email, currentState.password) }
    }

    private fun performAction(action: suspend () -> Result<Any>) {
        updateState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                action()
                    .onFailure { exception ->
                        val message = exception.localizedMessage ?: "Ошибка авторизации"
                        updateState { copy(isLoading = false, error = message) }
                        sendEffect(LoginEffect.ShowSnackbar(message))
                    }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                updateState {
                    copy(
                        isLoading = false,
                        error = "Проблемы с сетью. Попробуйте позже."
                    )
                }
            }
        }
    }

    companion object {
        private val EMAIL_REGEX = Regex(
            "[a-zA-Z0-9\\+\\.\\_\\%\\-\\+]{1,256}" +
                    "\\@" +
                    "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                    "(" +
                    "\\." +
                    "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                    ")+"
        )
    }
}