package com.example.barkod.data

import android.content.Context
import android.content.SharedPreferences

class PreferenceManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_preferences", Context.MODE_PRIVATE)

    fun saveSelectedPreferences(ids: Set<String>) {
        prefs.edit().putStringSet("selected_dietary_ids", ids).apply()
    }

    fun getSelectedPreferences(): Set<String> {
        return prefs.getStringSet("selected_dietary_ids", emptySet()) ?: emptySet()
    }
    
    fun clearPreferences() {
        prefs.edit().remove("selected_dietary_ids").apply()
    }

    fun saveCodeVerifier(verifier: String) {
        prefs.edit().putString("pkce_code_verifier", verifier).apply()
    }

    fun getCodeVerifier(): String? {
        return prefs.getString("pkce_code_verifier", null)
    }

    fun saveUserId(userId: String) {
        prefs.edit().putString("auth_user_id", userId).apply()
    }

    fun getUserId(): String? {
        return prefs.getString("auth_user_id", null)
    }
}
