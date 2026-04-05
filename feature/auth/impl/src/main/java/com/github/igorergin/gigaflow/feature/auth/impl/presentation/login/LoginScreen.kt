package com.github.igorergin.gigaflow.feature.auth.impl.presentation.login

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.igorergin.gigaflow.core.ui.GigaFlowTheme
import com.github.igorergin.gigaflow.feature.auth.impl.BuildConfig
import com.github.igorergin.gigaflow.feature.auth.impl.R
import com.github.igorergin.gigaflow.feature.auth.impl.presentation.login.components.LoginActions
import com.github.igorergin.gigaflow.feature.auth.impl.presentation.login.components.LoginFields
import com.github.igorergin.gigaflow.feature.auth.impl.presentation.login.components.LoginHeader
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToChats: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val serverClientId = BuildConfig.GOOGLE_SERVER_CLIENT_ID

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LoginEffect.NavigateToChatList -> onNavigateToChats()
                is LoginEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
                is LoginEffect.LaunchGoogleSignIn -> {
                    scope.launch {
                        try {
                            Log.d("AUTH_DEBUG", "Запуск Credential Manager с ID: $serverClientId")

                            val googleIdOption = GetGoogleIdOption.Builder()
                                .setFilterByAuthorizedAccounts(false)
                                .setServerClientId(serverClientId)
                                .setAutoSelectEnabled(false)
                                .build()

                            val request = GetCredentialRequest.Builder()
                                .addCredentialOption(googleIdOption)
                                .build()

                            val result = credentialManager.getCredential(context, request)

                            val idToken =
                                result.credential.data.getString("com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID_TOKEN")
                                    ?: result.credential.data.getString("idToken")

                            if (idToken != null) {
                                Log.d("AUTH_DEBUG", "Токен получен успешно")
                                viewModel.onIntent(LoginIntent.OnGoogleTokenReceived(idToken))
                            } else {
                                viewModel.onIntent(LoginIntent.OnGoogleSignInError("Не удалось получить токен"))
                            }
                        } catch (e: GetCredentialException) {
                            viewModel.onIntent(
                                LoginIntent.OnGoogleSignInError(
                                    e.localizedMessage ?: "Ошибка Google"
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.login_title), fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + slideInVertically(),
            modifier = Modifier.padding(padding)
        ) {
            LoginContent(state = state, onIntent = viewModel::onIntent)
        }
    }
}

@Composable
private fun LoginContent(
    state: LoginState,
    onIntent: (LoginIntent) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val passwordFocusRequester = remember { FocusRequester() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LoginHeader()

        Spacer(modifier = Modifier.height(48.dp))

        LoginFields(
            state = state,
            onIntent = onIntent,
            passwordFocusRequester = passwordFocusRequester,
            onDone = {
                focusManager.clearFocus()
                onIntent(LoginIntent.SignInClicked)
            }
        )

        if (state.error != null) {
            Text(
                text = state.error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .align(Alignment.Start)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        LoginActions(
            isLoading = state.isLoading,
            onSignIn = {
                focusManager.clearFocus()
                onIntent(LoginIntent.SignInClicked)
            },
            onSignUp = { onIntent(LoginIntent.SignUpClicked) },
            onGoogleSignIn = { onIntent(LoginIntent.GoogleSignInClicked) }
        )
    }
}

@Preview(
    showBackground = true
)
@Composable
private fun LoginScreenPreview() {
    GigaFlowTheme {
        LoginContent(
            state = LoginState(
                email = "user@example.com",
                isLoading = false
            ),
            onIntent = {}
        )
    }
}

@Preview(
    showBackground = true, showSystemUi = false,
)
@Composable
private fun LoginScreenLoadingPreview() {
    GigaFlowTheme {
        LoginContent(
            state = LoginState(
                email = "user@example.com",
                isLoading = true
            ),
            onIntent = {}
        )
    }
}
