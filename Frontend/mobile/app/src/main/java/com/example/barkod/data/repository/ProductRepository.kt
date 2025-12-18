package com.example.barkod.data.repository

import com.example.barkod.data.model.ProductDetail
import com.example.barkod.data.model.ProductSummary
import com.example.barkod.data.network.RetrofitClient

class ProductRepository {
    private val api = RetrofitClient.productApi

    suspend fun getProductsByCategory(categoryId: String): List<ProductSummary> {
        return api.getProductsByCategory(categoryId)
    }

    suspend fun getProductDetails(id: String): ProductDetail {
        return api.getProductDetails(id)
    }
}
