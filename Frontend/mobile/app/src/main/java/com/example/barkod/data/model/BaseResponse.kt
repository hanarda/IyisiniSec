package com.example.barkod.data.model

import com.google.gson.annotations.SerializedName

data class BaseResponse<T>(
    @SerializedName("data", alternate = ["Data"]) val data: T,
    @SerializedName("success", alternate = ["Success", "isSuccess"]) val success: Boolean,
    @SerializedName("message", alternate = ["Message"]) val message: String?
)
