package com.example.barkod

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.FabPosition
import androidx.compose.ui.draw.shadow
import com.example.barkod.BottomNavigationBar
import com.example.barkod.FavoritesScreen
import com.example.barkod.HistoryScreen
import com.example.barkod.HomeScreen
import com.example.barkod.IngredientsCaptureScreen
import com.example.barkod.IngredientsDisplayScreen
import com.example.barkod.ProfileScreen
import com.example.barkod.ui.theme.BarkodTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BarkodTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val currentBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry.value?.destination?.route

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController, currentDestination = currentRoute)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("scanner") },
                containerColor = Color(0xFF2ECC71),
                contentColor = Color.White,
                modifier = Modifier
                    .size(72.dp)
                    .offset(y = 32.dp)
                    .shadow(elevation = 4.dp, shape = CircleShape),
                shape = CircleShape
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = "Barkod Okuma",
                    modifier = Modifier
                        .size(28.dp)
                        .offset { IntOffset(0, -4) }
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center,
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") { HomeScreen() }
            composable("favorites") { FavoritesScreen() }
            composable("history") { HistoryScreen() }
            composable("profile") { ProfileScreen() }
            composable("scanner") { BarcodeScannerScreen(navController = navController) }
            composable("ingredients_capture/{barcode}") { backStackEntry ->
                val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
                IngredientsCaptureScreen(barcode, navController)
            }
            composable("ingredients_display/{barcode}") { backStackEntry ->
                val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
                IngredientsDisplayScreen(barcode, navController)
            }
        }
    }
}