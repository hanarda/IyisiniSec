package com.example.barkod.ui.showcase

import android.app.Application
import android.content.Context
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class ShowcaseViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    private val SHOWN_KEY = "showcase_shown_v1"

    private val _navigationEvents = kotlinx.coroutines.flow.MutableSharedFlow<String>()
    val navigationEvents = _navigationEvents.asSharedFlow()
    
    private val _currentStepIndex = MutableStateFlow(-1)
    val currentStepIndex = _currentStepIndex.asStateFlow()

    private val _isTourActive = MutableStateFlow(false)
    val isTourActive = _isTourActive.asStateFlow()

    val showcaseManager = ShowcaseManager()

    // Note: Assuming hardcoded IDs for demo purposes (e.g. category "1", product "1")
    // Real implementation might need dynamic ID injection or generic routes
    // Steps are mutable to allow dynamic ID injection
    var steps = mutableListOf(
        // 1. Home - Scanner
        ShowcaseStep(
            key = "scanner",
            title = "Barkod Tarayıcı",
            description = "Ürünleri taratmak ve besin değerlerini hızlıca öğrenmek için bu butonu kullanın.",
            targetKey = "scanner_button",
            arrowPosition = ArrowPosition.BOTTOM
        ),
        // 2. Home - Settings (Restart Tour)
        ShowcaseStep(
            key = "settings",
            title = "Ayarlar",
            description = "Buradan tanıtım turunu tekrar başlatabilirsiniz.",
            targetKey = "settings_button",
            arrowPosition = ArrowPosition.TOP
        ),
         // 3. Home - Category
        ShowcaseStep(
            key = "category_sut",
            title = "Kategoriler",
            description = "Kategorilere göz atarak ürünleri keşfedin. Örneğin Süt ürünleri.",
            targetKey = "category_card_sut", // Needs to be registered in HomeScreen
            arrowPosition = ArrowPosition.BOTTOM
        ),
        // 4. Product List - First Product
        ShowcaseStep(
            key = "product_item",
            title = "Ürün Listesi",
            description = "Kategorideki ürünleri inceleyin. Detaylar için ürüne tıklayın.",
            targetKey = "product_card_0", // Needs to be registered in ProductListScreen
            arrowPosition = ArrowPosition.TOP,
            navigationRoute = "product_list/1" // Default, will be updated
        ),
        // 5. Product Detail - Content
        ShowcaseStep(
            key = "product_detail_content",
            title = "Ürün İçeriği",
            description = "Ürünün besin değerlerini ve içeriğini buradan inceleyin.",
            targetKey = "product_content_section", // Needs registration
            arrowPosition = ArrowPosition.BOTTOM,
            navigationRoute = "product_detail/101" // Default, will be updated
        ),
        // 6. Product Detail - Compare
        ShowcaseStep(
            key = "product_detail_compare",
            title = "Karşılaştırma",
            description = "Ürünü karşılaştırma listenize ekleyin.",
            targetKey = "compare_button",
            arrowPosition = ArrowPosition.TOP
        ),
        // 7. Product Detail - Favorite
        ShowcaseStep(
            key = "product_detail_favorite",
            title = "Favorileme",
            description = "Beğendiğiniz ürünleri favorilere ekleyin.",
            targetKey = "favorite_button",
            arrowPosition = ArrowPosition.TOP
        ),
        // 8. History Tab
        ShowcaseStep(
            key = "history_tab_intro",
            title = "Geçmiş",
            description = "Geçmiş karşılaştırmalarınıza buradan ulaşın.",
            targetKey = "history_tab",
            arrowPosition = ArrowPosition.BOTTOM,
            navigationRoute = "history"
        ),
        // 9. History - Item
        ShowcaseStep(
            key = "history_item",
            title = "Geçmiş Kayıtları",
            description = "Eski işlemlerinize tıklayarak detaylarını görün.",
            targetKey = "history_card_0",
            arrowPosition = ArrowPosition.TOP
        ),
        // 10. History - Delete
        ShowcaseStep(
            key = "history_delete",
            title = "Silme İşlemi",
            description = "Gereksiz kayıtları buradan silebilirsiniz.",
            targetKey = "history_delete_0",
            arrowPosition = ArrowPosition.TOP
        )
    )

    fun updateSutCategoryId(id: String) {
        val index = steps.indexOfFirst { it.key == "product_item" }
        if (index != -1) {
            steps[index] = steps[index].copy(navigationRoute = "product_list/$id")
        }
    }

    fun updateFirstProductId(id: String) {
        val index = steps.indexOfFirst { it.key == "product_detail_content" }
        if (index != -1) {
            steps[index] = steps[index].copy(navigationRoute = "product_detail/$id")
        }
    }

    fun startTour() {
        if (!isTourShown()) {
            startEx()
        }
    }
    
    fun forceStartTour() {
        startEx()
    }
    
    private fun startEx() {
        _currentStepIndex.value = 0
        _isTourActive.value = true
        checkNavigation(0)
    }

    fun nextStep() {
        if (_currentStepIndex.value < steps.size - 1) {
            val nextIdx = _currentStepIndex.value + 1
            _currentStepIndex.value = nextIdx
            checkNavigation(nextIdx)
        } else {
            finishTour()
        }
    }
    
    private fun checkNavigation(index: Int) {
        val step = steps[index]
        step.navigationRoute?.let { route ->
            viewModelScope.launch {
                _navigationEvents.emit(route)
            }
        }
    }
    
    fun skipTour() {
        finishTour()
    }

    private fun finishTour() {
        _isTourActive.value = false
        _currentStepIndex.value = -1
        prefs.edit().putBoolean(SHOWN_KEY, true).apply()
    }

    private fun isTourShown(): Boolean {
        return prefs.getBoolean(SHOWN_KEY, false)
    }

    fun registerTarget(key: String, coordinates: LayoutCoordinates) {
        showcaseManager.registerTarget(key, coordinates)
    }
}
