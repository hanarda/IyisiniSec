package com.example.barkod.viewmodel

import androidx.lifecycle.ViewModel
import com.example.barkod.data.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ComparisonViewModel : ViewModel() {

    private val _selectedProducts = MutableStateFlow<List<Product>>(emptyList())
    val selectedProducts: StateFlow<List<Product>> = _selectedProducts.asStateFlow()

    private val _isOverlayVisible = MutableStateFlow(false)
    val isOverlayVisible: StateFlow<Boolean> = _isOverlayVisible.asStateFlow()

    fun addProduct(product: Product) {
        if (_selectedProducts.value.size < 3 && !_selectedProducts.value.contains(product)) {
            _selectedProducts.value = _selectedProducts.value + product
            _isOverlayVisible.value = true
        }
    }

    fun removeProduct(product: Product) {
        _selectedProducts.value = _selectedProducts.value - product
        if (_selectedProducts.value.isEmpty()) {
            _isOverlayVisible.value = false
        }
    }

    fun clearComparison() {
        _selectedProducts.value = emptyList()
        _isOverlayVisible.value = false
    }

    fun showOverlay() {
        _isOverlayVisible.value = true
    }

    fun hideOverlay() {
        _isOverlayVisible.value = false
    }
    
    // Mock Data for "Same Category Products"
    fun getMockProductsForCategory(category: String): List<Product> {
        return listOf(
            Product(
                id = "2",
                name = "Healthy O's",
                description = "Low sugar oat cereal",
                category = "Cereal",
                nutritionFacts = mapOf("Fat" to "2g", "Protein" to "5g", "Fiber" to "10g"),
                ingredients = "Oats, Honey, Salt"
            ),
            Product(
                id = "3",
                name = "Fiber Max",
                description = "Maximum fiber wheat bran",
                category = "Cereal",
                nutritionFacts = mapOf("Fat" to "1g", "Protein" to "4g", "Fiber" to "14g"),
                ingredients = "Wheat Bran, Raisins, Sugar"
            )
        )
    }
}
