package com.github.igorergin.gigaflow.feature.profile.impl.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.igorergin.gigaflow.core.ui.GigaFlowTheme
import com.github.igorergin.gigaflow.feature.profile.impl.R
import com.github.igorergin.gigaflow.feature.profile.impl.presentation.components.ProfileActions
import com.github.igorergin.gigaflow.feature.profile.impl.presentation.components.ProfileFields
import com.github.igorergin.gigaflow.feature.profile.impl.presentation.components.ProfileHeader
import com.github.igorergin.gigaflow.feature.profile.impl.presentation.components.TokensCard

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateToAuth: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ProfileEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
                is ProfileEffect.NavigateToAuth -> onNavigateToAuth()
            }
        }
    }

    ProfileContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileContent(
    state: ProfileState,
    snackbarHostState: SnackbarHostState,
    onIntent: (ProfileIntent) -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile_title), fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { onIntent(ProfileIntent.ThemeToggleClicked) }) {
                        Icon(
                            imageVector = if (state.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = stringResource(R.string.profile_change_theme_content_description)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileHeader(state = state, onIntent = onIntent)

            Spacer(modifier = Modifier.height(32.dp))

            ProfileFields(state = state, onIntent = onIntent)

            Spacer(modifier = Modifier.height(32.dp))

            TokensCard(tokensCount = state.tokensCount)

            Spacer(modifier = Modifier.weight(1f))

            ProfileActions(state = state, onIntent = onIntent)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    GigaFlowTheme {
        ProfileContent(
            state = ProfileState(
                name = "Игорь Ергин",
                email = "user@mail.ru",
                tokensCount = 50000,
                isEditing = false
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenEditingPreview() {
    GigaFlowTheme {
        ProfileContent(
            state = ProfileState(
                name = "Игорь Ергин",
                email = "user@mail.ru",
                tokensCount = 50000,
                isEditing = true
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {}
        )
    }
}
