package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stream
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AuraSignature
import com.example.model.LauncherCoreTheme
import com.example.ui.components.GlassCard
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MyraUiState
import com.example.viewmodel.MyraViewModel
import com.example.viewmodel.SubScreen

@Composable
fun AuraControlScreen(
    viewModel: MyraViewModel,
    uiState: MyraUiState,
    onBack: () -> Unit,
    onNavigateOrbCustomization: () -> Unit
) {
    val aura = uiState.auraSettings

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .testTag("aura_control_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Header (Screenshot 3/8 replica)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("aura_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "AURA CONTROL",
                        color = CrimsonPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Section: Visual Identity
                Text(
                    text = "Visual Identity",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Launcher Core Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    backgroundColor = ObsidianCard,
                    borderColor = ObsidianCardBorder
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.RadioButtonChecked,
                                contentDescription = "Core",
                                tint = CrimsonPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Launcher Core",
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Select your unique app identity",
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // 3 selectable core icons (Default, Aura Red, Midnight)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            LauncherCoreItem(
                                theme = LauncherCoreTheme.DEFAULT,
                                isSelected = aura.launcherCore == LauncherCoreTheme.DEFAULT,
                                onClick = { viewModel.updateAuraSettings { it.copy(launcherCore = LauncherCoreTheme.DEFAULT) } }
                            )

                            LauncherCoreItem(
                                theme = LauncherCoreTheme.AURA_RED,
                                isSelected = aura.launcherCore == LauncherCoreTheme.AURA_RED,
                                onClick = { viewModel.updateAuraSettings { it.copy(launcherCore = LauncherCoreTheme.AURA_RED) } }
                            )

                            LauncherCoreItem(
                                theme = LauncherCoreTheme.MIDNIGHT,
                                isSelected = aura.launcherCore == LauncherCoreTheme.MIDNIGHT,
                                onClick = { viewModel.updateAuraSettings { it.copy(launcherCore = LauncherCoreTheme.MIDNIGHT) } }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Section: Core Interaction
                Text(
                    text = "Core Interaction",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Aura Signature Selector
            item {
                AuraInteractionRow(
                    icon = Icons.Default.GraphicEq,
                    iconTint = CrimsonPrimary,
                    title = "Aura Signature",
                    subtitle = "Current: ${aura.auraSignature.displayName}",
                    onClick = {
                        // Cycle through signatures
                        val next = when (aura.auraSignature) {
                            AuraSignature.CRIMSON -> AuraSignature.NEON_GREEN
                            AuraSignature.NEON_GREEN -> AuraSignature.CYBER_BLUE
                            AuraSignature.CYBER_BLUE -> AuraSignature.SOLAR_GOLD
                            AuraSignature.SOLAR_GOLD -> AuraSignature.CRIMSON
                        }
                        viewModel.updateAuraSettings { it.copy(auraSignature = next) }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Haptic Feedback Switch (Screenshot 3/8 replica)
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = ObsidianCard,
                    borderColor = ObsidianCardBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Vibration,
                            contentDescription = "Haptics",
                            tint = CrimsonPrimary,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Haptic Feedback",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Sensible vibrations",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }

                        Switch(
                            checked = aura.hapticFeedback,
                            onCheckedChange = { isChecked ->
                                viewModel.updateAuraSettings { it.copy(hapticFeedback = isChecked) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = CrimsonPrimary,
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = ObsidianBackground
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Floating Orb Hub
            item {
                AuraInteractionRow(
                    icon = Icons.Default.Hub,
                    iconTint = CrimsonPrimary,
                    title = "Floating Orb & Overlay Hub",
                    subtitle = if (aura.inAppFloatingOrb) "In-App Orb ON • Manage System Overlay" else "Manage In-App & System Overlay",
                    onClick = { viewModel.navigateToSubScreen(SubScreen.FLOATING_HUB) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // System Modes
            item {
                AuraInteractionRow(
                    icon = Icons.Default.Tune,
                    iconTint = CrimsonPrimary,
                    title = "System Modes",
                    subtitle = "Access all hardware nodes",
                    onClick = { viewModel.navigateToSubScreen(SubScreen.JARVIS_MODE) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Orb Customization Entry (Screenshot 4/8 entry)
            item {
                AuraInteractionRow(
                    icon = Icons.Default.Stream,
                    iconTint = CrimsonPrimary,
                    title = "Orb Customization",
                    subtitle = "Adjust particle style, scale & presence",
                    onClick = onNavigateOrbCustomization
                )
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
private fun LauncherCoreItem(
    theme: LauncherCoreTheme,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianBackground)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) CrimsonPrimary else ObsidianCardBorder,
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(theme.color.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "M",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = theme.title,
            color = if (isSelected) TextPrimary else TextMuted,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun AuraInteractionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = ObsidianCard,
        borderColor = ObsidianCardBorder,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = "Open",
                tint = TextMuted,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
