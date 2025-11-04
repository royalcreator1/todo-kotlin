package com.todo.app.data.keka

import com.todo.app.data.keka.models.KekaAuthResponse
import com.todo.app.data.keka.models.KekaGoalsResponse
import retrofit2.Response
import retrofit2.http.*

interface KekaApiService {
    
    @POST("auth/login")
    @FormUrlEncoded
    suspend fun login(
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("grant_type") grantType: String = "password"
    ): Response<KekaAuthResponse>
    
    @GET("goals")
    suspend fun getGoals(
        @Header("Authorization") token: String
    ): Response<KekaGoalsResponse>
    
    @GET("objectives")
    suspend fun getObjectives(
        @Header("Authorization") token: String
    ): Response<KekaGoalsResponse>
    
    @POST("auth/refresh")
    @FormUrlEncoded
    suspend fun refreshToken(
        @Field("refresh_token") refreshToken: String,
        @Field("grant_type") grantType: String = "refresh_token"
    ): Response<KekaAuthResponse>
}

