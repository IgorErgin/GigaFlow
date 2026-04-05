package com.github.igorergin.gigaflow.core.network.interceptors

import android.util.Log
import com.github.igorergin.gigaflow.core.network.AuthApi
import com.github.igorergin.gigaflow.core.network.BuildConfig
import com.github.igorergin.gigaflow.core.network.token.GigaChatTokenManager
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Interceptor
import okhttp3.Response
import java.util.UUID
import javax.inject.Inject
import javax.inject.Provider


class GigaChatAuthInterceptor @Inject constructor(
    private val tokenManager: GigaChatTokenManager,
    private val authApiProvider: Provider<AuthApi>
) : Interceptor {

    val authToken = BuildConfig.AUTH_TOKEN


    private val authKey =
        "Basic $authToken"

    private val mutex = Mutex()

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        if (originalRequest.header("Authorization") != null) {
            return chain.proceed(originalRequest)
        }

        val token = runBlocking {
            var currentToken = tokenManager.getValidToken()

            if (currentToken == null) {
                mutex.withLock {
                    currentToken = tokenManager.getValidToken()
                    if (currentToken == null) {
                        try {
                            Log.d("GIGACHAT_AUTH", "Запрашиваем новый токен в сети...")
                            val rqUid = UUID.randomUUID().toString()
                            val response = authApiProvider.get().getAccessToken(authKey, rqUid)
                            tokenManager.saveToken(response.accessToken, response.expiresAt)
                            currentToken = response.accessToken
                            Log.d("GIGACHAT_AUTH", "Токен успешно получен и сохранен!")
                        } catch (e: Exception) {
                            Log.e("GIGACHAT_AUTH", "Ошибка при получении токена: ${e.message}", e)
                        }
                    }
                }
            }
            currentToken
        }

        return if (token != null) {
            val authenticatedRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")
                .build()
            chain.proceed(authenticatedRequest)
        } else {
            Log.e("GIGACHAT_AUTH", "Критическая ошибка: запрос отправлен без токена")
            chain.proceed(originalRequest)
        }
    }
}