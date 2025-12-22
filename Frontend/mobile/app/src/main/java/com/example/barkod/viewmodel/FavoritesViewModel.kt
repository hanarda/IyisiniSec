package com.example.barkod.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkod.data.PreferenceManager
import com.example.barkod.data.model.FavoriteProductDetail
import com.example.barkod.data.repository.PreferencesRepository
import com.example.barkod.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(private val preferenceManager: PreferenceManager) : ViewModel() {
    private val preferencesRepository = PreferencesRepository()
    private val productRepository = ProductRepository()

    private val _favoriteProducts = MutableStateFlow<List<FavoriteProductDetail>>(emptyList())
    val favoriteProducts: StateFlow<List<FavoriteProductDetail>> = _favoriteProducts

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadFavorites() {
        val userId = preferenceManager.getUserId()
        
        if (userId == null) {
            _error.value = "Favorilerinizi görmek için giriş yapmalısınız."
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                // 1. Get product IDs from preferences service
                val productIds = preferencesRepository.getUserFavorites(userId)
                
                if (productIds.isEmpty()) {
                    _favoriteProducts.value = emptyList()
                    return@launch
                }

                // 2. Get product details from product service
                val details = productRepository.getFavoriteProducts(productIds)
                
                _favoriteProducts.value = details
            } catch (e: Exception) {
                _error.value = "Favoriler yüklenirken hata oluştu: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun removeFavorite(productId: String) {
        val userId = preferenceManager.getUserId() ?: return
        
        viewModelScope.launch {
            try {
                // Optimistic UI update
                val currentList = _favoriteProducts.value
                _favoriteProducts.value = currentList.filter { it.id != productId }
                
                val response = preferencesRepository.removeFavorite(userId, productId)
                
                if (!response.isSuccessful) {
                    // Rollback on error
                    _favoriteProducts.value = currentList
                    _error.value = "Silinirken hata oluştu: ${response.message()}"
                }
            } catch (e: Exception) {
                _error.value = "Silme işlemi başarısız: ${e.message}"
            }
        }
    }
}
