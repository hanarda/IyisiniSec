package com.example.barkod.data.repository

import com.example.barkod.data.api.CategoryApi
import com.example.barkod.data.model.Category
import com.example.barkod.data.model.ParentCategories
import com.example.barkod.data.network.RetrofitClient

class CategoryRepository {
    private val api: CategoryApi = RetrofitClient.categoryApi

    suspend fun getCategories(): List<ParentCategories> {
        return api.getCategories()
    }

    suspend fun getChildCategories(parentId: String): List<Category> {
        return api.getChildCategories(parentId)
    }
}
