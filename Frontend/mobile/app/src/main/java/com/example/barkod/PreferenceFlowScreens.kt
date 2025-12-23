package com.example.barkod

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.barkod.viewmodel.PreferenceViewModel
import com.example.barkod.viewmodel.AuthViewModel
import com.example.barkod.ui.theme.*

@Composable
fun PreferenceQuestionScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    title: String,
    question: String,
    onYes: () -> Unit,
    onNo: () -> Unit,
    currentStep: Int = 0,
    yesLabel: String = "Evet",
    yesDescription: String = "Tıbbi bir durumum var",
    yesIcon: ImageVector = Icons.Default.Favorite,
    yesIconColor: Color = Color(0xFFFF7B5F),
    noLabel: String = "Hayır",
    noDescription: String = "Herhangi bir durumum yok",
    noIcon: ImageVector = Icons.Default.Face,
    noIconColor: Color = Color(0xFF39CC4A),
    visual: @Composable () -> Unit = { MedicalKitVisual() }
) {
    var selectedOption by remember { mutableStateOf<Boolean?>(null) }
    val authState by authViewModel.authState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StepProgressIndicator(currentStep = currentStep, totalSteps = 4)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = question,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(48.dp))

        visual()

        Spacer(modifier = Modifier.height(48.dp))

        OptionCard(
            title = yesLabel,
            description = yesDescription,
            icon = yesIcon,
            iconColor = yesIconColor,
            isSelected = selectedOption == true,
            onClick = { selectedOption = true }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OptionCard(
            title = noLabel,
            description = noDescription,
            icon = noIcon,
            iconColor = noIconColor,
            isSelected = selectedOption == false,
            onClick = { selectedOption = false }
        )

        Spacer(modifier = Modifier.weight(1f))

        OnboardingButton(
            text = "Devam Et",
            onClick = {
                if (selectedOption == true) onYes()
                else if (selectedOption == false) onNo()
            },
            enabled = authState !is com.example.barkod.util.Resource.Loading
        )
    }
}

@Composable
fun MedicalKitVisual() {
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(CircleShape)
            .background(VibrantGreen.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(VibrantGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = Color.White
            )
        }
        Box(Modifier.align(Alignment.TopEnd).padding(16.dp).size(12.dp).clip(CircleShape).background(VibrantGreen))
        Box(Modifier.align(Alignment.BottomStart).padding(24.dp).size(8.dp).clip(CircleShape).background(Color(0xFF8ECAE6)))
    }
}

@Composable
fun DietaryVisual() {
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(CircleShape)
            .background(Color(0xFFFFB703).copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFB703)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Restaurant,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = Color.White
            )
        }
        Box(Modifier.align(Alignment.TopStart).padding(16.dp).size(12.dp).clip(CircleShape).background(Color(0xFFFFB703)))
        Box(Modifier.align(Alignment.BottomEnd).padding(24.dp).size(8.dp).clip(CircleShape).background(Color(0xFF2196F3)))
    }
}

@Composable
fun OptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    iconColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) VibrantGreen else Color.LightGray.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) VibrantGreen.copy(alpha = 0.05f) else Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = description, color = Color.Gray, fontSize = 14.sp)
            }
            
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = VibrantGreen)
            )
        }
    }
}

@Composable
fun PreferenceSelectionScreen(
    navController: NavController,
    viewModel: PreferenceViewModel,
    authViewModel: AuthViewModel,
    type: Int, // 0 for Disease, 1 for Dietary
    title: String,
    description: String = "Size en uygun planı oluşturmak için lütfen geçerli olan durumları işaretleyin.",
    onContinue: () -> Unit
) {
    val preferences by viewModel.allPreferences.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()
    val filteredPrefs = preferences.filter { it.type == type }
    val isLoading by viewModel.isLoading.collectAsState()
    val authState by authViewModel.authState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Custom Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = if (type == 0) "Hastalıklar" else "Diyet Tercihi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onContinue) {
                Text("Atla", color = VibrantGreen, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            if (isLoading) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = VibrantGreen)
                }
            } else {
                FlowRow(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    filteredPrefs.forEach { pref ->
                        val isSelected = selectedIds.contains(pref.id)
                        PreferenceChip(
                            name = pref.name,
                            isSelected = isSelected,
                            icon = getIconForPreference(pref.name),
                            onClick = { viewModel.toggleSelection(pref.id) }
                        )
                    }
                }
            }

            OnboardingButton(
                text = "Seçimi Onayla",
                onClick = onContinue,
                modifier = Modifier.padding(vertical = 24.dp),
                showArrow = false,
                enabled = authState !is com.example.barkod.util.Resource.Loading
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = { content() }
    )
}

@Composable
fun PreferenceChip(
    name: String,
    isSelected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = if (isSelected) VibrantGreen else Color.White,
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
        shadowElevation = if (isSelected) 4.dp else 0.dp,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else Color.Black,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = name,
                color = if (isSelected) Color.White else Color.Black,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

fun getIconForPreference(name: String): ImageVector {
    return when (name.lowercase()) {
        "vegan" -> Icons.Default.Eco
        "vejetaryen" -> Icons.Default.Spa
        "ketojenik" -> Icons.Default.Bolt
        "glutensiz" -> Icons.Default.Grain
        "paleo" -> Icons.Default.SoupKitchen
        "laktozsuz" -> Icons.Default.WaterDrop
        "pesketaryen" -> Icons.Default.SetMeal
        "aralıklı oruç" -> Icons.Default.Timer
        else -> Icons.Default.Check
    }
}
