package com.example.barkod.data.model

data class Category(
    val id: String, // Can be number or string in TS, usually String in JSON if ID
    val categoryName: String,
    val parentId: String? = null
)
