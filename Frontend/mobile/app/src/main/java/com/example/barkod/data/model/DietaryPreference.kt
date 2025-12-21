package com.example.barkod.data.model

import com.google.gson.annotations.SerializedName

data class DietaryPreference(
    @SerializedName("id", alternate = ["Id"]) val id: String,
    @SerializedName("name", alternate = ["Name"]) val name: String,
    @SerializedName("description", alternate = ["Description"]) val description: String?,
    @SerializedName("type", alternate = ["Type", "dietaryPreferenceType", "DietaryPreferenceType"]) val type: Int // 0 for Disease, 1 for Dietary Preference
)
