package com.example.barkod

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.navigation.NavController
import com.example.barkod.viewmodel.ComparisonViewModel
import com.example.barkod.data.model.Product

@Composable
fun ProductScreen(
    navController: NavController, 
    comparisonViewModel: ComparisonViewModel,
    productId: String? = null,
    barcode: String? = null,
    productViewModel: com.example.barkod.viewmodel.ProductViewModel,
    showcaseViewModel: com.example.barkod.ui.showcase.ShowcaseViewModel? = null
) {
    val scrollState = rememberScrollState()
    val isOverlayVisible by comparisonViewModel.isOverlayVisible.collectAsState()
    
    val productDetail by productViewModel.productDetail.collectAsState()
    val isLoading by productViewModel.isLoading.collectAsState()
    val error by productViewModel.error.collectAsState()

    LaunchedEffect(productId, barcode) {
        if (barcode != null) {
            productViewModel.getProductByBarcode(barcode)
        } else if (productId != null) {
            productViewModel.getProductDetails(productId)
        }
    }

    val toastMessage by productViewModel.toastMessage.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_SHORT).show()
            productViewModel.clearToastMessage()
        }
    }

    LaunchedEffect(Unit) {
        comparisonViewModel.hideOverlay()
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (error != null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Ürün bulunamadı veya bir hata oluştu.", color = Color.Red, fontWeight = FontWeight.Bold)
            Text(text = error ?: "", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(8.dp))
            
            if (barcode != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { navController.navigate("add_product/$barcode") },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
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
            category = detail.categoryName ?: "",
            categoryId = detail.categoryId ?: "",
            nutritionFacts = detail.nutritionFacts?.let { 
                 mapOf(
                    "Serving Size" to (it.servingSize ?: "N/A"),
                    "Per Portion" to (it.perPortion ?: "N/A"),
                    "Calories" to (it.calories?.toString() ?: "0"),
                    "Fat" to (it.fat?.toString() ?: "0"),
                    "Saturated Fat" to (it.saturatedFat?.toString() ?: "0"),
                    "Trans Fat" to (it.transFat?.toString() ?: "0"),
                    "Protein" to (it.protein?.toString() ?: "0"),
                    "Carbohydrate" to (it.carbohydrate?.toString() ?: "0"),
                    "Sugar" to (it.sugars?.toString() ?: "0"),
                    "Fiber" to (it.fibre?.toString() ?: "0")
                 )
            } ?: emptyMap(),
            ingredients = detail.ingredients?.joinToString { it.name } ?: "No ingredients listed"
        )
    } ?: return

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFDFDF5)) // Light cream background
                .verticalScroll(scrollState)
                .padding(16.dp)
                .padding(bottom = 80.dp) // Add padding for bottom bar/overlay
        ) {
            // Header Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Product Image Placeholder
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.LightGray)
                ) {
                     Text("Image", modifier = Modifier.align(Alignment.Center))
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentProduct.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                    Text(
                        text = currentProduct.description,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Surface(
                        color = Color(0xFFE74C3C), // Red color
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Layers, 
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Allergen Alert: Check Labels",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { 
                        comparisonViewModel.addProduct(currentProduct)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .onGloballyPositioned { coordinates ->
                            showcaseViewModel?.registerTarget("compare_button", coordinates)
                        },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF95D586)), // Light Green
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        tint = Color(0xFF1A1A1A)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Karşılaştır",
                        color = Color(0xFF1A1A1A),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                OutlinedButton(
                    onClick = { 
                        productViewModel.addFavorite(productId)
                    },
                    modifier = Modifier
                        .size(56.dp)
                        .onGloballyPositioned { coordinates ->
                            showcaseViewModel?.registerTarget("favorite_button", coordinates)
                        },
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(0.dp, Color.Transparent),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                    contentPadding = PaddingValues(0.dp) 
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = Color(0xFF2C3E50)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Nutritional Highlight
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().onGloballyPositioned { coordinates ->
                    showcaseViewModel?.registerTarget("product_content_section", coordinates)
                }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF388E3C), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Nutritional Highlight",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1B5E20)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "See nutrition facts below.",
                            fontSize = 14.sp,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Nutrition Facts
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nutrition Facts",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF004D40)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp, color = Color.LightGray)

                    currentProduct.nutritionFacts.forEach { (key, value) ->
                        NutritionRow(label = key, amount = value, secondaryAmount = "", percentage = "")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = Color.LightGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Ingredients List
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Ingredients List",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF004D40)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = currentProduct.ingredients,
                        fontSize = 14.sp,
                        color = Color(0xFF1A1A1A),
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            val analysisResult by productViewModel.analysisResult.collectAsState()
            
            if (!analysisResult.isNullOrEmpty()) {
                Card(
                     colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)), // Light Blue
                     shape = RoundedCornerShape(24.dp),
                     elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                     modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle, // Or a brain/AI icon if available
                                contentDescription = "AI Analysis",
                                tint = Color(0xFF1976D2)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                             Text(
                                text = "Genel Sağlık Analizi (AI)",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0D47A1)
                            )
                        }
                       
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = analysisResult ?: "",
                            fontSize = 14.sp,
                            color = Color(0xFF0D47A1),
                            lineHeight = 20.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
        
        // Comparison Overlay
        if (isOverlayVisible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { comparisonViewModel.hideOverlay() }
            )
            
            ComparisonOverlay(
                viewModel = comparisonViewModel,
                currentCategoryId = currentProduct.categoryId,
                onCompareClicked = { 
                    comparisonViewModel.analyzeAndCompare()
                    comparisonViewModel.hideOverlay()
                    navController.navigate("comparison_screen") 
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .clickable(enabled = false) {}
            )
        }
    }
}

@Composable
fun NutritionRow(label: String, amount: String, secondaryAmount: String, percentage: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1A1A1A)
        )
        Text(
            text = amount,
            modifier = Modifier.width(60.dp),
            fontSize = 16.sp,
            color = Color(0xFF1A1A1A),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
        Text(
            text = secondaryAmount,
            modifier = Modifier.width(60.dp),
            fontSize = 16.sp,
            color = Color.Gray,
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
        Text(
            text = percentage,
            modifier = Modifier.width(60.dp),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}
