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
}
