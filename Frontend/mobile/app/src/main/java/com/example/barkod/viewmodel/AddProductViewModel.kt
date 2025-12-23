package com.example.barkod.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkod.data.repository.ProductRepository
import com.example.barkod.util.Resource
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class AddProductViewModel : ViewModel() {
    private val repository = ProductRepository()

    private val _addState = MutableStateFlow<Resource<Unit>>(Resource.Idle)
    val addState: StateFlow<Resource<Unit>> = _addState

    private val _extractedText = MutableStateFlow("")
    val extractedText: StateFlow<String> = _extractedText

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun createProduct(
        productName: String,
        barcode: String,
        ingredients: String,
        imageUri: Uri?,
        context: Context
    ) {
        viewModelScope.launch {
            _addState.value = Resource.Loading
            try {
                var imageFile: File? = null
                if (imageUri != null) {
                    imageFile = getFileFromUri(context, imageUri)
                }

                val response = repository.createProduct(productName, barcode, ingredients, imageFile)
                if (response.isSuccessful) {
                    _addState.value = Resource.Success(Unit)
                } else {
                    _addState.value = Resource.Error("Hata: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                _addState.value = Resource.Error("Bağlantı hatası: ${e.message}")
            }
        }
    }

    fun extractTextFromImage(uri: Uri, context: Context) {
        try {
            val image = InputImage.fromFilePath(context, uri)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    // İçerikleri temizlemek gerekebilir ama şimdilik direkt veriyoruz
                    _extractedText.value = visionText.text
                }
                .addOnFailureListener { e ->
                    // Hata yönetimi
                }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateExtractedText(text: String) {
        _extractedText.value = text
    }

    fun resetState() {
        _addState.value = Resource.Idle
        _extractedText.value = ""
    }

    private fun getFileFromUri(context: Context, uri: Uri): File? {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val file = File(context.cacheDir, "temp_image.jpg")
        val outputStream = FileOutputStream(file)
        inputStream.copyTo(outputStream)
        inputStream.close()
        outputStream.close()
        return file
    }
}
