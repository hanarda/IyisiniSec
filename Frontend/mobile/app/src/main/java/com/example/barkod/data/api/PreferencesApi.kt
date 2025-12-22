package com.example.barkod.data.api

import com.example.barkod.data.model.AddFavoriteResponse
import com.example.barkod.data.model.BaseResponse
import com.example.barkod.data.model.CreateFavoriteProductDto
import com.example.barkod.data.model.DietaryPreference
import com.example.barkod.data.model.FavoriteProductDto
import com.example.barkod.data.model.RemoveFavoriteResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface PreferencesApi {
    @GET("api/Preferences/favorites/{userId}")
    suspend fun getUserFavorites(@Path("userId") userId: String): List<String>

    @GET("api/preferences/dietary")
    suspend fun getDietaryPreferences(): List<DietaryPreference>

    @POST("api/Preferences/favorites")
    suspend fun addFavorite(@Body dto: CreateFavoriteProductDto): Response<String>

    @DELETE("api/Preferences/favorites/{userId}/{productId}")
    suspend fun removeFavorite(
        @Path("userId") userId: String,
        @Path("productId") productId: String
    ): Response<Unit>
}
