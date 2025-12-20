package com.example.barkod

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNavigationBar(
    navController: NavController,
    currentDestination: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 0.dp,
    showcaseViewModel: com.example.barkod.ui.showcase.ShowcaseViewModel? = null
) {
    val items = listOf(
        NavItem("home", "Ana Sayfa", Icons.Default.Home),
        NavItem("favorites", "Favoriler", Icons.Default.Favorite),
        NavItem("history", "Geçmiş", Icons.Default.History),
        NavItem("profile", "Profil", Icons.Default.Person)
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Surface(
        modifier = modifier
            .fillMaxWidth() // Ensure it fills width when padding is 0
            .height(65.dp) // Reduced height
            .shadow(elevation = 16.dp, shape = RoundedCornerShape(cornerRadius)),
        color = Color.White,
        shape = RoundedCornerShape(cornerRadius),
        tonalElevation = 8.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Side Items
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    items.take(2).forEach { item ->
                        BottomNavItem(
                            item = item,
                            isSelected = currentRoute == item.route,
                            onItemClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId)
                                    launchSingleTop = true
                                }
                            },
                            modifier = if (item.route == "favorites") {
                                Modifier.onGloballyPositioned { coordinates ->
                                    showcaseViewModel?.registerTarget("favorites_tab", coordinates)
                                }
                            } else Modifier
                        )
                    }
                }

                // Spacer for FAB
                Spacer(modifier = Modifier.size(60.dp)) // Reduced spacer

                // Right Side Items
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    items.takeLast(2).forEach { item ->
                        BottomNavItem(
                            item = item,
                            isSelected = currentRoute == item.route,
                            onItemClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId)
                                    launchSingleTop = true
                                }
                            },
                            modifier = if (item.route == "history") {
                                Modifier.onGloballyPositioned { coordinates ->
                                    showcaseViewModel?.registerTarget("history_tab", coordinates)
                                }
                            } else Modifier
                        )
                    }
                }
            }

            // Integrated FAB
            FloatingActionButton(
                onClick = { navController.navigate("scanner") },
                containerColor = Color(0xFF2ECC71), // Striking Green
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(56.dp) // Reduced FAB size
                    .shadow(elevation = 8.dp, shape = CircleShape)
                    .onGloballyPositioned { coordinates ->
                        showcaseViewModel?.registerTarget("scanner_button", coordinates)
                    },
                shape = CircleShape
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = "Barkod Okuma",
                    modifier = Modifier.size(28.dp) // Reduced icon size
                )
            }
        }
    }
}

@Composable
fun BottomNavItem(
    item: NavItem,
    isSelected: Boolean,
    onItemClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onItemClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.title,
            tint = if (isSelected) Color(0xFF2ECC71) else Color(0xFF9E9E9E),
            modifier = Modifier.size(24.dp) // Reduced size
        )
    }
}

data class NavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)