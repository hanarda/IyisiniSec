package com.example.barkod.data.model

import com.google.gson.annotations.SerializedName

data class CreateFavoriteProductDto(
    @SerializedName("userId") val userId: String,
    @SerializedName("productId") val productId: String?
)

data class FavoriteProductDto(
    @SerializedName("id") val id: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("productId") val productId: String,
    @SerializedName("createdAt") val createdAt: String
)

data class RemoveFavoriteResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String
)

data class AddFavoriteResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: FavoriteProductDto
)

data class FavoriteProductDetail(
    @SerializedName("id") val id: String,
    @SerializedName("productName") val productName: String,
    @SerializedName("categoryName") val categoryName: String,
    @SerializedName("brandName") val brandName: String,
    @SerializedName("primaryImageUrl") val primaryImageUrl: String?
)
