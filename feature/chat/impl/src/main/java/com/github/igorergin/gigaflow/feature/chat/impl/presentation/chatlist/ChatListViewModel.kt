package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist

import androidx.lifecycle.viewModelScope
import com.github.igorergin.gigaflow.core.mvi.BaseViewModel
import com.github.igorergin.gigaflow.feature.chat.api.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : BaseViewModel<ChatListState, ChatListIntent, ChatListEffect>(ChatListState()) {

    private val searchQueryFlow = MutableStateFlow("")

    init {
        observeChatsWithFilter()
    }

    override fun onIntent(intent: ChatListIntent) {
        when (intent) {
            is ChatListIntent.SearchQueryChanged -> {
                updateState { copy(searchQuery = intent.query) }
                searchQueryFlow.value = intent.query
            }
            is ChatListIntent.ChatClicked -> {
                sendEffect(ChatListEffect.NavigateToChat(intent.chatId))
            }
            is ChatListIntent.CreateNewChatClicked -> {

                val newChatId = UUID.randomUUID().toString()
                sendEffect(ChatListEffect.NavigateToChat(newChatId))
            }
            is ChatListIntent.DeleteChatClicked -> {
                viewModelScope.launch {
                    chatRepository.deleteChat(intent.chatId)
                }
            }
        }
    }

    private fun observeChatsWithFilter() {
        combine(
            chatRepository.observeChats(),
            searchQueryFlow
        ) { chats, query ->
            if (query.isBlank()) {
                chats
            } else {
                chats.filter { it.title.contains(query, ignoreCase = true) }
            }
        }.onEach { filteredChats ->
            updateState { copy(chats = filteredChats, isLoading = false) }
        }.launchIn(viewModelScope)
    }
}