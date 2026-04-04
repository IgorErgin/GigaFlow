package com.github.igorergin.gigaflow.core.network

import com.github.igorergin.gigaflow.core.network.models.TokenResponse
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.UUID


interface AuthApi {


    @FormUrlEncoded
    @POST("api/v2/oauth")
    suspend fun getAccessToken(
        @Header("Authorization") authKey: String,
        @Header("RqUID") rqUid: String = UUID.randomUUID().toString(),
        @Field("scope") scope: String = "GIGACHAT_API_PERS"
    ): TokenResponse
}