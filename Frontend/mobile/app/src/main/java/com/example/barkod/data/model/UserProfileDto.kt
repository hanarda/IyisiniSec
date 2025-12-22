package com.example.barkod.data.model

import com.google.gson.annotations.SerializedName

data class UserProfileDto(
    @SerializedName("id") val id: String,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("firstName") val firstName: String,
    @SerializedName("lastName") val lastName: String,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("dietaryPreferences") val dietaryPreferences: List<UserDietaryPreferenceDto>
)

data class UserDietaryPreferenceDto(
    @SerializedName("dietaryPreferenceId") val dietaryPreferenceId: String,
    @SerializedName("name") val name: String,
    @SerializedName("type") val type: Int // 0 for Disease, 1 for Preference
)
