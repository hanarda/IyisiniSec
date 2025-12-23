package com.example.barkod.data.repository

import com.example.barkod.data.model.ProductDetail
import com.example.barkod.data.model.ProductSummary
import com.example.barkod.data.network.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.RequestBody.Companion.asRequestBody

class ProductRepository {
    private val api = RetrofitClient.productApi

    suspend fun getProductsByCategory(categoryId: String): List<ProductSummary> {
        return api.getProductsByCategory(categoryId)
    }

    suspend fun getProductDetails(id: String): ProductDetail {
        return api.getProductDetails(id)
    }

    suspend fun getProductByBarcode(barcode: String): ProductDetail {
        return api.getProductDetailsByBarcode(barcode)
    }

    suspend fun getFavoriteProducts(productIds: List<String>): List<com.example.barkod.data.model.FavoriteProductDetail> {
        return api.getFavoriteProducts(productIds)
    }

    private val analyzerApi = RetrofitClient.productAnalyzerApi

    suspend fun analyzeProduct(product: com.example.barkod.data.model.Product): com.example.barkod.data.api.AnalysisResponse {
        return analyzerApi.analyzeProduct(com.example.barkod.data.api.ProductAnalysisRequest(product))
    }

    suspend fun compareProducts(products: List<com.example.barkod.data.model.Product>): com.example.barkod.data.api.AnalysisResponse {
        return analyzerApi.compareProducts(com.example.barkod.data.api.ComparisonRequest(products))
    }

    suspend fun createProduct(
        productName: String,
        barcode: String,
        ingredients: String,
        imageFile: java.io.File?
    ): retrofit2.Response<Unit> {
        val textType = "text/plain".toMediaTypeOrNull()
        val nameBody = productName.toRequestBody(textType)
        val barcodeBody = barcode.toRequestBody(textType)
        val ingredientsBody = ingredients.toRequestBody(textType)

        val imageParts = if (imageFile != null) {
            val imageType = "image/*".toMediaTypeOrNull()
            val requestFile = imageFile.asRequestBody(imageType)
            val body = okhttp3.MultipartBody.Part.createFormData("Images", imageFile.name, requestFile)
            listOf(body)
        } else {
            emptyList()
        }

        return api.createProduct(nameBody, barcodeBody, ingredientsBody, imageParts)
    }
}
