package com.example.barkod.data.api

import com.example.barkod.data.model.ProductDetail
import com.example.barkod.data.model.ProductSummary
import retrofit2.http.GET
import retrofit2.http.Path

interface ProductApi {
    @GET("products/category/{categoryId}")
    suspend fun getProductsByCategory(@Path("categoryId") categoryId: String): List<ProductSummary>

    @GET("products/{id}/details")
    suspend fun getProductDetails(@Path("id") id: String): ProductDetail

    @GET("products/barcode/{barcode}")
    suspend fun getProductDetailsByBarcode(@Path("barcode") barcode: String): ProductDetail

    @retrofit2.http.POST("products/favorites")
    suspend fun getFavoriteProducts(@retrofit2.http.Body productIds: List<String>): List<com.example.barkod.data.model.FavoriteProductDetail>

    @retrofit2.http.Multipart
    @retrofit2.http.POST("products/admin")
    suspend fun createProduct(
        @retrofit2.http.Part("ProductName") productName: okhttp3.RequestBody,
        @retrofit2.http.Part("Barcode") barcode: okhttp3.RequestBody,
        @retrofit2.http.Part("Ingredients[Text]") ingredients: okhttp3.RequestBody,
        @retrofit2.http.Part images: List<okhttp3.MultipartBody.Part>
    ): retrofit2.Response<Unit>
}
