package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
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
import com.example.ui.components.GlassCard
import com.example.ui.components.NavDestination
import com.example.ui.theme.ConnectedGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.PurpleAura
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MyraViewModel
import com.example.viewmodel.SubScreen

private data class DiscoverStudioItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color,
    val category: String,
    val targetSubScreen: SubScreen? = null,
    val prompt: String? = null
)

private val discoverItems = listOf(
    DiscoverStudioItem(
        title = "Floating Orb & Over-App Bubble",
        description = "Enable draggable in-app floating HUD or launch system-wide floating overlay over all apps.",
        icon = Icons.Default.BubbleChart,
        accent = CrimsonPrimary,
        category = "FLOATING SYSTEM",
        targetSubScreen = SubScreen.FLOATING_HUB
    ),
    DiscoverStudioItem(
        title = "AI Image Create & Edit Studio",
        description = "Generate artwork from text or pick any photo via Android Photo Picker to transform with Gemini.",
        icon = Icons.Default.Image,
        accent = CyberBlue,
        category = "VISION STUDIO",
        targetSubScreen = SubScreen.IMAGE_STUDIO
    ),
    DiscoverStudioItem(
        title = "Live Voice & Audio Transcription",
        description = "Real-time SpeechRecognizer voice loop & raw WAV audio recording with Gemini transcription.",
        icon = Icons.Default.GraphicEq,
        accent = CrimsonPrimary,
        category = "AUDIO LAB",
        targetSubScreen = SubScreen.VOICE_STUDIO
    ),
    DiscoverStudioItem(
        title = "Music Synth & Video Storyboard",
        description = "Compose AI music blueprints played via live Kotlin AudioTrack synth & animated cinema storyboards.",
        icon = Icons.Default.MusicNote,
        accent = PurpleAura,
        category = "CREATIVE LAB",
        targetSubScreen = SubScreen.CREATIVE_STUDIO
    ),
    DiscoverStudioItem(
        title = "Maps, GPS Radar & Places",
        description = "Scan nearby cafes, transit, and landmarks with GPS telemetry and 1-tap Google Maps launch.",
        icon = Icons.Default.Map,
        accent = ConnectedGreen,
        category = "SPATIAL MAPS",
        targetSubScreen = SubScreen.MAPS_EXPLORER
    ),
    DiscoverStudioItem(
        title = "Interactive 3D Hologram Scene",
        description = "Rotate, zoom, and inspect 3D neural reactors, orbital rings, and stealth craft in 60fps Canvas.",
        icon = Icons.Default.ViewInAr,
        accent = CyberBlue,
        category = "3D ENGINE",
        targetSubScreen = SubScreen.HOLOGRAM_3D
    ),
    DiscoverStudioItem(
        title = "NEON ORB: OVERDRIVE Game",
        description = "Pilot the MYRA core, collect energy shards, dodge rogue drones, and set SQLite high scores.",
        icon = Icons.Default.Games,
        accent = SolarGold,
        category = "ARCADE GAME",
        targetSubScreen = SubScreen.CYBER_GAME
    ),
    DiscoverStudioItem(
        title = "Neural SQLite Vault",
        description = "Inspect and manage locally persisted chats, artworks, game scores, and saved places.",
        icon = Icons.Default.Storage,
        accent = ConnectedGreen,
        category = "SQL DATABASE",
        targetSubScreen = SubScreen.SQL_VAULT
    ),
    DiscoverStudioItem(
        title = "Search-Grounded Deep Research",
        description = "Execute live Google Search-grounded executive briefs with clickable citations.",
        icon = Icons.Default.Language,
        accent = CrimsonPrimary,
        category = "RESEARCH",
        targetSubScreen = SubScreen.DEEP_RESEARCH
    ),
    DiscoverStudioItem(
        title = "Neural Code Architect",
        description = "Generate refactored Kotlin & Jetpack Compose modules directly in multi-turn Gemini chat.",
        icon = Icons.Default.Code,
        accent = CyberBlue,
        category = "DEV TOOLS",
        prompt = "Refactor an Android MVVM feature using Jetpack Compose StateFlow and Room SQLite."
    ),
    DiscoverStudioItem(
        title = "Structured JSON Extractor",
        description = "Parse unformatted logs or specs into strict validated JSON payloads.",
        icon = Icons.Default.DataObject,
        accent = SolarGold,
        category = "UTILITY",
        prompt = "Convert this system status into a clean JSON schema: 8 cores active, 12ms latency, SQLite synced."
    )
)

@Composable
fun DiscoverScreen(
    viewModel: MyraViewModel,
    onNavigateTab: (NavDestination) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .testTag("discover_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(18.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "Discover", tint = CrimsonPrimary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Discover Neural Tools", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Launch floating systems, multimodal AI studios, 3D engines, arcade games, and prompt pipelines.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(18.dp))
            }

            items(discoverItems) { item ->
                DiscoverCard(
                    item = item,
                    onClick = {
                        if (item.targetSubScreen != null) {
                            viewModel.navigateToSubScreen(item.targetSubScreen)
                        } else if (item.prompt != null) {
                            viewModel.sendUserMessage(item.prompt)
                            onNavigateTab(NavDestination.CHAT)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item { Spacer(modifier = Modifier.height(30.dp)) }
        }
    }
}

@Composable
private fun DiscoverCard(
    item: DiscoverStudioItem,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        backgroundColor = ObsidianCard,
        borderColor = ObsidianCardBorder,
        onClick = onClick
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(item.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = item.icon, contentDescription = item.title, tint = item.accent, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.category, color = item.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(item.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(item.description, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)

            if (item.prompt != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianBackground)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Prompt: \"${item.prompt}\"", color = TextMuted, fontSize = 11.sp, maxLines = 1)
                }
            }
        }
    }
}
