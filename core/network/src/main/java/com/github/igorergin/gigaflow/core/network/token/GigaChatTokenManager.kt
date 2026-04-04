package com.github.igorergin.gigaflow.core.network.token

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.github.igorergin.gigaflow.core.network.models.TokenResponse
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GigaChatTokenManager @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val json: Json
) {
    private companion object {
        val KEY_TOKEN_DATA = stringPreferencesKey("gigachat_token_data")
    }


    suspend fun saveToken(tokenResponse: TokenResponse) {
        dataStore.edit { prefs ->
            prefs[KEY_TOKEN_DATA] = json.encodeToString(tokenResponse)
        }
    }


    suspend fun getValidToken(): String? {
        val prefs = dataStore.data.first()
        val jsonData = prefs[KEY_TOKEN_DATA] ?: return null

        return try {
            val tokenResponse = json.decodeFromString<TokenResponse>(jsonData)
            if (System.currentTimeMillis() < (tokenResponse.expiresAt - 10000)) {
                tokenResponse.accessToken
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }


    suspend fun saveToken(token: String, expiresAt: Long) {
        saveToken(TokenResponse(token, expiresAt))
    }


    suspend fun clearToken() {
        dataStore.edit { it.remove(KEY_TOKEN_DATA) }
    }
}