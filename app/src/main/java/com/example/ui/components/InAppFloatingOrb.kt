package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.InputBackground
import com.example.ui.theme.InputBorder
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.SubScreen
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InAppFloatingOrb(
    accentColor: Color,
    orbSizeDp: Float,
    isListening: Boolean,
    latestReply: String,
    onQuickAsk: (String) -> Unit,
    onToggleVoice: () -> Unit,
    onNavigateSubScreen: (SubScreen) -> Unit,
    onOpenChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var expanded by remember { mutableStateOf(false) }
    var quickInput by remember { mutableStateOf("") }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val orbPx = with(density) { orbSizeDp.dp.toPx() }

        var offsetX by remember { mutableFloatStateOf((maxWidthPx - orbPx - with(density) { 16.dp.toPx() }).coerceAtLeast(16f)) }
        var offsetY by remember { mutableFloatStateOf((maxHeightPx * 0.68f).coerceAtLeast(120f)) }

        // Dim backdrop when floating panel is expanded
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable { expanded = false },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(ObsidianCard.copy(alpha = 0.97f))
                        .border(1.5.dp, accentColor.copy(alpha = 0.75f), RoundedCornerShape(24.dp))
                        .clickable(enabled = false) {}
                        .padding(16.dp)
                        .testTag("in_app_floating_panel")
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(accentColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "MYRA FLOATING HUD",
                                    color = accentColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.4.sp
                                )
                            }

                            IconButton(
                                onClick = { expanded = false },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Floating Panel",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ObsidianBackground)
                                .border(1.dp, ObsidianCardBorder, RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = latestReply.take(220),
                                color = TextPrimary,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Ask Input
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(InputBackground)
                                .border(1.dp, InputBorder, RoundedCornerShape(16.dp))
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onToggleVoice,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice Command",
                                    tint = if (isListening) accentColor else TextSecondary
                                )
                            }

                            TextField(
                                value = quickInput,
                                onValueChange = { quickInput = it },
                                placeholder = {
                                    Text("Quick ask Gemini...", color = TextMuted, fontSize = 13.sp)
                                },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(
                                onClick = {
                                    if (quickInput.isNotBlank()) {
                                        onQuickAsk(quickInput)
                                        quickInput = ""
                                    }
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send Quick Query",
                                    tint = accentColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Quick Launch Studios",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FloatingShortcutChip("Chat", Icons.Default.AutoAwesome, accentColor) {
                                expanded = false
                                onOpenChat()
                            }
                            FloatingShortcutChip("Image AI", Icons.Default.Image, CyberBlue) {
                                expanded = false
                                onNavigateSubScreen(SubScreen.IMAGE_STUDIO)
                            }
                            FloatingShortcutChip("Voice Lab", Icons.Default.GraphicEq, accentColor) {
                                expanded = false
                                onNavigateSubScreen(SubScreen.VOICE_STUDIO)
                            }
                            FloatingShortcutChip("Maps", Icons.Default.Map, CyberBlue) {
                                expanded = false
                                onNavigateSubScreen(SubScreen.MAPS_EXPLORER)
                            }
                            FloatingShortcutChip("3D Holo", Icons.Default.ViewInAr, accentColor) {
                                expanded = false
                                onNavigateSubScreen(SubScreen.HOLOGRAM_3D)
                            }
                            FloatingShortcutChip("Game", Icons.Default.Games, CyberBlue) {
                                expanded = false
                                onNavigateSubScreen(SubScreen.CYBER_GAME)
                            }
                            FloatingShortcutChip("Overlay", Icons.Default.OpenInNew, accentColor) {
                                expanded = false
                                onNavigateSubScreen(SubScreen.FLOATING_HUB)
                            }
                        }
                    }
                }
            }
        }

        // Draggable Floating Bubble
        AnimatedVisibility(
            visible = !expanded,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                    .size(orbSizeDp.dp)
                    .shadow(14.dp, CircleShape, spotColor = accentColor)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.35f),
                                accentColor,
                                Color(0xFF4A0713)
                            )
                        )
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                    .pointerInput(maxWidthPx, maxHeightPx, orbPx) {
                        detectDragGestures(
                            onDragEnd = {
                                val mid = (maxWidthPx - orbPx) / 2f
                                val margin = 20f
                                offsetX = if (offsetX < mid) margin else (maxWidthPx - orbPx - margin).coerceAtLeast(margin)
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount.x).coerceIn(12f, (maxWidthPx - orbPx - 12f).coerceAtLeast(12f))
                            offsetY = (offsetY + dragAmount.y).coerceIn(80f, (maxHeightPx - orbPx - 120f).coerceAtLeast(80f))
                        }
                    }
                    .clickable { expanded = true }
                    .testTag("in_app_floating_orb"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "M",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "FLOAT",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingShortcutChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianBackground)
            .border(1.dp, ObsidianCardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
