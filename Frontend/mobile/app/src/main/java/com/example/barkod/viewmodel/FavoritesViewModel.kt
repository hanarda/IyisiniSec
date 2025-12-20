package com.example.barkod.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkod.data.model.ProductDetail
import com.example.barkod.data.repository.PreferencesRepository
import com.example.barkod.data.repository.ProductRepository
import com.example.barkod.data.SessionManager
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel : ViewModel() {
    private val preferencesRepository = PreferencesRepository()
    private val productRepository = ProductRepository()

    private val _favoriteProducts = MutableStateFlow<List<ProductDetail>>(emptyList())
    val favoriteProducts: StateFlow<List<ProductDetail>> = _favoriteProducts

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadFavorites() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val userId = SessionManager.USER_ID
                val favorites = preferencesRepository.getUserFavorites(userId)
                
                // Fetch product details for each favorite in parallel
                val deferredDetails = favorites.map { favorite ->
                    async {
                        try {
                            productRepository.getProductDetails(favorite.productId)
                        } catch (e: Exception) {
                            null // Handle individual failures gracefully
                        }
                    }
                }
                
                // Filter out nulls (failed fetches)
                val details = deferredDetails.awaitAll().filterNotNull()
                
                _favoriteProducts.value = details
            } catch (e: Exception) {
                _error.value = "Favoriler yüklenirken hata oluştu: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
