package com.example.barkod

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.barkod.ui.theme.*
import com.example.barkod.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(navController: NavController, authViewModel: AuthViewModel) {
    val pages = listOf(
        OnboardingPageData(
            tag = "HOŞ GELDİNİZ",
            titlePart1 = "Sağlıklı yaşam için ",
            titlePart2 = "sağlıklı tüketin",
            description = "Barkod taratın ve ürünlerin içeriğini öğrenin. Beslenme hedeflerinize uygun seçimler yapın.",
            buttonText = "Başlayın",
            themeColor = VibrantGreen
        ),
        OnboardingPageData(
            tag = null,
            titlePart1 = "Ürün ",
            titlePart2 = "Karşılaştırma",
            description = "İki ürünü yan yana koyun, protein, şeker ve içerik değerlerini analiz ederek en sağlıklı seçimi yapın.",
            buttonText = "Sağlığımı İnşa Et",
            themeColor = VibrantGreen
        ),
        OnboardingPageData(
            tag = null,
            titlePart1 = "Yapay zeka analizleriyle ",
            titlePart2 = "kişiselleştirilmiş rehberlik alın",
            description = "Beslenme alışkanlıklarınız ve tıbbi geçmişiniz yapay zeka tarafından analiz edilir. Size en uygun diyet planı saniyeler içinde hazırlanır.",
            buttonText = "Devam Et",
            themeColor = AIBlue
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val currentPage = pages[pagerState.currentPage]
    val authState by authViewModel.authState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(bottom = 32.dp)
    ) {
        // Top Bar with Skip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = {
                navController.navigate("disease_question") {
                    popUpTo("onboarding") { inclusive = true }
                }
            }) {
                Text(
                    text = if (pagerState.currentPage == 2) "Atla" else "Geç",
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            OnboardingSlide(page = pages[page], index = page)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StepProgressIndicator(
                currentStep = pagerState.currentPage,
                totalSteps = pages.size,
                color = currentPage.themeColor
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            OnboardingButton(
                text = currentPage.buttonText,
                onClick = {
                    if (pagerState.currentPage < pages.size - 1) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        navController.navigate("disease_question") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                color = currentPage.themeColor,
                enabled = authState !is com.example.barkod.util.Resource.Loading
            )
        }
    }
}

@Composable
fun OnboardingSlide(page: OnboardingPageData, index: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp)) // Small top cushion

        // Illustration Box - Slightly smaller and constrained
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .aspectRatio(1.1f)
                .clip(RoundedCornerShape(48.dp))
                .background(LightGrayBg.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            when (index) {
                0 -> ScannerIllustration()
                1 -> ComparisonIllustration()
                2 -> AIIllustration()
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (page.tag != null) {
            Text(
                text = page.tag,
                color = page.themeColor,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Text(
            text = buildAnnotatedString {
                append(page.titlePart1)
                withStyle(SpanStyle(color = page.themeColor)) {
                    append(page.titlePart2)
                }
            },
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 36.sp,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = Color.Gray,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.weight(1f)) // Push everything up
    }
}

@Composable
fun ScannerIllustration() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .border(4.dp, VibrantGreen.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.DocumentScanner,
                contentDescription = null,
                modifier = Modifier.size(100.dp),
                tint = VibrantGreen.copy(alpha = 0.5f)
            )
            // Red Line
            Divider(color = Color.Red, thickness = 2.dp, modifier = Modifier.fillMaxWidth(0.8f))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Surface(
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
            color = Color.White
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = VibrantGreen, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ürün İçeriğini Tara", color = VibrantGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun ComparisonIllustration() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Card (Red/Low)
        Card(
            modifier = Modifier.width(130.dp).padding(4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(50.dp).clip(CircleShape).background(Color(0xFFFDE8E8)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.BreakfastDining, contentDescription = null, tint = Color.LightGray)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Düşük", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Divider(color = Color.LightGray.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Protein", fontSize = 10.sp, color = Color.Gray)
                    Text("2g", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // Right Card (Green/High)
        Card(
            modifier = Modifier.width(140.dp).padding(4.dp).border(2.dp, VibrantGreen, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(60.dp).clip(CircleShape).background(VibrantGreen.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Spa, contentDescription = null, tint = VibrantGreen)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Mükemmel", color = VibrantGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Divider(color = Color.LightGray.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Protein", fontSize = 10.sp, color = Color.Gray)
                    Text("20g", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = VibrantGreen)
                }
            }
        }
    }
}

@Composable
fun AIIllustration() {
    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape)
                .background(AIBlue.copy(alpha = 0.1f))
        )
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(AIBlue, Color.Black),
                        radius = 300f
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(80.dp), tint = AIBlue.copy(alpha = 0.8f))
        }
        // Sparkle Tag
        Surface(
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-10).dp, y = (-10).dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.padding(8.dp).size(24.dp), tint = AIBlue)
        }
    }
}

data class OnboardingPageData(
    val tag: String?,
    val titlePart1: String,
    val titlePart2: String,
    val description: String,
    val buttonText: String,
    val themeColor: Color
)
