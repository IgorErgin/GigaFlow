package com.github.igorergin.gigaflow.feature.profile.impl.presentation

import app.cash.turbine.test
import com.github.igorergin.gigaflow.feature.profile.api.domain.model.UserProfile
import com.github.igorergin.gigaflow.feature.profile.api.domain.repository.ThemeRepository
import com.github.igorergin.gigaflow.feature.profile.impl.domain.usecase.GetUserProfileUseCase
import com.github.igorergin.gigaflow.feature.profile.impl.domain.usecase.LogoutUseCase
import com.github.igorergin.gigaflow.feature.profile.impl.domain.usecase.UpdateUserProfileUseCase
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
class ProfileViewModelTest {

    private val getUserProfileUseCase: GetUserProfileUseCase = mockk()
    private val updateUserProfileUseCase: UpdateUserProfileUseCase = mockk()
    private val themeRepository: ThemeRepository = mockk()
    private val logoutUseCase: LogoutUseCase = mockk()

    private lateinit var viewModel: ProfileViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val themeFlow = MutableStateFlow(false)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        // Default mocks
        every { themeRepository.isDarkTheme } returns themeFlow
        coEvery { getUserProfileUseCase() } returns Result.success(
            UserProfile("1", "Test", "test@mail.com", "", null, 100)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `init should load user profile and observe theme`() = runTest {
        viewModel = ProfileViewModel(getUserProfileUseCase, updateUserProfileUseCase, themeRepository, logoutUseCase)

        // Обработка начальных стейтов в init
        advanceUntilIdle()

        viewModel.state.test {
            val state = awaitItem()
            assertEquals("Test", state.name)
            assertEquals(100, state.tokensCount)
            assertEquals(false, state.isDarkTheme)
        }
    }

    @Test
    fun `ThemeToggleClicked should call repository toggle`() = runTest {
        coEvery { themeRepository.toggleTheme() } just Runs
        viewModel = ProfileViewModel(getUserProfileUseCase, updateUserProfileUseCase, themeRepository, logoutUseCase)

        viewModel.onIntent(ProfileIntent.ThemeToggleClicked)
        advanceUntilIdle()

        coVerify { themeRepository.toggleTheme() }
    }

    @Test
    fun `LogoutClicked should logout and send NavigateToAuth effect`() = runTest {
        coEvery { logoutUseCase() } returns Result.success(Unit)
        viewModel = ProfileViewModel(getUserProfileUseCase, updateUserProfileUseCase, themeRepository, logoutUseCase)

        viewModel.effect.test {
            viewModel.onIntent(ProfileIntent.LogoutClicked)
            assertEquals(ProfileEffect.NavigateToAuth, awaitItem())
        }
    }

    @Test
    fun `SaveClicked should update state to loading and then success`() = runTest {
        val updatedProfile = UserProfile("1", "New Name", "test@mail.com", "", "new_url", 100)
        coEvery { updateUserProfileUseCase(any(), any()) } returns Result.success(updatedProfile)

        viewModel = ProfileViewModel(getUserProfileUseCase, updateUserProfileUseCase, themeRepository, logoutUseCase)
        advanceUntilIdle()

        viewModel.onIntent(ProfileIntent.NameChanged("New Name"))
        viewModel.onIntent(ProfileIntent.SaveClicked)

        viewModel.state.test {
            val state = awaitItem()
            assertEquals(false, state.isEditing)
            assertEquals("new_url", state.photoUrl)
        }
    }
}