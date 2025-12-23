package com.example.barkod.ui.theme

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.skydoves.landscapist.glide.GlideImage
import com.example.barkod.util.Resource
import com.example.barkod.viewmodel.AddProductViewModel
import java.io.File
import androidx.core.content.FileProvider
import androidx.navigation.compose.currentBackStackEntryAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    navController: NavController,
    barcode: String,
    viewModel: AddProductViewModel = viewModel()
) {
    var productName by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    
    val context = LocalContext.current
    val addState by viewModel.addState.collectAsState()
    val extractedText by viewModel.extractedText.collectAsState()
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current

    // Observe OCR result from TextCaptureScreen
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val savedStateHandle = currentBackStackEntry?.savedStateHandle
    
    DisposableEffect(savedStateHandle) {
        val liveData = savedStateHandle?.getLiveData<String>("ocr_result")
        val observer = androidx.lifecycle.Observer<String> { result ->
            if (!result.isNullOrEmpty()) {
                ingredients = result
                savedStateHandle?.remove<String>("ocr_result")
            }
        }
        liveData?.observe(lifecycleOwner, observer)
        onDispose {
            liveData?.removeObserver(observer)
        }
    }

    // extractedText değiştiğinde ingredients alanını güncelleyelim (ViewModel'dan gelirse)
    LaunchedEffect(extractedText) {
        if (extractedText.isNotEmpty()) {
            ingredients = extractedText
        }
    }

    LaunchedEffect(addState) {
        when (addState) {
            is Resource.Success -> {
                Toast.makeText(context, "Ürün başarıyla eklendi!", Toast.LENGTH_LONG).show()
                navController.popBackStack() // Geri dön
                viewModel.resetState()
            }
            is Resource.Error -> {
                Toast.makeText(context, (addState as Resource.Error).message, Toast.LENGTH_LONG).show()
            }
            else -> {}
        }
    }
    
    // Kamera için geçici dosya URI oluşturma (Ürün fotosu için gerekirse)
    val tempUri = remember {
        val file = File(context.cacheDir, "temp_photo.jpg")
        FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    }

    // Ürün fotosu için (İsteğe bağlı)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            imageUri = tempUri
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ürün Ekle") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Barkod (Salt Okunur)
            OutlinedTextField(
                value = barcode,
                onValueChange = {},
                label = { Text("Barkod") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Ürün Adı
            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text("Ürün Adı") },
                modifier = Modifier.fillMaxWidth()
            )

            // İçerik (Ingredients)
            OutlinedTextField(
                value = ingredients,
                onValueChange = { ingredients = it },
                label = { Text("İçindekiler") },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                maxLines = 10
            )

            Button(
                onClick = { navController.navigate("text_capture") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("İçerikleri Tara (OCR)")
            }

            // Opsiyonel Ürün Fotosu Butonu
            OutlinedButton(
                onClick = { cameraLauncher.launch(tempUri) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Ürün Fotoğrafı Ekle (Tüm Ürün)")
            }

            if (imageUri != null) {
                Text("Fotoğraf Eklendi:", style = MaterialTheme.typography.bodySmall)
                GlideImage(
                    imageModel = { imageUri },
                    modifier = Modifier.size(150.dp)
                )
            }

            Button(
                onClick = {
                    if (productName.isBlank()) {
                        Toast.makeText(context, "Lütfen ürün adını girin", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.createProduct(productName, barcode, ingredients, imageUri, context)
                    }
                },
                enabled = addState !is Resource.Loading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                if (addState is Resource.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Kaydet")
                }
            }
        }
    }
}
