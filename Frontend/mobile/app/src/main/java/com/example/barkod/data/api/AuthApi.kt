package com.example.barkod.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class SyncUserDto(
    val DietaryPreferenceIds: List<String>?
)

data class SyncResponse(
    val success: Boolean,
    val message: String
)

interface AuthApi {
    @POST("api/auth/SyncGoogleUser")
    suspend fun syncGoogleUser(
        @Header("Authorization") token: String,
        @Body dto: SyncUserDto
    ): Response<SyncResponse>
}
