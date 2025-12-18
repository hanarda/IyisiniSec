package com.example.barkod.data.model

data class ProductSummary(
    val id: String,
    val productName: String,
    val price: Double?,
    val brandName: String?,
    val primaryImageUrl: String?
)
