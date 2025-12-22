package com.example.barkod

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.barkod.data.model.ComparisonHistoryItem
import com.example.barkod.viewmodel.ComparisonViewModel
import com.example.barkod.viewmodel.HistoryFilter
import com.example.barkod.viewmodel.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    navController: NavController,
    historyViewModel: HistoryViewModel = viewModel(),
    comparisonViewModel: ComparisonViewModel,
    showcaseViewModel: com.example.barkod.ui.showcase.ShowcaseViewModel? = null
) {
    val historyItems by historyViewModel.history.collectAsState()
    val currentFilter by historyViewModel.currentFilter.collectAsState()

    LaunchedEffect(Unit) {
        historyViewModel.loadHistory()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFDF5))
            .padding(16.dp)
            .padding(bottom = 80.dp) // Padding for bottom nav
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Geçmiş",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
                
                if (historyItems.isNotEmpty()) {
                    TextButton(onClick = { historyViewModel.clearHistory() }) {
                        Text("Tümünü Sil", color = Color.Red)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = currentFilter == HistoryFilter.ALL,
                        onClick = { historyViewModel.setFilter(HistoryFilter.ALL) },
                        label = { Text("Tümü") }
                    )
                }
                item {
                    FilterChip(
                        selected = currentFilter == HistoryFilter.DAYS_1,
                        onClick = { historyViewModel.setFilter(HistoryFilter.DAYS_1) },
                        label = { Text("Son 1 Gün") }
                    )
                }
                item {
                    FilterChip(
                        selected = currentFilter == HistoryFilter.DAYS_7,
                        onClick = { historyViewModel.setFilter(HistoryFilter.DAYS_7) },
                        label = { Text("Son 7 Gün") }
                    )
                }
                item {
                    FilterChip(
                        selected = currentFilter == HistoryFilter.DAYS_15,
                        onClick = { historyViewModel.setFilter(HistoryFilter.DAYS_15) },
                        label = { Text("Son 15 Gün") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (historyItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Bu filtreye uygun kayıt yok.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(historyItems.size) { index ->
                        val item = historyItems[index]
                        HistoryItemCard(
                            item = item,
                            onClick = {
                                comparisonViewModel.loadComparison(item.products)
                                navController.navigate("comparison_screen")
                            },
                            onDelete = {
                                historyViewModel.deleteItem(item)
                            },
                            modifier = if (index == 0) {
                                Modifier.onGloballyPositioned { coordinates ->
                                    showcaseViewModel?.registerTarget("history_card_0", coordinates)
                                }
                            } else Modifier,
                            showcaseViewModel = if (index == 0) showcaseViewModel else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryItemCard(
    item: ComparisonHistoryItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    showcaseViewModel: com.example.barkod.ui.showcase.ShowcaseViewModel? = null
) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("tr", "TR"))
    val dateString = dateFormat.format(Date(item.timestamp))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateString,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                
                IconButton(
                    onClick = { onDelete() },
                    modifier = Modifier.size(24.dp).onGloballyPositioned { coordinates ->
                         showcaseViewModel?.registerTarget("history_delete_0", coordinates)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Product images preview (circles)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((-8).dp)
            ) {
                item.products.take(3).forEach { product ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.LightGray)
                            .border(1.dp, Color.White, RoundedCornerShape(8.dp))
                    ) {
                        // Placeholder for image
                    }
                }
                
                if (item.products.size > 3) {
                     Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE0E0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+${item.products.size - 3}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
             Spacer(modifier = Modifier.height(8.dp))

             Text(
                 text = item.products.joinToString(", ") { it.name },
                 fontSize = 14.sp,
                 fontWeight = FontWeight.Medium,
                 color = Color(0xFF1A1A1A),
                 maxLines = 2,
                 overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
             )
             
             if (!item.analysisResult.isNullOrEmpty()) {
                 Spacer(modifier = Modifier.height(8.dp))
                 Text(
                     text = "AI Analizi: ${item.analysisResult}",
                     fontSize = 12.sp,
                     color = Color(0xFF4CAF50), // Greenish for AI/Health
                     lineHeight = 16.sp,
                     maxLines = 4,
                     overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                 )
             }
        }
    }
}