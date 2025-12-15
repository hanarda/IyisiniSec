package com.example.barkod.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkod.data.model.ParentCategories
import com.example.barkod.data.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val repository = CategoryRepository()

    private val _categories = MutableStateFlow<List<ParentCategories>>(emptyList())
    val categories: StateFlow<List<ParentCategories>> = _categories

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        fetchCategories()
    }

    private fun fetchCategories() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.getCategories()
                _categories.value = result
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Failed to fetch categories: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
