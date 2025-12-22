package com.example.barkod.data.repository

import com.example.barkod.data.api.UserApi
import com.example.barkod.data.model.BaseResponse
import com.example.barkod.data.model.UserProfileDto
import retrofit2.Response

class UserRepository(private val userApi: UserApi) {
    suspend fun getProfile(token: String, userId: String): Response<BaseResponse<UserProfileDto>> {
        return userApi.getProfile("Bearer $token", userId)
    }
}
