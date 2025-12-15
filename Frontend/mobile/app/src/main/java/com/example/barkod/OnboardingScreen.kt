package com.example.barkod

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.barkod.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(navController: NavController) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(DarkGreenStart, DarkGreenEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Language Selection (Mock)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "TR",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { /* Toggle Language */ }
                )
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                OnboardingSlide(page = page)
            }

            // Navigation Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button
                if (pagerState.currentPage > 0) {
                    IconButton(onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }

                // Indicators
                Row(
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(4) { iteration ->
                        val color = if (pagerState.currentPage == iteration) LimeGreenStart else Color.White.copy(alpha = 0.5f)
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(color)
                                .size(if (pagerState.currentPage == iteration) 12.dp else 8.dp)
                        )
                    }
                }

                // Skip / Start Button
                if (pagerState.currentPage == 3) {
                    Button(
                        onClick = { navController.navigate("register") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(LimeGreenStart, LimeGreenEnd)
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                    ) {
                        Text(
                            text = "Başlayalım",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                } else {
                    TextButton(
                        onClick = { navController.navigate("register") },
                        modifier = Modifier
                            .border(1.dp, Color.White, RoundedCornerShape(24.dp))
                            .height(40.dp)
                    ) {
                        Text(
                            text = "Atla",
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingSlide(page: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // White Overlay Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.9f)
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (page) {
                    0 -> SlideContent(
                        title = "Hoş Geldin",
                        description = "Sağlığınızı barkodla kolayca takip edin. Premium koruma, anında raporlar.",
                        subText = "Güvenli ve hızlı.",
                        icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = DarkGreenStart, modifier = Modifier.size(64.dp)) }
                    )
                    1 -> SlideContent(
                        title = "Özellikler",
                        description = "Her taramada sağlığınızı bir adım ileri taşıyın.",
                        customContent = {
                            Column(horizontalAlignment = Alignment.Start) {
                                FeatureItem("Barkod tarama ile besin analizi")
                                FeatureItem("Günlük sağlık raporu")
                                FeatureItem("Kişiselleştirilmiş öneriler")
                            }
                        }
                    )
                    2 -> SlideContent(
                        title = "Güvenlik",
                        description = "Verileriniz %100 güvende. Premium şifreleme ile korunuyor.",
                        icon = { Icon(Icons.Default.Security, contentDescription = null, tint = DarkGreenStart, modifier = Modifier.size(64.dp)) }
                    )
                    3 -> SlideContent(
                        title = "Başla",
                        description = "Hazır mısınız? Sağlığınız için kaydolun.",
                        icon = { Icon(Icons.Default.Check, contentDescription = null, tint = LimeGreenStart, modifier = Modifier.size(80.dp)) }
                    )
                }
            }
        }
    }
}

@Composable
fun SlideContent(
    title: String,
    description: String,
    subText: String? = null,
    icon: @Composable (() -> Unit)? = null,
    customContent: @Composable (() -> Unit)? = null
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (icon != null) {
            icon()
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = DarkGreenEnd
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
        
        if (subText != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subText,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        if (customContent != null) {
            Spacer(modifier = Modifier.height(16.dp))
            customContent()
        }
    }
}

@Composable
fun FeatureItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = LimeGreenEnd,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, color = Color.DarkGray)
    }
}
