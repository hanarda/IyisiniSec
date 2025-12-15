package com.example.barkod

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.barkod.viewmodel.ComparisonViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparisonScreen(navController: NavController, viewModel: ComparisonViewModel) {
    val selectedProducts by viewModel.selectedProducts.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Karşılaştırma", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                // Header Row (Product Names)
                Row(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.width(100.dp)) // Space for labels
                    selectedProducts.forEach { product ->
                        Text(
                            text = product.name,
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Divider()

                // Nutrition Rows
                ComparisonRow(label = "Kalori", products = selectedProducts) { it.nutritionFacts["Calories"] ?: "-" }
                ComparisonRow(label = "Yağ", products = selectedProducts) { it.nutritionFacts["Fat"] ?: "-" }
                ComparisonRow(label = "Protein", products = selectedProducts) { it.nutritionFacts["Protein"] ?: "-" }
                ComparisonRow(label = "Lif", products = selectedProducts) { it.nutritionFacts["Fiber"] ?: "-" }
                ComparisonRow(label = "Şeker", products = selectedProducts) { it.nutritionFacts["Sugar"] ?: "-" }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text("İçindekiler", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(vertical = 8.dp))
                selectedProducts.forEach { product ->
                     Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                     ) {
                         Column(modifier = Modifier.padding(12.dp)) {
                             Text(text = product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                             Text(text = product.ingredients, fontSize = 12.sp, color = Color.Gray)
                         }
                     }
                }
            }
        }
    }
}

@Composable
fun ComparisonRow(
    label: String,
    products: List<com.example.barkod.data.model.Product>,
    valueExtractor: (com.example.barkod.data.model.Product) -> String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.width(100.dp),
            fontWeight = FontWeight.SemiBold,
            color = Color.Gray,
            fontSize = 14.sp
        )
        products.forEach { product ->
            Text(
                text = valueExtractor(product),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
    Divider(color = Color.LightGray, thickness = 0.5.dp)
}
