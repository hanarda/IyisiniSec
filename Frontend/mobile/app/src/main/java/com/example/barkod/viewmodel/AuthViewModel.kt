package com.example.barkod.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkod.data.PreferenceManager
import com.example.barkod.data.api.SyncUserDto
import com.example.barkod.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val preferenceManager: PreferenceManager) : ViewModel() {
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing

    private val _syncResult = MutableStateFlow<Boolean?>(null)
    val syncResult: StateFlow<Boolean?> = _syncResult

    fun syncGoogleUser() {
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                val dietaryPreferenceIds = preferenceManager.getSelectedPreferences().toList()
                val dto = SyncUserDto(DietaryPreferenceIds = dietaryPreferenceIds)
                
                val response = RetrofitClient.authApi.syncGoogleUser(dto)
                if (response.isSuccessful && response.body()?.success == true) {
                    _syncResult.value = true
                } else {
                    _syncResult.value = false
                }
            } catch (e: Exception) {
                android.util.Log.e("AuthViewModel", "Sync failed", e)
                _syncResult.value = false
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun resetSyncResult() {
        _syncResult.value = null
    }
}
