package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatSession

@Composable
fun ChatList(
    chats: List<ChatSession>,
    onChatClick: (String) -> Unit,
    onDeleteClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(chats, key = { it.id }) { chat ->
            ChatSessionItem(
                chat = chat,
                onClick = { onChatClick(chat.id) },
                onDeleteClick = { onDeleteClick(chat.id) }
            )
        }
    }
}