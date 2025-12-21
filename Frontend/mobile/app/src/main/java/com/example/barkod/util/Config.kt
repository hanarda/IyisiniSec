package com.example.barkod.util

object Config {
    const val API_GATEWAY_URL = "http://localhost:5241/" // For Android Emulator to access localhost
    
    const val KEYCLOAK_HOST = "http://localhost:8080"
    const val KEYCLOAK_REALM = "iyisinisec-auth"
    const val KEYCLOAK_CLIENT_ID = "iyisinisec-mobile-app"
    const val KEYCLOAK_REDIRECT_URI = "iyisinisec://callback"

    fun getKeycloakAuthUrl(): String {
        return "$KEYCLOAK_HOST/realms/$KEYCLOAK_REALM/protocol/openid-connect/auth?" +
                "client_id=$KEYCLOAK_CLIENT_ID&" +
                "response_type=code&" +
                "scope=openid profile email&" +
                "redirect_uri=$KEYCLOAK_REDIRECT_URI&" +
                "kc_idp_hint=google"
    }
}
