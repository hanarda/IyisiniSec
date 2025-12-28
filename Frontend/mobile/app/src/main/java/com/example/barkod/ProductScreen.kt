package com.example.barkod

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.barkod.viewmodel.ComparisonViewModel
import com.example.barkod.viewmodel.ProductViewModel
import com.example.barkod.data.model.Product
import com.skydoves.landscapist.glide.GlideImage
import com.skydoves.landscapist.ImageOptions
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.delay

@Composable
fun ProductScreen(
    navController: NavController, 
    comparisonViewModel: ComparisonViewModel,
    productId: String? = null,
    barcode: String? = null,
    productViewModel: ProductViewModel,
    showcaseViewModel: com.example.barkod.ui.showcase.ShowcaseViewModel? = null
) {
    val scrollState = rememberScrollState()
    val isOverlayVisible by comparisonViewModel.isOverlayVisible.collectAsState()
    
    val productDetail by productViewModel.productDetail.collectAsState()
    val isLoading by productViewModel.isLoading.collectAsState()
    val error by productViewModel.error.collectAsState()
    val analysisResult by productViewModel.analysisResult.collectAsState()
    val isAnalyzing by productViewModel.isAnalyzing.collectAsState()
    val detectedWarnings by productViewModel.detectedWarnings.collectAsState()
    
    var loadingMessage by remember { mutableStateOf("Analiz yapılıyor...") }

    LaunchedEffect(productId, barcode) {
        if (barcode != null) {
            productViewModel.getProductByBarcode(barcode)
        } else if (productId != null) {
            productViewModel.getProductDetails(productId)
        }
    }

    val toastMessage by productViewModel.toastMessage.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            productViewModel.clearToastMessage()
        }
    }

    LaunchedEffect(Unit) {
        comparisonViewModel.hideOverlay()
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF4CAF50))
        }
        return
    }

    if (error != null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Ürün bulunamadı veya bir hata oluştu.", color = Color.Red, fontWeight = FontWeight.Bold)
            Text(text = error ?: "", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(8.dp), textAlign = TextAlign.Center)
            
            if (barcode != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { navController.navigate("add_product/$barcode") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ürünü Ekle (OCR ile)")
                }
            }
        }
        return
    }

    val currentProduct = productDetail?.let { detail ->
        Product(
            id = detail.id,
            name = detail.productName,
            description = detail.brandName ?: "",
            imageUrl = detail.imageUrls?.firstOrNull(),
            category = detail.categoryName ?: "",
            categoryId = detail.categoryId ?: "",
            nutritionFacts = detail.nutritionFacts?.let { 
                 mapOf(
                    "servingSize" to (it.servingSize ?: "100g"),
                    "Calories" to (it.calories?.toInt()?.toString() ?: "0"),
                    "Fat" to (it.fat?.toString() ?: "0"),
                    "Saturated Fat" to (it.saturatedFat?.toString() ?: "0"),
                    "Protein" to (it.protein?.toString() ?: "0"),
                    "Carbohydrate" to (it.carbohydrate?.toString() ?: "0"),
                    "Sugar" to (it.sugars?.toString() ?: "0"),
                    "Fiber" to (it.fibre?.toString() ?: "0"),
                    "Salt" to "0.1"
                 )
            } ?: emptyMap(),
            ingredients = detail.ingredients?.joinToString { it.name } ?: "İçerik belirtilmemiş"
        )
    } ?: return

    LaunchedEffect(isAnalyzing) {
        if (isAnalyzing) {
            val messages = listOf(
                "Analiz yapılıyor...",
                "Tercihler gözden geçiriliyor...",
                "Besin değerleri kontrol ediliyor...",
                "Sonuç hazırlanıyor..."
            )
            var index = 0
            while (isAnalyzing) {
                loadingMessage = messages[index % messages.size]
                delay(3000)
                index++
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // 1. Header with Full Width Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
            ) {
                if (!productDetail?.imageUrls.isNullOrEmpty()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        GlideImage(
                            imageModel = { productDetail?.imageUrls?.first() },
                            modifier = Modifier.fillMaxSize(),
                            imageOptions = ImageOptions(
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.Center
                            ),
                            loading = {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = Color.Gray)
                                }
                            },
                            failure = {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Görsel Yüklenemedi", color = Color.Gray)
                                }
                            }
                        )
                        // Gradient Overlay for Text Readability
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.5f)
                                        ),
                                        startY = 300f
                                    )
                                )
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFE0E0E0))
                    ) {
                        Text("Görsel Yok", modifier = Modifier.align(Alignment.Center), color = Color.Gray)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 40.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(44.dp).clickable { navController.popBackStack() }
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri", modifier = Modifier.padding(10.dp), tint = Color.Black)
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(44.dp).clickable { productViewModel.addFavorite(productId) }
                    ) {
                        Icon(Icons.Default.FavoriteBorder, contentDescription = "Favori", modifier = Modifier.padding(10.dp), tint = Color.Black)
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(24.dp)
                ) {
                    Surface(color = Color(0xFF4CAF50), shape = RoundedCornerShape(8.dp)) {
                        Text(currentProduct.description.uppercase(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(currentProduct.name, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = 36.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                         Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(16.dp)) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Doğal", color = Color.White, fontSize = 12.sp)
                            }
                         }
                         Spacer(modifier = Modifier.width(8.dp))
                         Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(16.dp)) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Layers, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${currentProduct.nutritionFacts["Calories"]} kcal", color = Color.White, fontSize = 12.sp)
                            }
                         }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                // Action: Compare Button
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { comparisonViewModel.addProduct(currentProduct) },
                        modifier = Modifier.weight(1f).height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.LightGray)
                    ) {
                         Icon(Icons.Default.Layers, contentDescription = null, tint = Color.Black)
                         Spacer(modifier = Modifier.width(8.dp))
                         Text("Karşılaştır", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Surface(shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Color.LightGray), modifier = Modifier.size(56.dp).clickable { /* Share logic */ }) {
                         Icon(Icons.Default.EditNote, contentDescription = "Paylaş", modifier = Modifier.padding(14.dp))
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // 3. AI Analysis Section
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(32.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Surface(shape = CircleShape, color = Color(0xFF2E7D32), modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.padding(6.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("AI Sağlık Analizi", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1B5E20))
                            Spacer(modifier = Modifier.weight(1f))
                            Badge(containerColor = Color.White) {
                                Text("BETA SÜRÜM", modifier = Modifier.padding(horizontal = 6.dp), fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))

                        if (isAnalyzing) {
                            CircularProgressIndicator(color = Color(0xFF2E7D32))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(loadingMessage, color = Color(0xFF2E7D32), textAlign = TextAlign.Center)
                        } else if (!analysisResult.isNullOrEmpty()) {
                            Text(text = analysisResult ?: "", color = Color(0xFF1B5E20), fontSize = 14.sp, lineHeight = 20.sp)
                        } else {
                            Text("Kişisel sağlık profilinize ve diyet hedeflerinize göre bu ürünün uygunluğunu anında analiz edin.", color = Color(0xFF2E7D32), fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(bottom = 16.dp))
                            Button(onClick = { productViewModel.startAnalysis() }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)), shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("AI Analizi Yap", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // 4. Nutrition Facts Section
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Besin Değerleri", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("${currentProduct.nutritionFacts["servingSize"]} için", color = Color.Gray, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    NutritionCircle(value = currentProduct.nutritionFacts["Calories"] ?: "0", label = "kcal", color = Color(0xFFF1F8E9))
                    NutritionCircle(value = "${currentProduct.nutritionFacts["Protein"]}g", label = "Protein", color = Color(0xFFF5F5F5))
                    NutritionCircle(value = "${currentProduct.nutritionFacts["Fat"]}g", label = "Yağ", color = Color(0xFFF5F5F5))
                }

                Spacer(modifier = Modifier.height(32.dp))

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    val facts = currentProduct.nutritionFacts
                    NutritionItem("Karbonhidrat", "${facts["Carbohydrate"]}g")
                    NutritionItem("Şeker", "${facts["Sugar"]}g")
                    NutritionItem("Kalsiyum", "120mg")
                    NutritionItem("Tuz", "0.1g")
                }

                Spacer(modifier = Modifier.height(40.dp))

                // 5. Ingredients Section
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Layers, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("İçindekiler", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(text = currentProduct.ingredients, fontSize = 14.sp, color = Color.Gray, lineHeight = 22.sp)

                Spacer(modifier = Modifier.height(16.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    items(detectedWarnings.size) { index ->
                        val warning = detectedWarnings[index]
                        val bgColor = if(warning.contains("Alerjen") || warning.contains("Laktoz")) Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
                        val textColor = if(bgColor == Color(0xFFFFF3E0)) Color(0xFFE65100) else Color(0xFF2E7D32)
                        Surface(color = bgColor, shape = RoundedCornerShape(8.dp)) {
                            Text(text = warning, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = textColor)
                        }
                    }
                    if (detectedWarnings.isEmpty()) {
                         item { TagBadge("Glutensiz", Color(0xFFE8F5E9), Color(0xFF2E7D32)) }
                         item { TagBadge("Doğal", Color(0xFFE3F2FD), Color(0xFF1976D2)) }
                    }
                }
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Comparison Overlay
        if (isOverlayVisible) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).clickable { comparisonViewModel.hideOverlay() })
            ComparisonOverlay(
                viewModel = comparisonViewModel,
                currentCategoryId = currentProduct.categoryId ?: "",
                onCompareClicked = { 
                    comparisonViewModel.analyzeAndCompare()
                    comparisonViewModel.hideOverlay()
                    navController.navigate("comparison_screen") 
                },
                modifier = Modifier.align(Alignment.TopCenter).clickable(enabled = false) {}
            )
        }
    }
}

@Composable
fun NutritionCircle(value: String, label: String, color: Color) {
    Surface(
        modifier = Modifier.size(90.dp),
        shape = RoundedCornerShape(24.dp),
        color = color
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = if(label == "kcal") Color(0xFF2E7D32) else Color.Black)
            Text(text = label, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun NutritionItem(label: String, value: String) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.Gray, fontSize = 16.sp)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
    }
}

@Composable
fun TagBadge(text: String, bgColor: Color, textColor: Color) {
    Surface(color = bgColor, shape = RoundedCornerShape(8.dp)) {
        Text(text = text, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 12.sp, color = textColor)
    }
}
