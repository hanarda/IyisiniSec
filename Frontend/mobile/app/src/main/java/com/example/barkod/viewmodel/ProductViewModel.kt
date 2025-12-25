package com.example.barkod.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkod.data.model.ProductDetail
import com.example.barkod.data.model.ProductSummary
import com.example.barkod.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductViewModel(private val preferenceManager: com.example.barkod.data.PreferenceManager) : ViewModel() {
    private val repository = ProductRepository()

    private val _productList = MutableStateFlow<List<ProductSummary>>(emptyList())
    val productList: StateFlow<List<ProductSummary>> = _productList

    private val _productDetail = MutableStateFlow<ProductDetail?>(null)
    val productDetail: StateFlow<ProductDetail?> = _productDetail

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _childCategories = MutableStateFlow<List<com.example.barkod.data.model.Category>>(emptyList())
    val childCategories: StateFlow<List<com.example.barkod.data.model.Category>> = _childCategories

    private val categoryRepository = com.example.barkod.data.repository.CategoryRepository()

    fun getProductsByCategory(categoryId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _childCategories.value = emptyList() // Clear previous children
            try {
                // Fetch products and children in parallel if possible, or sequentially
                val productResult = repository.getProductsByCategory(categoryId)
                _productList.value = productResult
                
                getChildCategories(categoryId)
            } catch (e: Exception) {
                _error.value = "Failed to load: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun getChildCategories(parentId: String) {
        try {
            val children = categoryRepository.getChildCategories(parentId)
            _childCategories.value = children
        } catch (e: Exception) {
            // Silently fail or log for children, don't block main product view
            e.printStackTrace()
        }
    }

    private val _analysisResult = MutableStateFlow<String?>(null)
    val analysisResult: StateFlow<String?> = _analysisResult

    fun getProductDetails(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _analysisResult.value = null
            try {
                val result = repository.getProductDetails(id)
                _productDetail.value = result
                // Auto analysis removed
            } catch (e: Exception) {
                _error.value = "Failed to load product details: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getProductByBarcode(barcode: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _analysisResult.value = null
            try {
                val result = repository.getProductByBarcode(barcode)
                _productDetail.value = result
                // Auto analysis removed
            } catch (e: Exception) {
                _error.value = "Uygulama hatası: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing

    private val _detectedWarnings = MutableStateFlow<List<String>>(emptyList())
    val detectedWarnings: StateFlow<List<String>> = _detectedWarnings

    fun startAnalysis() {
        val detail = _productDetail.value ?: return
         viewModelScope.launch {
            _isAnalyzing.value = true
            _detectedWarnings.value = emptyList()
            try {
                val product = com.example.barkod.data.model.Product(
                     id = detail.id,
                     name = detail.productName,
                     description = detail.brandName ?: "",
                     category = detail.categoryName ?: "",
                     categoryId = detail.categoryId ?: "",
                     nutritionFacts = detail.nutritionFacts?.let { 
                          mapOf(
                             "Calories" to (it.calories?.toString() ?: "0"),
                             "Fat" to (it.fat?.toString() ?: "0"),
                             "Protein" to (it.protein?.toString() ?: "0"),
                             "Sugar" to (it.sugars?.toString() ?: "0")
                          )
                     } ?: emptyMap(),
                     ingredients = detail.ingredients?.joinToString { it.name } ?: ""
                )
                val response = repository.analyzeProduct(product)
                val rawResult = response.result ?: ""
                
                // Clean and parse
                val cleanedResult = cleanAiText(rawResult)
                _analysisResult.value = cleanedResult
                _detectedWarnings.value = extractWarnings(rawResult)
                
            } catch (e: Exception) {
                _analysisResult.value = "Analiz sırasında bir hata oluştu: ${e.message}"
                e.printStackTrace()
            } finally {
                _isAnalyzing.value = false
            }
         }
    }

    private fun cleanAiText(text: String): String {
        return text.replace(Regex("\\*\\*"), "") // Remove markdown bold
                   .replace(Regex("_"), "")      // Remove underscores
                   .trim()
    }

    private fun extractWarnings(text: String): List<String> {
        val warnings = mutableListOf<String>()
        val lowercaseText = text.lowercase()
        
        if (lowercaseText.contains("laktoz")) warnings.add("Laktoz İçerir")
        if (lowercaseText.contains("glutensiz")) warnings.add("Glutensiz")
        if (lowercaseText.contains("şeker ilavesiz")) warnings.add("Şeker İlavesiz")
        if (lowercaseText.contains("vegan")) warnings.add("Vegan")
        if (lowercaseText.contains("alerjen")) warnings.add("Alerjen Uyarısı")
        
        return warnings.distinct()
    }
    private val preferencesRepository = com.example.barkod.data.repository.PreferencesRepository()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    fun addFavorite(productId: String?) {
        viewModelScope.launch {
            try {
                val userId = preferenceManager.getUserId()
                if (userId == null) {
                    _toastMessage.value = "Favorilere eklemek için giriş yapmalısınız"
                    return@launch
                }
                val response = preferencesRepository.addFavorite(userId, productId)
                
                if (response.isSuccessful) {
                    _toastMessage.value = "Favorilere eklendi"
                } else {
                    // Start reading the error body
                    val errorBody = response.errorBody()?.string() 
                    if (errorBody != null && errorBody.contains("already in favorites")) {
                         _toastMessage.value = "Bu ürün zaten favorilerinizde"
                    } else {
                         _toastMessage.value = "Favorilere eklenirken hata oluştu"
                    }
                }
            } catch (e: Exception) {
                _toastMessage.value = "Bağlantı hatası: ${e.message}"
            }
        }
    }
}
