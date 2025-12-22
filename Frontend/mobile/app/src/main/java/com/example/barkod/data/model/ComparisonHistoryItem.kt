package com.example.barkod.data.model

import java.util.UUID

data class ComparisonHistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val products: List<Product>,
    val analysisResult: String? = null
)
