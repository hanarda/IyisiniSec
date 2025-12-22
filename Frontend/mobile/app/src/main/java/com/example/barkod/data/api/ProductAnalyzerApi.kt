package com.example.barkod.data.api

import com.example.barkod.data.model.Product
import retrofit2.http.Body
import retrofit2.http.POST

data class AnalysisResponse(
    val result: String
)

data class ProductAnalysisRequest(
    val product: Product
)

data class ComparisonRequest(
    val products: List<Product>
)

interface ProductAnalyzerApi {
    @POST("/api/analyze/product")
    suspend fun analyzeProduct(@Body request: ProductAnalysisRequest): AnalysisResponse

    @POST("/api/analyze/compare")
    suspend fun compareProducts(@Body request: ComparisonRequest): AnalysisResponse
}
