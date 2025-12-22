package com.example.barkod.data.repository

import com.example.barkod.data.api.PreferencesApi
import com.example.barkod.data.model.AddFavoriteResponse
import com.example.barkod.data.model.CreateFavoriteProductDto
import com.example.barkod.data.model.FavoriteProductDto
import com.example.barkod.data.model.RemoveFavoriteResponse
import com.example.barkod.data.network.RetrofitClient
import retrofit2.Response

class PreferencesRepository {
    private val api: PreferencesApi = RetrofitClient.preferencesApi

    suspend fun getUserFavorites(userId: String): List<String> {
        return api.getUserFavorites(userId)
    }

    suspend fun addFavorite(userId: String, productId: String?): Response<String> {
        val dto = CreateFavoriteProductDto(userId, productId)
        return api.addFavorite(dto)
    }

    suspend fun removeFavorite(userId: String, productId: String): Response<Unit> {
        return api.removeFavorite(userId, productId)
    }
}
