package com.github.igorergin.gigaflow.feature.chat.impl.presentation.chatlist

import app.cash.turbine.test
import com.github.igorergin.gigaflow.feature.chat.api.domain.model.ChatSession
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
class ChatListViewModelTest {

    private val repository: ChatRepository = mockk()
    private lateinit var viewModel: ChatListViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val chatsFlow = MutableStateFlow<List<ChatSession>>(emptyList())

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { repository.observeChats() } returns chatsFlow
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should load chats from repository`() = runTest {
        val mockChats = listOf(
            ChatSession("1", "Title 1", 1000L, "model"),
            ChatSession("2", "Title 2", 2000L, "model")
        )
        chatsFlow.value = mockChats

        viewModel = ChatListViewModel(repository)
        advanceUntilIdle()

        viewModel.state.test {
            val state = awaitItem()
            assertEquals(2, state.chats.size)
            assertEquals(false, state.isLoading)
        }
    }

    @Test
    fun `SearchQueryChanged should filter chats`() = runTest {
        val mockChats = listOf(
            ChatSession("1", "Android", 1000L, "model"),
            ChatSession("2", "Kotlin", 2000L, "model")
        )
        chatsFlow.value = mockChats

        viewModel = ChatListViewModel(repository)
        advanceUntilIdle()

        viewModel.onIntent(ChatListIntent.SearchQueryChanged("Andr"))
        advanceUntilIdle()

        viewModel.state.test {
            val state = awaitItem()
            assertEquals(1, state.chats.size)
            assertEquals("Android", state.chats[0].title)
        }
    }

    @Test
    fun `ChatClicked should send NavigateToChat effect`() = runTest {
        viewModel = ChatListViewModel(repository)

        viewModel.effect.test {
            viewModel.onIntent(ChatListIntent.ChatClicked("123"))
            val effect = awaitItem()
            assert(effect is ChatListEffect.NavigateToChat)
            assertEquals("123", (effect as ChatListEffect.NavigateToChat).chatId)
        }
    }
}