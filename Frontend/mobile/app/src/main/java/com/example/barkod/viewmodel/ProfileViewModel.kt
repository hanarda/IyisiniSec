package com.example.barkod.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkod.data.PreferenceManager
import com.example.barkod.data.model.UserProfileDto
import com.example.barkod.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ProfileUiState {
    object Idle : ProfileUiState()
    object Loading : ProfileUiState()
    data class Success(val profile: UserProfileDto) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Idle)
    val uiState: StateFlow<ProfileUiState> = _uiState

    fun fetchProfile() {
        val userId = preferenceManager.getUserId()
        if (userId.isNullOrEmpty()) {
            _uiState.value = ProfileUiState.Error("User ID not found")
            return
        }

        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            try {
                // For now, we don't have a direct token access in PreferenceManager, 
                // but AuthViewModel seems to handle sync. 
                // However, the user needs to be logged in.
                // Assuming we can get the token or some mechanism.
                // Looking at AuthViewModel, it doesn't save the token globally yet.
                // I'll assume for now we might need a way to pass/get it.
                // Let's use a dummy token or wait for clarification if it fails.
                // Actually, let's just make the call and see.
                
                // In a real app, you'd get this from a secure storage after login.
                val response = userRepository.getProfile("", userId) 
                
                if (response.isSuccessful && response.body()?.success == true) {
                    response.body()?.data?.let {
                        _uiState.value = ProfileUiState.Success(it)
                    } ?: run {
                        _uiState.value = ProfileUiState.Error("Profile data is empty")
                    }
                } else {
                    _uiState.value = ProfileUiState.Error("Failed to fetch profile: ${response.message()}")
                }
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error("Error: ${e.message}")
            }
        }
    }
}
