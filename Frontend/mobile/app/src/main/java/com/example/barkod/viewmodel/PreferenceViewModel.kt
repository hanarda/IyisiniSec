package com.example.barkod.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkod.data.PreferenceManager
import com.example.barkod.data.model.DietaryPreference
import com.example.barkod.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PreferenceViewModel(private val preferenceManager: PreferenceManager) : ViewModel() {
    private val _allPreferences = MutableStateFlow<List<DietaryPreference>>(emptyList())
    val allPreferences: StateFlow<List<DietaryPreference>> = _allPreferences

    private val _selectedIds = MutableStateFlow<Set<String>>(preferenceManager.getSelectedPreferences())
    val selectedIds: StateFlow<Set<String>> = _selectedIds

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        fetchPreferences()
    }

    private fun fetchPreferences() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.preferencesApi.getDietaryPreferences()
                _allPreferences.value = response
            } catch (e: Exception) {
                android.util.Log.e("PreferenceViewModel", "Error fetching preferences", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleSelection(id: String) {
        val current = _selectedIds.value.toMutableSet()
        if (current.contains(id)) {
            current.remove(id)
        } else {
            current.add(id)
        }
        _selectedIds.value = current
        preferenceManager.saveSelectedPreferences(current)
    }
}
