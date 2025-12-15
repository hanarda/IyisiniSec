package com.example.barkod.data.api

import com.example.barkod.data.model.Category
import com.example.barkod.data.model.ParentCategories
import retrofit2.http.GET
import retrofit2.http.Path

interface CategoryApi {
    @GET("categories/allparents")
    suspend fun getCategories(): List<ParentCategories>

    @GET("categories/{parentId}/children")
    suspend fun getChildCategories(@Path("parentId") parentId: String): List<Category>
}
