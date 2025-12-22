package com.example.barkod.data.api

import com.example.barkod.data.model.BaseResponse
import com.example.barkod.data.model.UserProfileDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

interface UserApi {
    @GET("api/users/profile/{userid}")
    suspend fun getProfile(
        @Header("Authorization") token: String,
        @Path("userid") userId: String
    ): Response<BaseResponse<UserProfileDto>>
}
