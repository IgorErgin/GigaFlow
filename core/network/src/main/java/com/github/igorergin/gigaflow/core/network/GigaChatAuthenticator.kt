package com.github.igorergin.gigaflow.core.network

import com.github.igorergin.gigaflow.core.network.models.TokenResponse
import com.github.igorergin.gigaflow.core.network.token.GigaChatTokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton


@Singleton
class GigaChatAuthenticator @Inject constructor(
    private val authApiProvider: Provider<AuthApi>,
    private val tokenManager: GigaChatTokenManager
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.countPriorResponses() >= 2) return null

        return runBlocking {
            val newTokenResponse: TokenResponse? = try {
                val authKey = "Basic YOUR_BASE64_KEY_HERE"

                authApiProvider.get().getAccessToken(authKey = authKey)
            } catch (e: Exception) {
                null
            }

            if (newTokenResponse != null) {
                tokenManager.saveToken(
                    token = newTokenResponse.accessToken,
                    expiresAt = newTokenResponse.expiresAt
                )

                response.request.newBuilder()
                    .header("Authorization", "Bearer ${newTokenResponse.accessToken}")
                    .build()
            } else {
                null
            }
        }
    }

    private fun Response.countPriorResponses(): Int {
        var result = 0
        var prior = priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}