package com.github.igorergin.gigaflow.feature.chat.impl.data.remote

import com.github.igorergin.gigaflow.feature.chat.impl.data.remote.model.GigaChatRequest
import com.github.igorergin.gigaflow.feature.chat.impl.data.remote.model.GigaChatResponse
import com.github.igorergin.gigaflow.feature.chat.impl.data.remote.model.ModelsResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST


interface GigaChatService {

    /**
     * Получение списка доступных моделей.
     */
    @GET("api/v1/models")
    suspend fun getModels(): ModelsResponseDto

    /**
     * Отправка запроса на генерацию ответа.
     */
    @POST("api/v1/chat/completions")
    suspend fun completions(
        @Header("X-Request-ID") requestId: String,
        @Body request: GigaChatRequest
    ): GigaChatResponse
}