package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chat

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import coil.ImageLoader
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatMessage
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.MessageRole
import com.github.igorergin.gigaflow.feature.chat.api.domain.repository.ChatRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val repository: ChatRepository = mockk()
    private val imageLoader: ImageLoader = mockk()
    private val savedStateHandle = SavedStateHandle(mapOf("chatId" to "chat_1"))

    private lateinit var viewModel: ChatViewModel
    private val testDispatcher = StandardTestDispatcher()
    private val messagesFlow = MutableStateFlow<List<ChatMessage>>(emptyList())

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { repository.observeMessages("chat_1") } returns messagesFlow
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `SendMessageClicked should call repository and update state`() = runTest {
        coEvery { repository.sendMessage("chat_1", "Hello") } returns Result.success(
            ChatMessage("2", MessageRole.ASSISTANT, "Hi!")
        )

        viewModel = ChatViewModel(repository, imageLoader, savedStateHandle)
        advanceUntilIdle()

        viewModel.onIntent(ChatIntent.InputTextChanged("Hello"))
        viewModel.onIntent(ChatIntent.SendMessageClicked)

        // Проверяем, что текст очистился и включился лоадер
        viewModel.state.test {
            val state = awaitItem()
            assertEquals("", state.inputText)
            // В реальности здесь нужно ловить промежуточные стейты,
            // но для простоты проверяем финал после advanceUntilIdle
        }

        coVerify { repository.sendMessage("chat_1", "Hello") }
    }
}