package com.example.barkod

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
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

    // State for bottom bar animation
    var isBottomBarVisible by remember { mutableStateOf(true) }
    
    // Nested scroll connection to detect scroll direction
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -10) { // Scrolling down
                    isBottomBarVisible = false
                } else if (available.y > 10) { // Scrolling up
                    isBottomBarVisible = true
                }
                return Offset.Zero
            }
        }
    }

    // Animations
    val bottomPadding by animateDpAsState(
        targetValue = if (isBottomBarVisible) 24.dp else 0.dp,
        label = "BottomPaddingAnimation"
    )
    
    val cornerRadius by animateDpAsState(
        targetValue = if (isBottomBarVisible) 50.dp else 0.dp,
        label = "CornerRadiusAnimation"
    )
    
    val horizontalPadding by animateDpAsState(
        targetValue = if (isBottomBarVisible) 24.dp else 0.dp,
        label = "HorizontalPaddingAnimation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            // No bottomBar or floatingActionButton here, managed manually
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("home") { HomeScreen(navController) }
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
                composable("product_detail") { ProductScreen(navController) }
            }
        }

        // Custom Floating Bottom Navigation Bar
        BottomNavigationBar(
            navController = navController,
            currentDestination = currentRoute,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomPadding, start = horizontalPadding, end = horizontalPadding),
            cornerRadius = cornerRadius
        )
    }
}