package com.github.igorergin.gigaflow.feature.auth.api.domain.repository

import com.github.igorergin.gigaflow.feature.auth.api.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

/**
 * Интерфейс репозитория авторизации.
 */
interface AuthRepository {
    /**
     * Поток состояния авторизации (null если пользователь не вошел).
     */
    val authState: Flow<AuthUser?>

    /**
     * Вход по Email и паролю.
     */
    suspend fun signIn(email: String, password: String): Result<AuthUser>

    /**
     * Регистрация нового пользователя.
     */
    suspend fun signUp(email: String, password: String): Result<AuthUser>

    /**
     * Вход через Google с использованием ID токена.
     */
    suspend fun signInWithGoogle(idToken: String): Result<AuthUser>

    /**
     * Выход из системы.
     */
    suspend fun signOut()
}