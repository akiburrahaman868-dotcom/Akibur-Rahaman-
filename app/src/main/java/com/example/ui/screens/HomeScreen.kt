package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.NavDestination
import com.example.ui.components.SciFiVoiceOrb
import com.example.ui.components.VoiceSpectrumWave
import com.example.ui.theme.ConnectedGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.InputBackground
import com.example.ui.theme.InputBorder
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.PurpleAura
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MyraUiState
import com.example.viewmodel.MyraViewModel
import com.example.viewmodel.SubScreen

@Composable
fun HomeScreen(
    viewModel: MyraViewModel,
    uiState: MyraUiState,
    onNavigateTab: (NavDestination) -> Unit
) {
    var queryText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .padding(horizontal = 18.dp)
            .testTag("home_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hello, ${uiState.userName}",
                        color = TextPrimary,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "How can I assist you today?",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }

                // Floating Orb Quick Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(CrimsonPrimary.copy(alpha = 0.16f))
                        .border(1.dp, CrimsonPrimary.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 2.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.navigateToSubScreen(SubScreen.FLOATING_HUB) },
                        modifier = Modifier.testTag("home_floating_hub_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BubbleChart,
                            contentDescription = "Floating Orb Hub",
                            tint = CrimsonPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Hero Sci-Fi Glowing Voice Orb
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                SciFiVoiceOrb(
                    size = (225 * uiState.auraSettings.orbSize).dp,
                    orbType = uiState.auraSettings.orbType,
                    signature = uiState.auraSettings.auraSignature,
                    isListening = uiState.isListening,
                    onClick = { viewModel.toggleVoiceListening() }
                )
            }

            if (uiState.auraSettings.voiceVisualizer) {
                VoiceSpectrumWave(
                    isActive = uiState.isListening || uiState.isSpeaking,
                    primaryColor = uiState.auraSettings.auraSignature.color,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                )
            }

            AnimatedVisibility(
                visible = uiState.isListening || uiState.isSpeaking || uiState.isGenerating,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CrimsonPrimary.copy(alpha = 0.15f))
                        .border(1.dp, CrimsonPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(CrimsonPrimary))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            uiState.isListening -> "Listening... Speak now"
                            uiState.isSpeaking -> "MYRA is speaking..."
                            else -> uiState.activeThought
                        },
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Search / Prompt Bar: "Ask MYRA anything..."
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(InputBackground)
                    .border(1.dp, InputBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = queryText,
                    onValueChange = { queryText = it },
                    placeholder = { Text("Ask MYRA anything...", color = TextMuted, fontSize = 14.sp) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.weight(1f).testTag("home_ask_input"),
                    singleLine = true
                )

                IconButton(
                    onClick = {
                        if (queryText.isNotBlank()) {
                            viewModel.sendUserMessage(queryText)
                            queryText = ""
                            onNavigateTab(NavDestination.CHAT)
                        }
                    },
                    modifier = Modifier.testTag("home_ask_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send prompt", tint = CrimsonPrimary)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }

        // Core Feature Grid Cards (2x2)
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HomeFeatureCard(
                        title = "Voice & Audio",
                        subtitle = "Talk & Transcribe",
                        icon = Icons.Default.GraphicEq,
                        iconTint = CrimsonPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateToSubScreen(SubScreen.VOICE_STUDIO) }
                    )
                    HomeFeatureCard(
                        title = "Visual Lens",
                        subtitle = "See & Analyze",
                        icon = Icons.Default.CameraAlt,
                        iconTint = CrimsonPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateToSubScreen(SubScreen.VISUAL_LENS) }
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HomeFeatureCard(
                        title = "JARVIS Mode",
                        subtitle = "PC Assistant",
                        icon = Icons.Default.Tune,
                        iconTint = CrimsonPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateToSubScreen(SubScreen.JARVIS_MODE) }
                    )
                    HomeFeatureCard(
                        title = "Aura Control",
                        subtitle = "System & Orb",
                        icon = Icons.Default.SettingsSuggest,
                        iconTint = CrimsonPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.navigateToSubScreen(SubScreen.AURA_CONTROL) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Floating & Advanced Neural Studios Section
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Floating & Neural Studios",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickActionCard(
                            title = "Floating Orb",
                            subtitle = "Over-App Bubble",
                            icon = Icons.Default.BubbleChart,
                            accent = CrimsonPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.navigateToSubScreen(SubScreen.FLOATING_HUB) }
                        )
                        QuickActionCard(
                            title = "Image AI Lab",
                            subtitle = "Create & Edit",
                            icon = Icons.Default.Image,
                            accent = CyberBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.navigateToSubScreen(SubScreen.IMAGE_STUDIO) }
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickActionCard(
                            title = "Music & Video",
                            subtitle = "Synth & Reels",
                            icon = Icons.Default.MusicNote,
                            accent = PurpleAura,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.navigateToSubScreen(SubScreen.CREATIVE_STUDIO) }
                        )
                        QuickActionCard(
                            title = "Maps & Radar",
                            subtitle = "GPS & Places",
                            icon = Icons.Default.Map,
                            accent = ConnectedGreen,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.navigateToSubScreen(SubScreen.MAPS_EXPLORER) }
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickActionCard(
                            title = "3D Hologram",
                            subtitle = "Interactive 3D",
                            icon = Icons.Default.ViewInAr,
                            accent = CyberBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.navigateToSubScreen(SubScreen.HOLOGRAM_3D) }
                        )
                        QuickActionCard(
                            title = "Neon Orb Game",
                            subtitle = "60fps Arcade",
                            icon = Icons.Default.Games,
                            accent = SolarGold,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.navigateToSubScreen(SubScreen.CYBER_GAME) }
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickActionCard(
                            title = "Deep Research",
                            subtitle = "Search Grounded",
                            icon = Icons.Default.Hub,
                            accent = CrimsonPrimary,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.navigateToSubScreen(SubScreen.DEEP_RESEARCH) }
                        )
                        QuickActionCard(
                            title = "SQLite Vault",
                            subtitle = "Local Database",
                            icon = Icons.Default.Storage,
                            accent = ConnectedGreen,
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.navigateToSubScreen(SubScreen.SQL_VAULT) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }

        // Download APK Banner
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                shape = RoundedCornerShape(18.dp),
                backgroundColor = ObsidianCard,
                borderColor = CrimsonPrimary.copy(alpha = 0.5f),
                onClick = { viewModel.navigateToSubScreen(SubScreen.APK_DOWNLOAD) }
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(CrimsonPrimary.copy(alpha = 0.15f))
                            .border(1.dp, CrimsonPrimary.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Download APK", tint = CrimsonPrimary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Download APK (v1.0.0)", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Install MYRA AI on your real phone • 24MB", color = TextSecondary, fontSize = 11.sp)
                    }
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(CrimsonPrimary).padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text("GET APK", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Today's Insight Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                shape = RoundedCornerShape(18.dp),
                backgroundColor = ObsidianCard,
                borderColor = ObsidianCardBorder
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Today's Insight", color = CrimsonPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "The future is generated by what you do today, not tomorrow.",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 19.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier.size(46.dp).clip(CircleShape).background(CrimsonPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = "Insight icon", tint = CrimsonPrimary, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier.height(102.dp),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = ObsidianCard,
        borderColor = ObsidianCardBorder,
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(imageVector = icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(22.dp))
            Column {
                Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color = CrimsonPrimary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier.height(84.dp),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = ObsidianCard,
        borderColor = ObsidianCardBorder,
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            Column {
                Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = TextSecondary, fontSize = 11.sp)
            }
        }
    }
}
