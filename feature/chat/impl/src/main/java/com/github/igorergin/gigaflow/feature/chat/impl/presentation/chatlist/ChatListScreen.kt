package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.igorergin.gigaflow.core.ui.GigaFlowTheme
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatSession
import com.github.igorergin.gigaflow.feature.chat.impl.R
import com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist.components.ChatList
import com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist.components.EmptyChatListPlaceholder

@Composable
fun ChatListScreen(
    viewModel: ChatListViewModel,
    onNavigateToChat: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ChatListEffect.NavigateToChat -> onNavigateToChat(effect.chatId)
            }
        }
    }

    ChatListContent(
        state = state,
        onIntent = viewModel::onIntent
    )
}


@Composable
private fun ChatListContent(
    state: ChatListState,
    onIntent: (ChatListIntent) -> Unit
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onIntent(ChatListIntent.CreateNewChatClicked) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.chat_list_new_chat_content_description)
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                state.chats.isEmpty() -> {
                    EmptyChatListPlaceholder()
                }
                else -> {
                    ChatList(
                        chats = state.chats,
                        onChatClick = { id -> onIntent(ChatListIntent.ChatClicked(id)) },
                        onDeleteClick = { id -> onIntent(ChatListIntent.DeleteChatClicked(id)) }
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true, name = "Загрузка")
@Composable
private fun ChatListLoadingPreview() {
    GigaFlowTheme {
        ChatListContent(
            state = ChatListState(isLoading = true),
            onIntent = {}
        )
    }
}

@Preview(showBackground = true, name = "Пустой список")
@Composable
private fun ChatListEmptyPreview() {
    GigaFlowTheme {
        ChatListContent(
            state = ChatListState(isLoading = false, chats = emptyList()),
            onIntent = {}
        )
    }
}

@Preview(showBackground = true, name = "Список чатов")
@Composable
private fun ChatListPopulatedPreview() {
    GigaFlowTheme {
        ChatListContent(
            state = ChatListState(
                isLoading = false,
                chats = listOf(
                    ChatSession("1", "Как написать Unit-тест?", System.currentTimeMillis(), "GigaChat"),
                    ChatSession("2", "Рецепт блинов", System.currentTimeMillis() - 100000, "GigaChat"),
                    ChatSession("3", "Планы на отпуск", System.currentTimeMillis() - 500000, "GigaChat")
                )
            ),
            onIntent = {}
        )
    }
}
