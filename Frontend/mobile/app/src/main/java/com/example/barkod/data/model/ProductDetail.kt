package com.example.barkod.data.model

data class ProductDetail(
    val id: String,
    val productName: String,
    val brandName: String?,
    val categoryName: String?,
    val categoryId: String?,
    val isFinal: Boolean,
    val imageUrls: List<String>?,
    val ingredients: List<Ingredient>?,
    val nutritionFacts: NutritionFacts?
)

data class Ingredient(
    val name: String,
    val percentage: Double?,
    val eCode: String?,
    val subIngredients: List<Ingredient>?
)

data class NutritionFacts(
    val servingSize: String?,
    val perPortion: String?,
    val calories: Double?,
    val fat: Double?,
    val saturatedFat: Double?,
    val transFat: Double?,
    val carbohydrate: Double?,
    val fibre: Double?,
    val sugars: Double?,
    val protein: Double?
)
