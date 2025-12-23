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


data class RegisterDto(
    val UserName: String,
    val FirstName: String,
    val LastName: String,
    val Email: String,
    val Password: String
)

data class LoginDto(
    val Username: String,
    val Password: String
)

data class BaseResponse(
    val success: Boolean,
    val message: String
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val data: TokenResponseData?
)

data class TokenResponseData(
    val access_token: String,
    val refresh_token: String,
    val expires_in: Int,
    val refresh_expires_in: Int,
    val token_type: String
)

interface AuthApi {
    @POST("api/auth/SyncGoogleUser")
    suspend fun syncGoogleUser(
        @Header("Authorization") token: String,
        @Body dto: SyncUserDto
    ): Response<SyncResponse>

    @POST("api/auth/Register")
    suspend fun register(@Body dto: RegisterDto): Response<BaseResponse>

    @POST("api/auth/LoginMobile")
    suspend fun login(@Body dto: LoginDto): Response<LoginResponse>
}
