package com.example.barkod.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkod.data.model.ComparisonHistoryItem
import com.example.barkod.data.model.Product
import com.example.barkod.data.model.ProductSummary
import com.example.barkod.data.repository.LocalHistoryRepository
import com.example.barkod.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ComparisonViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProductRepository()
    private val historyRepository = LocalHistoryRepository(application)

    private val _selectedProducts = MutableStateFlow<List<Product>>(emptyList())
    val selectedProducts: StateFlow<List<Product>> = _selectedProducts.asStateFlow()

    private val _isOverlayVisible = MutableStateFlow(false)
    val isOverlayVisible: StateFlow<Boolean> = _isOverlayVisible.asStateFlow()
    
    // Products to suggest in the add dialog
    private val _suggestedProducts = MutableStateFlow<List<ProductSummary>>(emptyList())
    val suggestedProducts: StateFlow<List<ProductSummary>> = _suggestedProducts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun addProduct(product: Product) {
        if (_selectedProducts.value.size < 3 && _selectedProducts.value.none { it.id == product.id }) {
            _selectedProducts.value = _selectedProducts.value + product
        }
        _isOverlayVisible.value = true
    }
    
    fun addProductFromSummary(summary: ProductSummary) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val detail = repository.getProductDetails(summary.id)
                val product = Product(
                    id = detail.id,
                    name = detail.productName,
                    description = detail.brandName ?: "",
                    imageUrl = detail.imageUrls?.firstOrNull(),
                    category = detail.categoryName ?: "",
                    categoryId = detail.categoryId ?: "",
                    nutritionFacts = detail.nutritionFacts?.let { 
                         mapOf(
                            "Calories" to (it.calories?.toString() ?: "0"),
                            "Fat" to (it.fat?.toString() ?: "0"),
                            "Protein" to (it.protein?.toString() ?: "0"),
                             "Carbs" to (it.carbohydrate?.toString() ?: "0"),
                             "Fiber" to (it.fibre?.toString() ?: "0"),
                             "Sugar" to (it.sugars?.toString() ?: "0")
                         )
                    } ?: emptyMap(),
                    ingredients = detail.ingredients?.joinToString { it.name } ?: "No ingredients listed"
                )
                addProduct(product)
            } catch (e: Exception) {
                // Handle error
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun removeProduct(product: Product) {
        _selectedProducts.value = _selectedProducts.value.filter { it.id != product.id }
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
    
    fun getProductsForCategory(categoryId: String) {
        viewModelScope.launch {
            _isLoading.value = true
             try {
                val results = repository.getProductsByCategory(categoryId)
                 // Filter out already selected products
                 val currentIds = _selectedProducts.value.map { it.id }.toSet()
                _suggestedProducts.value = results.filter { it.id !in currentIds }
            } catch (e: Exception) {
                _suggestedProducts.value = emptyList()
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private val _currentAnalysisResult = MutableStateFlow<String?>(null)
    val currentAnalysisResult: StateFlow<String?> = _currentAnalysisResult.asStateFlow()

    fun analyzeAndCompare() {
        if (_selectedProducts.value.size < 2) return

        viewModelScope.launch {
            _isLoading.value = true
            _currentAnalysisResult.value = null // Reset previous result
            try {
                // Gemini API call
                val response = repository.compareProducts(_selectedProducts.value)
                val resultText = response.result
                
                _currentAnalysisResult.value = resultText

                // Save to History with result
                if (_selectedProducts.value.isNotEmpty()) {
                    val historyItem = ComparisonHistoryItem(
                        products = _selectedProducts.value, 
                        analysisResult = resultText
                    )
                    historyRepository.saveHistoryItem(historyItem)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _currentAnalysisResult.value = "Analiz yapılamadı: ${e.message}"
                
                // Save without result or handle error? For now save without result
                 if (_selectedProducts.value.isNotEmpty()) {
                    val historyItem = ComparisonHistoryItem(products = _selectedProducts.value, analysisResult = "Analiz yapılamadı: ${e.message}")
                    historyRepository.saveHistoryItem(historyItem)
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadComparison(products: List<Product>) {
        _selectedProducts.value = products
        _isOverlayVisible.value = true
    }
}
