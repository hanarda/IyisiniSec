package com.example.barkod

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.barkod.data.model.Product
import com.example.barkod.viewmodel.ComparisonViewModel
import com.skydoves.landscapist.glide.GlideImage
import com.skydoves.landscapist.ImageOptions
import androidx.compose.ui.layout.ContentScale

@Composable
fun ComparisonOverlay(
    viewModel: ComparisonViewModel,
    onCompareClicked: () -> Unit,
    currentCategoryId: String, // Pass the category ID for suggestions
    modifier: Modifier = Modifier
) {
    val selectedProducts by viewModel.selectedProducts.collectAsState()
    var showProductSelectionDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        color = Color.White,
        shadowElevation = 16.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Close Button
            IconButton(
                onClick = { viewModel.hideOverlay() },
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close Overlay", tint = Color.Gray)
            }

            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Karşılaştırma Listesi",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Display selected products
                    selectedProducts.forEach { product ->
                        ComparisonProductCard(
                            product = product,
                            onRemove = { viewModel.removeProduct(product) }
                        )
                    }

                    // Display Add Button if less than 3 products
                    if (selectedProducts.size < 3) {
                        AddProductCard(onClick = { showProductSelectionDialog = true })
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onCompareClicked,
                    enabled = selectedProducts.size >= 2,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2ECC71),
                        disabledContainerColor = Color.LightGray
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ürünleri Karşılaştır", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showProductSelectionDialog) {
        ProductSelectionDialog(
            viewModel = viewModel,
            categoryId = currentCategoryId,
            onDismiss = { showProductSelectionDialog = false },
            onProductSelected = { summary ->
                viewModel.addProductFromSummary(summary)
                showProductSelectionDialog = false
            }
        )
    }
}

@Composable
fun ComparisonProductCard(product: Product, onRemove: () -> Unit) {
    Box(
        modifier = Modifier
            .width(80.dp)
            .height(100.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
            ) {
                if (product.imageUrl != null) {
                    GlideImage(
                        imageModel = { product.imageUrl },
                        modifier = Modifier.fillMaxSize(),
                        imageOptions = ImageOptions(
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.Center
                        ),
                        loading = {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            }
                        },
                        failure = {
                            Text(
                                text = product.name.take(1),
                                modifier = Modifier.align(Alignment.Center),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                } else {
                    Text(
                        text = product.name.take(1),
                        modifier = Modifier.align(Alignment.Center),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = product.name,
                fontSize = 12.sp,
                maxLines = 1,
                color = Color(0xFF1A1A1A)
            )
        }

        // Remove Button (X)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 4.dp, y = (-4).dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.Red)
                .clickable { onRemove() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun AddProductCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(80.dp)
            .height(100.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF5F5F5)) // Grey card
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add Product",
            tint = Color.Gray,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
fun ProductSelectionDialog(
    viewModel: ComparisonViewModel,
    categoryId: String,
    onDismiss: () -> Unit,
    onProductSelected: (com.example.barkod.data.model.ProductSummary) -> Unit
) {
    val suggestedProducts by viewModel.suggestedProducts.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(categoryId) {
        viewModel.getProductsForCategory(categoryId)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth().height(400.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Ürün Seç",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                         CircularProgressIndicator()
                    }
                } else if (suggestedProducts.isEmpty()) {
                     Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                         Text("Bu kategoride karşılaştırılacak başka ürün bulunamadı.", color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                } else {
                    LazyColumn {
                        items(suggestedProducts) { product ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onProductSelected(product) }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                ) {
                                    if (product.primaryImageUrl != null) {
                                        GlideImage(
                                            imageModel = { product.primaryImageUrl },
                                            modifier = Modifier.fillMaxSize(),
                                            imageOptions = ImageOptions(
                                                contentScale = ContentScale.Crop,
                                                alignment = Alignment.Center
                                            )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = product.productName, fontWeight = FontWeight.Bold)
                                    product.brandName?.let {
                                        Text(text = it, fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                            }
                            HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
                ) {
                    Text("İptal", color = Color.Black)
                }
            }
        }
    }
}
