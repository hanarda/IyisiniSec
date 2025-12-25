package com.example.barkod

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.barkod.viewmodel.ProductViewModel
import com.example.barkod.data.model.ProductSummary
import com.skydoves.landscapist.glide.GlideImage
import com.skydoves.landscapist.ImageOptions
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import android.util.Log
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import android.graphics.drawable.Drawable
import androidx.compose.runtime.remember

@Composable
fun ProductListScreen(
    navController: NavController,
    categoryId: String,
    viewModel: ProductViewModel,
    showcaseViewModel: com.example.barkod.ui.showcase.ShowcaseViewModel? = null
) {
    val products by viewModel.productList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val childCategories by viewModel.childCategories.collectAsState()

    LaunchedEffect(categoryId) {
        viewModel.getProductsByCategory(categoryId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(top = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        Text(
            text = "Ürünler",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Child Categories Row (Recursive Navigation)
        if (childCategories.isNotEmpty()) {
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                contentPadding = PaddingValues(end = 16.dp)
            ) {
                items(childCategories.size) { index ->
                    val category = childCategories[index]
                    Surface(
                        modifier = Modifier.clickable { 
                            navController.navigate("product_list/${category.id}") 
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        shadowElevation = 1.dp
                    ) {
                        Text(
                            text = category.categoryName,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF4CAF50))
            }
        } else if (error != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Hata: $error", color = Color.Red)
            }
        } else if (products.isEmpty() && childCategories.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Bu kategoride ürün bulunamadı.", color = Color.Gray)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(products.size) { index ->
                    val product = products[index]
                    ProductListItem(
                        product = product,
                        onClick = { navController.navigate("product_detail/${product.id}") },
                        modifier = if (index == 0) {
                            LaunchedEffect(product.id) {
                                showcaseViewModel?.updateFirstProductId(product.id)
                            }
                            Modifier.onGloballyPositioned { coordinates ->
                                showcaseViewModel?.registerTarget("product_card_0", coordinates)
                            }
                        } else Modifier
                    )
                }
            }
        }
    }
}

@Composable
fun ProductListItem(
    product: ProductSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            if (product.primaryImageUrl != null) {
                Log.d("ProductListItem", "→ Attempting to load: ${product.primaryImageUrl}")

                GlideImage(
                    imageModel = { product.primaryImageUrl },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color(0xFFE2E8F0), RoundedCornerShape(8.dp)),
                    requestBuilder = {
                        Glide.with(context)
                            .asDrawable()
                            .apply(
                                RequestOptions()
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .centerCrop()
                                    .timeout(60000)
                            )
                            .listener(object : RequestListener<Drawable> {
                                override fun onLoadFailed(
                                    e: GlideException?,
                                    model: Any?,
                                    target: Target<Drawable>,
                                    isFirstResource: Boolean
                                ): Boolean {
                                    Log.e("GlideError", "====================================")
                                    Log.e("GlideError", "=== DETAILED IMAGE LOAD FAILURE ===")
                                    Log.e("GlideError", "====================================")
                                    Log.e("GlideError", "URL: $model")
                                    Log.e("GlideError", "Product: ${product.productName}")
                                    Log.e("GlideError", "Product ID: ${product.id}")
                                    Log.e("GlideError", "Is First Resource: $isFirstResource")

                                    // Log all root causes with details
                                    e?.logRootCauses("GlideError")

                                    // Additional detailed logging
                                    Log.e("GlideError", "--- Exception Message ---")
                                    Log.e("GlideError", e?.message ?: "No message")

                                    Log.e("GlideError", "--- All Causes ---")
                                    e?.causes?.forEachIndexed { index, cause ->
                                        Log.e("GlideError", "Cause #$index: ${cause.javaClass.name}")
                                        Log.e("GlideError", "  Message: ${cause.message}")
                                        cause.printStackTrace()
                                    }

                                    Log.e("GlideError", "====================================")
                                    return false
                                }

                                override fun onResourceReady(
                                    resource: Drawable,
                                    model: Any,
                                    target: Target<Drawable>?,
                                    dataSource: DataSource,
                                    isFirstResource: Boolean
                                ): Boolean {
                                    Log.d("GlideSuccess", "✓ Successfully loaded: $model")
                                    Log.d("GlideSuccess", "  Data source: $dataSource")
                                    Log.d("GlideSuccess", "  Product: ${product.productName}")
                                    return false
                                }
                            })
                    },
                    imageOptions = ImageOptions(
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.Center
                    ),
                    loading = {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.Gray
                            )
                        }
                    },
                    failure = {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BrokenImage,
                                    contentDescription = "Image load failed",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Yüklenemedi",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color(0xFFE2E8F0), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Görsel Yok", color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.productName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B),
                maxLines = 2
            )

            product.brandName?.let {
                Text(
                    text = it,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}