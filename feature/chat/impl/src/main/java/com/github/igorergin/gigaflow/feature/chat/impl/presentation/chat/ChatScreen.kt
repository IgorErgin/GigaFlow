package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.ImageLoader
import com.github.igorergin.gigaflow.core.ui.GigaFlowTheme
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatError
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatMessage
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.MessageRole
import com.github.igorergin.gigaflow.feature.chat.impl.R
import com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat.components.ChatInputArea
import com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat.components.EmptyChatPlaceholder
import com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat.components.MessageBubble
import com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat.components.TypingIndicator

@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val context = LocalContext.current

    val getErrorMessage: (ChatError) -> String = { error ->
        when (error) {
            is ChatError.NetworkError -> context.getString(R.string.chat_error_network)
            is ChatError.TokenExpired -> context.getString(R.string.chat_error_token_expired)
            is ChatError.Unknown -> error.message ?: ""
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ChatEffect.ShowError -> {
                    snackbarHostState.showSnackbar(getErrorMessage(effect.error))
                }

                is ChatEffect.ScrollToBottom -> {
                    if (state.messages.isNotEmpty()) {
                        listState.animateScrollToItem(state.messages.size - 1)
                    }
                }
            }
        }
    }

    ChatContent(
        state = state,
        listState = listState,
        snackbarHostState = snackbarHostState,
        imageLoader = viewModel.imageLoader,
        onIntent = viewModel::onIntent,
        onBackClick = onBackClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatContent(
    state: ChatState,
    listState: LazyListState,
    snackbarHostState: SnackbarHostState,
    imageLoader: ImageLoader,
    onIntent: (ChatIntent) -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.chat_back_content_description)
                        )
                    }
                },
                title = {
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onIntent(ChatIntent.ModelMenuExpandedChanged(true)) }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.chat_title),
                                    fontWeight = FontWeight.Bold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = state.selectedModel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = stringResource(R.string.chat_select_model_content_description),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = state.isModelMenuExpanded,
                            onDismissRequest = { onIntent(ChatIntent.ModelMenuExpandedChanged(false)) }
                        ) {
                            state.availableModels.forEach { model ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = model,
                                            fontWeight = if (model == state.selectedModel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (model == state.selectedModel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = { onIntent(ChatIntent.ModelSelected(model)) }
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { onIntent(ChatIntent.ClearHistoryClicked) }) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = stringResource(R.string.chat_clear_history_content_description),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.messages.isEmpty() && !state.isLoading) {
                    item { EmptyChatPlaceholder() }
                }

                items(state.messages, key = { it.id }) { message ->
                    MessageBubble(message = message, imageLoader = imageLoader)
                }

                if (state.isLoading) {
                    item { TypingIndicator() }
                }
            }

            ChatInputArea(
                inputText = state.inputText,
                isLoading = state.isLoading,
                onTextChanged = { onIntent(ChatIntent.InputTextChanged(it)) },
                onSendClicked = { onIntent(ChatIntent.SendMessageClicked) }
            )
        }
    }
}

@Preview(showBackground = true, name = "Пустой чат")
@Composable
private fun ChatEmptyPreview() {
    GigaFlowTheme {
        ChatContent(
            state = ChatState(),
            listState = rememberLazyListState(),
            snackbarHostState = remember { SnackbarHostState() },
            imageLoader = ImageLoader.Builder(LocalContext.current).build(),
            onIntent = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Диалог")
@Composable
private fun ChatConversationPreview() {
    GigaFlowTheme {
        ChatContent(
            state = ChatState(
                messages = listOf(
                    ChatMessage("1", MessageRole.USER, "Привет! Расскажи о себе."),
                    ChatMessage("2", MessageRole.ASSISTANT, "Я GigaFlow — твой умный помощник на базе GigaChat. Я могу отвечать на вопросы и генерировать изображения!"),
                    ChatMessage("3", MessageRole.USER, "Круто, а что ты умеешь еще?"),
                )
            ),
            listState = rememberLazyListState(),
            snackbarHostState = remember { SnackbarHostState() },
            imageLoader = ImageLoader.Builder(LocalContext.current).build(),
            onIntent = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Загрузка ответа")
@Composable
private fun ChatLoadingPreview() {
    GigaFlowTheme {
        ChatContent(
            state = ChatState(
                messages = listOf(
                    ChatMessage("1", MessageRole.USER, "Нарисуй кота в космосе"),
                ),
                isLoading = true
            ),
            listState = rememberLazyListState(),
            snackbarHostState = remember { SnackbarHostState() },
            imageLoader = ImageLoader.Builder(LocalContext.current).build(),
            onIntent = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Сообщение с картинкой")
@Composable
private fun ChatImageMessagePreview() {
    GigaFlowTheme {
        ChatContent(
            state = ChatState(
                messages = listOf(
                    ChatMessage("1", MessageRole.USER, "Нарисуй кота"),
                    ChatMessage("2", MessageRole.ASSISTANT, "Вот ваш кот: <img src=\"test_id\">"),
                )
            ),
            listState = rememberLazyListState(),
            snackbarHostState = remember { SnackbarHostState() },
            imageLoader = ImageLoader.Builder(LocalContext.current).build(),
            onIntent = {},
            onBackClick = {}
        )
    }
}
