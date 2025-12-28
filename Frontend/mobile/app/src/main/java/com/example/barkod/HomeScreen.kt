package com.example.barkod

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.barkod.data.model.ParentCategories
import androidx.navigation.NavController

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: com.example.barkod.viewmodel.HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    showcaseViewModel: com.example.barkod.ui.showcase.ShowcaseViewModel? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferenceManager = remember { com.example.barkod.data.PreferenceManager(context) }
    
    val favoritesViewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.example.barkod.viewmodel.FavoritesViewModel>(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return com.example.barkod.viewmodel.FavoritesViewModel(preferenceManager) as T
            }
        }
    )

    val scrollState = rememberScrollState()
    val categories by viewModel.categories.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    val favoriteProducts by favoritesViewModel.favoriteProducts.collectAsState()
    val isFavoritesLoading by favoritesViewModel.isLoading.collectAsState()

    var showSettingsMenu by remember { mutableStateOf(false) }

    val shoppingTips = remember {
        listOf(
            "Markete aç gitmemeniz cebiniz açısından iyi olur.",
            "Kavanoz kapağı şişmiş ürünlerin vakumu bozulmuş olabilir.",
            "Dondurulmuş gıdalardaki karlanma, ürünün çözülüp tekrar donduğunu gösterir.",
            "Son kullanma tarihini kontrol etmeden hiçbir ürünü sepetinize atmayın.",
            "Alışveriş sonrası fişinizi kontrol etmeyi unutmayın.",
            "Mevsim dışı sebze ve meyveler hem daha pahalı hem de daha az lezzetlidir.",
            "Alt raflardaki ürünler genellikle daha uygun fiyatlıdır.",
            "Birim fiyatı kontrol ederek gerçekte hangi ürünün daha hesaplı olduğunu anlayabilirsiniz.",
            "Liste yaparak giderseniz gereksiz harcamaların önüne geçersiniz.",
            "Paketi hasar görmüş veya yırtılmış ürünleri almaktan kaçının.",
            "Kampanyalı ürünleri alırken gerçekten ihtiyacınız olup olmadığını sorgulayın.",
            "Taze balık alırken solungaçlarının kırmızı ve gözlerinin parlak olmasına dikkat edin.",
            "Yumurta alırken kırık veya çatlak olup olmadığını mutlaka kontrol edin.",
            "Süt ürünlerini alışverişin en sonunda alarak soğuk zinciri koruyun.",
            "Hazır soslar yerine taze malzemelerle kendi sosunuzu yapmayı deneyin."
        )
    }
    val randomTip = remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        favoritesViewModel.loadFavorites()
        randomTip.value = shoppingTips.random()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Okut & Kıyasla 🌿",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E3A8A) // Dark Blueish
            )
            
            Box {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color(0xFF64748B),
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFFF1F5F9), CircleShape)
                        .padding(4.dp)
                        .clickable { showSettingsMenu = true }
                        .onGloballyPositioned { coordinates ->
                            showcaseViewModel?.registerTarget("settings_button", coordinates)
                        }
                )
                
                DropdownMenu(
                    expanded = showSettingsMenu,
                    onDismissRequest = { showSettingsMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Tanıtımı Tekrarla") },
                        onClick = {
                            showSettingsMenu = false
                            showcaseViewModel?.forceStartTour()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Scan Barcode Button
        Button(
            onClick = { navController.navigate("scanner") },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .shadow(8.dp, RoundedCornerShape(24.dp)),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF2ECC71), Color(0xFF27AE60))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                 Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ViewWeek,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "BARKOD OKUT",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Shopping Tip Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDCFCE7))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = Color(0xFFBBF7D0)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = Color(0xFF166534),
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Alışveriş İpucu",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF166534)
                    )
                    Text(
                        text = randomTip.value,
                        fontSize = 14.sp,
                        color = Color(0xFF14532D),
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Categories Section
        Text(
            text = "Kategoriler",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Text("Kategoriler yükleniyor...", color = Color.Gray)
        } else if (error != null) {
            Text("Hata: $error", color = Color.Red)
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(categories) { category ->
                    val isSut = category.categoryName.contains("süt", ignoreCase = true) || category.categoryName.contains("milk", ignoreCase = true)
                    CategoryCard(
                        category = category, 
                        onClick = { navController.navigate("product_list/${category.id}") },
                        modifier = if (isSut) {
                            LaunchedEffect(category.id) {
                                showcaseViewModel?.updateSutCategoryId(category.id)
                            }
                            Modifier.onGloballyPositioned { coordinates ->
                                showcaseViewModel?.registerTarget("category_card_sut", coordinates)
                            }
                        } else Modifier
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Your Top Picks
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Favorilerin",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Text(
                text = "Hepsini Gör",
                fontSize = 14.sp,
                color = Color(0xFF64748B),
                modifier = Modifier.clickable { navController.navigate("favorites") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isFavoritesLoading && favoriteProducts.isEmpty()) {
            androidx.compose.material3.CircularProgressIndicator(color = Color(0xFF2ECC71), modifier = Modifier.padding(16.dp))
        } else if (favoriteProducts.isEmpty()) {
             Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color(0xFFF1F5F9), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Henüz favori ürününüz yok.", color = Color.Gray, fontSize = 14.sp)
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(favoriteProducts.take(3)) { product ->
                    ProductCard(
                        name = product.productName,
                        brand = product.brandName,
                        imageUrl = product.primaryImageUrl,
                        onClick = { navController.navigate("product_detail/${product.id}") }
                    )
                }
            }
        }

        // Extra spacer for bottom nav
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun ProductCard(name: String, brand: String, imageUrl: String? = null, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(160.dp) // Slightly wider for GlideImage
            .height(220.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF8FAFC)),
                contentAlignment = Alignment.Center
            ) {
                if (!imageUrl.isNullOrEmpty()) {
                    com.skydoves.landscapist.glide.GlideImage(
                        imageModel = { imageUrl },
                        modifier = Modifier.fillMaxSize(),
                        imageOptions = com.skydoves.landscapist.ImageOptions(
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                            alignment = Alignment.Center
                        ),
                        loading = {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                androidx.compose.material3.CircularProgressIndicator(color = Color(0xFF2ECC71).copy(alpha = 0.5f), strokeWidth = 2.dp)
                            }
                        }
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Fastfood,
                        contentDescription = null,
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(40.dp)
                    )
                }
                
                // Favorite Heart Overlay
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(28.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.9f),
                    shadowElevation = 2.dp
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = Color(0xFF2ECC71),
                        modifier = Modifier
                            .padding(6.dp)
                            .size(16.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Text(
                text = brand,
                fontSize = 12.sp,
                color = Color(0xFF94A3B8),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CategoryCard(category: ParentCategories, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .width(80.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .shadow(elevation = 2.dp, shape = CircleShape)
                .background(Color.White, CircleShape)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!category.imageUrl.isNullOrEmpty()) {
                com.skydoves.landscapist.glide.GlideImage(
                    imageModel = { category.imageUrl },
                    modifier = Modifier.fillMaxSize(),
                    imageOptions = com.skydoves.landscapist.ImageOptions(
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        alignment = Alignment.Center
                    ),
                    loading = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color(0xFF2ECC71).copy(alpha = 0.5f),
                                strokeWidth = 2.dp
                            )
                        }
                    },
                    failure = {
                        Text(
                            text = category.categoryName.take(1).uppercase(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B)
                        )
                    }
                )
            } else {
                 Text(
                    text = category.categoryName.take(1).uppercase(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = category.categoryName,
            fontSize = 12.sp,
            color = Color(0xFF334155),
            maxLines = 1,
            fontWeight = FontWeight.Medium
        )
    }
}