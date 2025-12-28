package com.example.barkod.data.model

data class Product(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String? = null,
    val imageRes: Int? = null, // Using Int for drawable resource for now, can be String for URL
    val category: String,
    val categoryId: String,
    val nutritionFacts: Map<String, String>,
    val ingredients: String
)
