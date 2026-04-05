package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import coil.ImageLoader
import com.github.igorergin.gigaflow.core.mvi.BaseViewModel
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatError
import com.github.igorergin.gigaflow.feature.chat.api.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    val imageLoader: ImageLoader,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<ChatState, ChatIntent, ChatEffect>(ChatState()) {

    private val chatId: String = checkNotNull(savedStateHandle["chatId"])

    init {
        observeMessages()
    }

    override fun onIntent(intent: ChatIntent) {
        when (intent) {
            is ChatIntent.InputTextChanged -> updateState { copy(inputText = intent.text) }
            is ChatIntent.SendMessageClicked -> sendMessage()
            is ChatIntent.ClearHistoryClicked -> clearHistory()
            is ChatIntent.ErrorDismissed -> updateState { copy(error = null) }
            is ChatIntent.ModelMenuExpandedChanged -> updateState { copy(isModelMenuExpanded = intent.isExpanded) }
            is ChatIntent.ModelSelected -> updateState { copy(selectedModel = intent.model) }
        }
    }

    private fun observeMessages() {
        chatRepository.observeMessages(chatId)
            .onEach { messageList ->
                val shouldScroll = messageList.size > currentState.messages.size

                updateState { copy(messages = messageList) }

                if (shouldScroll) {
                    sendEffect(ChatEffect.ScrollToBottom)
                }
            }
            .launchIn(viewModelScope)
    }

    private fun sendMessage() {
        val text = currentState.inputText.trim()
        if (text.isBlank() || currentState.isLoading) return

        updateState {
            copy(
                inputText = "",
                isLoading = true,
                error = null
            )
        }

        viewModelScope.launch {
            chatRepository.sendMessage(chatId, text)
                .onSuccess {
                    updateState { copy(isLoading = false) }
                }
                .onFailure { exception ->
                    val chatError = when (exception) {
                        is IOException -> ChatError.NetworkError
                        else -> ChatError.Unknown(exception.localizedMessage ?: "Unknown Error")
                    }

                    updateState { copy(isLoading = false, error = chatError) }
                    sendEffect(ChatEffect.ShowError(chatError))
                }
        }
    }

    private fun clearHistory() {
        viewModelScope.launch {
            chatRepository.deleteChat(chatId)
            sendEffect(ChatEffect.ScrollToBottom)
        }
    }
}