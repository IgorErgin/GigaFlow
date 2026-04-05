package com.github.igorergin.gigaflow.feature.auth.impl.presentation.login

import app.cash.turbine.test
import com.github.igorergin.gigaflow.feature.auth.impl.domain.usecase.ObserveAuthStateUseCase
import com.github.igorergin.gigaflow.feature.auth.impl.domain.usecase.SignInUseCase
import com.github.igorergin.gigaflow.feature.auth.impl.domain.usecase.SignInWithGoogleUseCase
import com.github.igorergin.gigaflow.feature.auth.impl.domain.usecase.SignUpUseCase
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val signInUseCase: SignInUseCase = mockk()
    private val signUpUseCase: SignUpUseCase = mockk()
    private val observeAuthStateUseCase: ObserveAuthStateUseCase = mockk()
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase = mockk()

    private lateinit var viewModel: LoginViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        // Больше не нужно мокать статические поля Android Patterns,
        // так как ViewModel использует стандартный Kotlin Regex.

        every { observeAuthStateUseCase() } returns flowOf(null)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `EmailChanged intent should update state`() = runTest {
        viewModel = LoginViewModel(signInUseCase, signUpUseCase, observeAuthStateUseCase, signInWithGoogleUseCase)

        viewModel.onIntent(LoginIntent.EmailChanged("new@mail.com"))

        assertEquals("new@mail.com", viewModel.state.value.email)
    }

    @Test
    fun `SignIn with invalid email should set error`() = runTest {
        viewModel = LoginViewModel(signInUseCase, signUpUseCase, observeAuthStateUseCase, signInWithGoogleUseCase)

        viewModel.onIntent(LoginIntent.EmailChanged("invalid-email"))
        viewModel.onIntent(LoginIntent.SignInClicked)

        assertEquals("Некорректный формат E-mail", viewModel.state.value.error)
    }

    @Test
    fun `GoogleSignInClicked should launch Google Sign In effect`() = runTest {
        viewModel = LoginViewModel(signInUseCase, signUpUseCase, observeAuthStateUseCase, signInWithGoogleUseCase)

        viewModel.effect.test {
            viewModel.onIntent(LoginIntent.GoogleSignInClicked)
            assertEquals(LoginEffect.LaunchGoogleSignIn, awaitItem())
        }
    }

    @Test
    fun `OnGoogleTokenReceived should trigger loading and usecase`() = runTest {
        coEvery { signInWithGoogleUseCase(any()) } returns Result.success(mockk())
        viewModel = LoginViewModel(signInUseCase, signUpUseCase, observeAuthStateUseCase, signInWithGoogleUseCase)

        viewModel.onIntent(LoginIntent.OnGoogleTokenReceived("token_123"))

        // Проверяем начальное состояние загрузки
        assertEquals(true, viewModel.state.value.isLoading)

        advanceUntilIdle()
        coVerify { signInWithGoogleUseCase("token_123") }
    }
}