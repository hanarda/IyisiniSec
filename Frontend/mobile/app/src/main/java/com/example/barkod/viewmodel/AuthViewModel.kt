package com.example.barkod.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkod.data.PreferenceManager
import com.example.barkod.data.api.SyncUserDto
import com.example.barkod.data.network.RetrofitClient
import com.example.barkod.util.Config
import com.example.barkod.util.PKCEUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val preferenceManager: PreferenceManager) : ViewModel() {
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing

    private val _syncResult = MutableStateFlow<Boolean?>(null)
    val syncResult: StateFlow<Boolean?> = _syncResult

    private var currentAccessToken: String? = null

    fun clearPkce() {
        preferenceManager.saveCodeVerifier("")
    }

    fun getAuthUrlWithPkce(): String {
        val verifier = PKCEUtil.generateCodeVerifier()
        val challenge = PKCEUtil.generateCodeChallenge(verifier)
        preferenceManager.saveCodeVerifier(verifier)
        return Config.getKeycloakAuthUrl(challenge)
    }

    fun syncGoogleUser(code: String) {
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                // 0. Get the saved code verifier
                val codeVerifier = preferenceManager.getCodeVerifier() ?: throw IllegalStateException("Code verifier not found")
                clearPkce() // Clear after retrieval

                // 1. Exchange code for token
                android.util.Log.d("AuthViewModel", "Exchanging code for token...")
                val tokenResponse = RetrofitClient.keycloakApi.exchangeCodeForToken(
                    realm = Config.KEYCLOAK_REALM,
                    code = code,
                    clientId = Config.KEYCLOAK_CLIENT_ID,
                    redirectUri = Config.KEYCLOAK_REDIRECT_URI,
                    codeVerifier = codeVerifier
                )
                
                val accessToken = tokenResponse.accessToken
                currentAccessToken = accessToken
                android.util.Log.d("AuthViewModel", "Token received, syncing with backend...")
                
                // 2. Sync with backend using the token
                val dietaryPreferenceIds = preferenceManager.getSelectedPreferences().toList()
                val dto = SyncUserDto(DietaryPreferenceIds = dietaryPreferenceIds)
                
                val response = RetrofitClient.authApi.syncGoogleUser(
                    token = "Bearer $accessToken",
                    dto = dto
                )
                
                if (response.isSuccessful && response.body()?.success == true) {
                    android.util.Log.d("AuthViewModel", "Sync successful")
                    
                    // Save userId from token
                    val userId = com.example.barkod.util.JWTUtils.getUserIdFromToken(accessToken)
                    if (userId != null) {
                        preferenceManager.saveUserId(userId)
                    }
                    
                    _syncResult.value = true
                } else {
                    android.util.Log.e("AuthViewModel", "Sync failed: ${response.code()} ${response.message()}")
                    _syncResult.value = false
                }
            } catch (e: retrofit2.HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                android.util.Log.e("AuthViewModel", "HTTP Error during sync: ${e.code()} ${e.message()}")
                android.util.Log.e("AuthViewModel", "Error body: $errorBody")
                _syncResult.value = false
            } catch (e: Exception) {
                android.util.Log.e("AuthViewModel", "Critical error during sync", e)
                _syncResult.value = false
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun retrySync() {
        val accessToken = currentAccessToken ?: return
        viewModelScope.launch {
            _isSyncing.value = true
            _syncResult.value = null
            try {
                val dietaryPreferenceIds = preferenceManager.getSelectedPreferences().toList()
                val dto = SyncUserDto(DietaryPreferenceIds = dietaryPreferenceIds)
                
                val response = RetrofitClient.authApi.syncGoogleUser(
                    token = "Bearer $accessToken",
                    dto = dto
                )
                
                if (response.isSuccessful && response.body()?.success == true) {
                    _syncResult.value = true
                } else {
                    _syncResult.value = false
                }
            } catch (e: Exception) {
                android.util.Log.e("AuthViewModel", "Retry failed", e)
                _syncResult.value = false
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun resetSyncResult() {
        _syncResult.value = null
    }

    private val _authState = MutableStateFlow<com.example.barkod.util.Resource<Unit>>(com.example.barkod.util.Resource.Idle)
    val authState: StateFlow<com.example.barkod.util.Resource<Unit>> = _authState

    fun register(username: String, firstName: String, lastName: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = com.example.barkod.util.Resource.Loading
            try {
                val dto = com.example.barkod.data.api.RegisterDto(username, firstName, lastName, email, password)
                val response = RetrofitClient.authApi.register(dto)
                if (response.isSuccessful && response.body()?.success == true) {
                    _authState.value = com.example.barkod.util.Resource.Success(Unit)
                } else {
                    _authState.value = com.example.barkod.util.Resource.Error(response.body()?.message ?: "Kayıt başarısız")
                }
            } catch (e: Exception) {
                _authState.value = com.example.barkod.util.Resource.Error(e.message ?: "Bağlantı hatası")
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _authState.value = com.example.barkod.util.Resource.Loading
            try {
                val dto = com.example.barkod.data.api.LoginDto(username, password)
                val response = RetrofitClient.authApi.login(dto)
                if (response.isSuccessful && response.body()?.success == true) {
                    val tokenData = response.body()?.data
                    if (tokenData != null) {
                         currentAccessToken = tokenData.access_token
                         // Save User ID
                         val userId = com.example.barkod.util.JWTUtils.getUserIdFromToken(tokenData.access_token)
                         if (userId != null) {
                             preferenceManager.saveUserId(userId)
                         }
                         // Save Tokens usually handled by PrefManager/TokenManager but simple for now
                         _authState.value = com.example.barkod.util.Resource.Success(Unit)
                    } else {
                        _authState.value = com.example.barkod.util.Resource.Error("Token alınamadı")
                    }
                } else {
                    _authState.value = com.example.barkod.util.Resource.Error(response.body()?.message ?: "Giriş başarısız")
                }
            } catch (e: Exception) {
                _authState.value = com.example.barkod.util.Resource.Error(e.message ?: "Bağlantı hatası")
            }
        }
    }

    fun resetAuthState() {
        _authState.value = com.example.barkod.util.Resource.Idle
    }
}
