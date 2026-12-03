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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.OrbType
import com.example.ui.components.GlassCard
import com.example.ui.components.SciFiVoiceOrb
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MyraUiState
import com.example.viewmodel.MyraViewModel

@Composable
fun OrbCustomizationScreen(
    viewModel: MyraViewModel,
    uiState: MyraUiState,
    onBack: () -> Unit
) {
    val aura = uiState.auraSettings

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .testTag("orb_customization_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Top Header (Screenshot 4/8 replica)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("orb_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Orb Customization",
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Interactive Live Preview Box (Screenshot 4/8 replica)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(ObsidianCard)
                        .border(1.dp, ObsidianCardBorder, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    SciFiVoiceOrb(
                        size = (200 * aura.orbSize).dp,
                        orbType = aura.orbType,
                        signature = aura.auraSignature,
                        isListening = true // live animate
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // "Orb Type" Selector
                Text(
                    text = "Orb Type",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OrbTypePill(
                        label = "Classic",
                        isSelected = aura.orbType == OrbType.CLASSIC,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.updateAuraSettings { it.copy(orbType = OrbType.CLASSIC) } }
                    )

                    OrbTypePill(
                        label = "Energy",
                        isSelected = aura.orbType == OrbType.ENERGY,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.updateAuraSettings { it.copy(orbType = OrbType.ENERGY) } }
                    )

                    OrbTypePill(
                        label = "Neon",
                        isSelected = aura.orbType == OrbType.NEON,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.updateAuraSettings { it.copy(orbType = OrbType.NEON) } }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // "Adjust Orb Size" Slider
                Text(
                    text = "Adjust Orb Size",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Slider(
                    value = aura.orbSize,
                    onValueChange = { newSize ->
                        viewModel.updateAuraSettings { it.copy(orbSize = newSize) }
                    },
                    valueRange = 0.6f..1.2f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = CrimsonPrimary,
                        inactiveTrackColor = ObsidianCardBorder
                    ),
                    modifier = Modifier.testTag("orb_size_slider")
                )

                Spacer(modifier = Modifier.height(24.dp))

                // "System Presence" Section
                Text(
                    text = "System Presence",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Aura Border Mode Switch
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Aura Border Mode",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Shows a rotating border instead of the central orb",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Switch(
                            checked = aura.auraBorderMode,
                            onCheckedChange = { isChecked ->
                                viewModel.updateAuraSettings { it.copy(auraBorderMode = isChecked) }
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

                // Voice Visualizer Switch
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Voice Visualizer",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Show Spectrum on Home",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Switch(
                            checked = aura.voiceVisualizer,
                            onCheckedChange = { isChecked ->
                                viewModel.updateAuraSettings { it.copy(voiceVisualizer = isChecked) }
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

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
private fun OrbTypePill(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) CrimsonPrimary else ObsidianCard)
            .border(
                1.dp,
                if (isSelected) CrimsonPrimary else ObsidianCardBorder,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
