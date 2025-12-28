package com.example.barkod

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.barkod.viewmodel.ComparisonViewModel
import com.skydoves.landscapist.glide.GlideImage
import com.skydoves.landscapist.ImageOptions
import androidx.compose.ui.layout.ContentScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparisonScreen(navController: NavController, viewModel: ComparisonViewModel) {
    val selectedProducts by viewModel.selectedProducts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val analysisResult by viewModel.currentAnalysisResult.collectAsState()

    // Loading Logic
    var loadingMessage by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("Karşılaştırma hazırlanıyor...") }
    val isAnalyzing = isLoading // Alias for clarity

    LaunchedEffect(isAnalyzing) {
        if (isAnalyzing) {
            val messages = listOf(
                "Karşılaştırma hazırlanıyor...",
                "Ürün içerikleri analiz ediliyor...",
                "Besin değerleri kıyaslanıyor...",
                "En sağlıklı seçenek belirleniyor..."
            )
            var index = 0
            while (isAnalyzing) {
                loadingMessage = messages[index % messages.size]
                kotlinx.coroutines.delay(1500)
                index++
            }
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color(0xFF4CAF50), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = loadingMessage,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF2E7D32),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ürün Karşılaştırma", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (selectedProducts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Karşılaştırılacak ürün yok.", color = Color.Gray)
                }
            } else {
                
                // 1. Product Header Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    selectedProducts.forEach { product ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio( if(selectedProducts.size == 2) 0.8f else 0.7f ), // Taller for 3, boxier for 2
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                // Image
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .background(Color.White, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (product.imageUrl != null) {
                                        GlideImage(
                                            imageModel = { product.imageUrl },
                                            modifier = Modifier.fillMaxSize(),
                                            imageOptions = ImageOptions(
                                                contentScale = ContentScale.Fit, // Use Fit for comparison to see full product
                                                alignment = Alignment.Center
                                            ),
                                            loading = {
                                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Gray, strokeWidth = 2.dp)
                                            },
                                            failure = {
                                                Text("Görsel Yok", color = Color.Gray, fontSize = 10.sp)
                                            }
                                        )
                                    } else {
                                        Text("Görsel Yok", color = Color.Gray, fontSize = 10.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = product.name,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    fontSize = if(selectedProducts.size > 2) 12.sp else 14.sp,
                                    maxLines = 2,
                                    lineHeight = 16.sp,
                                    color = Color(0xFF1A1A1A)
                                )
                                Text(
                                    text = product.description,
                                    fontSize = 10.sp,
                                    color = Color.Gray,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 2. AI Analysis Result (Moved Up)
                if (!analysisResult.isNullOrEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50)), // Green background
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle, // Brain icon preferred
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "AI ANALIZI",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.9f),
                                    letterSpacing = 1.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = analysisResult ?: "",
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                                color = Color.White, 
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }

                // 3. Nutrition Facts Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(modifier = Modifier.size(20.dp), imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50)) // Apple/Nutrition icon
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Besin Değerleri",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text("(100g için)", color = Color.Gray, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                // Nutrition Rows
                ComparisonRow(label = "Kalori", products = selectedProducts, color = Color(0xFF4CAF50)) { it.nutritionFacts["Calories"] ?: "-" }
                ComparisonRow(label = "Protein", products = selectedProducts) { it.nutritionFacts["Protein"] ?: "-" }
                ComparisonRow(label = "Yağ", products = selectedProducts) { it.nutritionFacts["Fat"] ?: "-" }
                ComparisonRow(label = "Karbonhidrat", products = selectedProducts) { it.nutritionFacts["Carbs"] ?: "-" } // Mapped "Carbs" in AddProduct
                ComparisonRow(label = "Lif", products = selectedProducts, color = Color(0xFF4CAF50) ) { it.nutritionFacts["Fiber"] ?: "-" }
                ComparisonRow(label = "Şeker", products = selectedProducts, color = Color(0xFFEF5350)) { it.nutritionFacts["Sugar"] ?: "-" }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Ingredients Section
                Text("İçerik Uyarıları", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1A1A1A))
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                     selectedProducts.forEach { product ->
                         Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                            shape = RoundedCornerShape(12.dp)
                         ) {
                             Column(
                                 modifier = Modifier.padding(12.dp),
                                 horizontalAlignment = Alignment.CenterHorizontally
                             ) {
                                 Text(text = product.name.take(10) + "..", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                 Spacer(modifier = Modifier.height(4.dp))
                                 // Simple dummy badge for now, real logic would parse ingredients
                                 Surface(
                                     color = Color(0xFFE8F5E9),
                                     shape = RoundedCornerShape(4.dp)
                                 ) {
                                     Text("İçerik", modifier = Modifier.padding(4.dp), fontSize = 10.sp, color = Color(0xFF2E7D32))
                                 }
                             }
                         }
                     }
                }
                
                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }
}

@Composable
fun ComparisonRow(
    label: String,
    products: List<com.example.barkod.data.model.Product>,
    color: Color = Color(0xFF1A1A1A),
    valueExtractor: (com.example.barkod.data.model.Product) -> String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Label
        Text(
            text = label,
            modifier = Modifier.width(100.dp), // Fixed width for label
            fontWeight = FontWeight.SemiBold,
            color = color,
            fontSize = 16.sp
        )
        
        // Values distribution
        products.forEach { product ->
            Text(
                text = valueExtractor(product),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if(color == Color(0xFFEF5350)) color else Color(0xFF424242)
            )
        }
    }
    HorizontalDivider(color = Color(0xFFF5F5F5), thickness = 1.dp)
}
