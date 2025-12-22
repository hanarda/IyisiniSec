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

    fun getProductsByCategory(categoryId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = repository.getProductsByCategory(categoryId)
                _productList.value = result
            } catch (e: Exception) {
                _error.value = "Failed to load products: ${e.message}"
            } finally {
                _isLoading.value = false
            }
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
                // Otomatik analiz başlat
                analyzeProduct(result)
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
                // Otomatik analiz başlat
                analyzeProduct(result)
            } catch (e: Exception) {
                _error.value = "Uygulama hatası: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun analyzeProduct(detail: ProductDetail) {
         viewModelScope.launch {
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
                _analysisResult.value = response.result
            } catch (e: Exception) {
                // Analiz hatası kullanıcıya gösterilmese de olur veya loglanabilir
                e.printStackTrace()
            }
         }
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
