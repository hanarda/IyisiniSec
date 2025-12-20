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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    val scrollState = rememberScrollState()
    val categories by viewModel.categories.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    var showSettingsMenu by remember { mutableStateOf(false) }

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
                text = "Scan & Compare 🌿",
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

        // Scan Barcode Button
        Button(
            onClick = { navController.navigate("scanner") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .shadow(8.dp, RoundedCornerShape(16.dp)),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF86EFAC), Color(0xFF15803D)) // Light Green to Dark Green
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                 Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Barcode Icon
                    Icon(
                        imageVector = Icons.Default.ViewWeek,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "SCAN BARCODE",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Categories Section
        Text(
            text = "Categories",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Text("Loading categories...", color = Color.Gray)
        } else if (error != null) {
            Text("Error: $error", color = Color.Red)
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
                text = "Your Top Picks",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Text(
                text = "View All",
                fontSize = 14.sp,
                color = Color(0xFF64748B),
                modifier = Modifier.clickable { /* TODO */ }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(3) { index ->
                ProductCard(
                    name = if (index == 0) "Creca Cophenn" else if (index == 1) "Lalcke Milk" else "Domend Migs",
                    brand = "Brand Sans",
                    color = if (index == 0) Color(0xFFFEF3C7) else if (index == 1) Color(0xFFDBEAFE) else Color(0xFFE0E7FF),
                    onClick = { navController.navigate("product_detail/1") }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Recommended for You
        Text(
            text = "Recommended for You",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(Color(0xFFE0F2FE), RoundedCornerShape(16.dp))
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Based on your preferences",
                    color = Color(0xFF334155),
                    fontSize = 14.sp
                )
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color(0xFF334155)
                )
            }
        }
        
        // Extra spacer for bottom nav
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun ProductCard(name: String, brand: String, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .height(180.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Favorite",
                    tint = Color(0xFF4ADE80), // Greenish
                    modifier = Modifier.size(16.dp)
                )
            }
            
            // Image Placeholder
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(color, RoundedCornerShape(8.dp))
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B),
                maxLines = 1
            )
            Text(
                text = brand,
                fontSize = 12.sp,
                color = Color(0xFF94A3B8)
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
                .size(60.dp)
                .background(Color(0xFFF1F5F9), CircleShape) // Light Gray Circle
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            // Placeholder for category icon/image
            // You can use Coil to load image from category.imageUrl if available
             Text(
                text = category.categoryName.take(1).uppercase(),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B)
            )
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