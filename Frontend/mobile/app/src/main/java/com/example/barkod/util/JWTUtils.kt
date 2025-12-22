package com.example.barkod.util

import android.util.Base64
import org.json.JSONObject

object JWTUtils {
    fun getUserIdFromToken(token: String): String? {
        return try {
            val parts = token.split(".")
            if (parts.size < 2) return null
            
            val payload = String(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING))
            val jsonObject = JSONObject(payload)
            jsonObject.optString("sub", null)
        } catch (e: Exception) {
            android.util.Log.e("JWTUtils", "Error decoding token", e)
            null
        }
    }
}
