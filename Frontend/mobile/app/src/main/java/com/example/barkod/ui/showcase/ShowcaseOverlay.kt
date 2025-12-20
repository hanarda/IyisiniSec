package com.example.barkod.ui.showcase

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ShowcaseOverlay(
    viewModel: ShowcaseViewModel
) {
    val currentStepIndex by viewModel.currentStepIndex.collectAsState()
    val isTourActive by viewModel.isTourActive.collectAsState()
    val targets by viewModel.showcaseManager.targets.collectAsState()

    if (!isTourActive || currentStepIndex == -1) return

    val currentStep = viewModel.steps[currentStepIndex]
    val targetInfo = targets[currentStep.targetKey]

    // Full screen overlay logic
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            // We consciously choose NOT to absorb clicks on the root box if we want the user
            // to potentially interact with the app, BUT standard tours usually block interaction.
            // "Make it clickable" likely refers to the tooltip controls or the fact it was broken/offscreen.
            // We'll keep the absorbent click listener to prevent accidental clicks on background.
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { /* Absorb clicks on the dimmed background */ }
    ) {
        val screenHeight = constraints.maxHeight
        val screenWidth = constraints.maxWidth

        if (targetInfo == null) {
             // Target waiting mode
             Canvas(modifier = Modifier.fillMaxSize().graphicsLayer(alpha = 0.99f)) {
                drawRect(Color.Black.copy(alpha = 0.5f))
             }
             Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                 Column(horizontalAlignment = Alignment.CenterHorizontally) {
                     CircularProgressIndicator(color = Color.White)
                     Spacer(modifier = Modifier.height(16.dp))
                     Text("Hedef aranıyor...", color = Color.White)
                     Spacer(modifier = Modifier.height(32.dp))
                     Button(
                         onClick = { viewModel.skipTour() },
                         colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f))
                     ) {
                         Text("Turu İptal Et")
                     }
                 }
            }
        } else {
            // Target found mode
            
            // 1. Dimmed Background with Cutout
            Canvas(modifier = Modifier.fillMaxSize().graphicsLayer(alpha = 0.99f)) {
                drawRect(Color.Black.copy(alpha = 0.7f))
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(targetInfo.rect.left, targetInfo.rect.top),
                    size = Size(targetInfo.rect.width, targetInfo.rect.height),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                    blendMode = BlendMode.Clear
                )
            }

            // 2. Tooltip (Manually placed using Layout to know its size and clamp it)
            androidx.compose.ui.layout.Layout(
                content = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = currentStep.title,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1A1A)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentStep.description,
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { viewModel.skipTour() }) {
                                        Text("Atla", color = Color.Gray)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { viewModel.nextStep() },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2ECC71)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(if (currentStepIndex == viewModel.steps.size - 1) "Bitir" else "Sonraki")
                                    }
                                }
                            }
                        }
                    }
                }
            ) { measurables, childConstraints ->
                    val placeable = measurables.first().measure(childConstraints)
                    val padding = 16.dp.toPx()
                    val tooltipHeight = placeable.height
                    
                    // Calculate Y position
                    val targetTop = targetInfo.rect.top
                    val targetBottom = targetInfo.rect.bottom
                    
                    var yPos = 0
                    
                    // Default logic
                    if (currentStep.arrowPosition == ArrowPosition.BOTTOM) {
                        // Place ABOVE the target (e.g. FAB)
                        // Ideal: targetTop - height - padding
                        yPos = (targetTop - tooltipHeight - padding).toInt()
                    } else {
                        // Place BELOW the target (e.g. Top element)
                        yPos = (targetBottom + padding).toInt()
                    }

                    // Safety Clamping: Ensure it stays fully on screen
                    // Minimal Y = padding
                    // Maximal Y = screenHeight - tooltipHeight - padding
                    val minY = padding.toInt()
                    val maxY = (screenHeight - tooltipHeight - padding).toInt()
                    
                    // If the screen is too small, maxY might be < minY. Handle gracefully.
                    val safeMaxY = maxOf(minY, maxY)
                    
                    yPos = yPos.coerceIn(minY, safeMaxY)

                    layout(childConstraints.maxWidth, childConstraints.maxHeight) {
                        placeable.placeRelative(x = 0, y = yPos)
                    }
            }
        }
    }
}
