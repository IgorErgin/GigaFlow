package com.github.igorergin.gigaflow.feature.auth.impl.data.repository

import com.github.igorergin.gigaflow.core.common.dispatchers.CoroutineDispatchers
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.tasks.await
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryImplTest {

    private val firebaseAuth: FirebaseAuth = mockk(relaxed = true)
    private val testDispatcher = UnconfinedTestDispatcher()

    // Исправление: Реализуем интерфейс CoroutineDispatchers через анонимный объект
    private val dispatchers = object : CoroutineDispatchers {
        override val main: CoroutineDispatcher = testDispatcher
        override val io: CoroutineDispatcher = testDispatcher
        override val default: CoroutineDispatcher = testDispatcher
    }

    private lateinit var repository: AuthRepositoryImpl

    @Before
    fun setup() {
        repository = AuthRepositoryImpl(firebaseAuth, dispatchers)
        // Мокаем await() для Firebase Tasks
        mockkStatic("kotlinx.coroutines.tasks.TasksKt")
    }

    @Test
    fun `signIn should return success when firebase succeeds`() = runTest {
        // Arrange
        val email = "test@mail.com"
        val password = "password"
        val mockUser: FirebaseUser = mockk {
            every { uid } returns "123"
            every { getEmail() } returns email
            every { displayName } returns "User"
            every { photoUrl } returns null
        }
        val mockAuthResult: AuthResult = mockk {
            every { user } returns mockUser
        }
        val mockTask: Task<AuthResult> = mockk()

        every { firebaseAuth.signInWithEmailAndPassword(email, password) } returns mockTask
        coEvery { mockTask.await() } returns mockAuthResult

        // Act
        val result = repository.signIn(email, password)

        // Assert
        assertTrue(result.isSuccess)
        assertEquals("123", result.getOrNull()?.id)
    }

    @Test
    fun `signOut should call firebase signOut`() = runTest {
        repository.signOut()
        io.mockk.verify { firebaseAuth.signOut() }
    }
}