package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Stream
import androidx.compose.material.icons.filled.Tune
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
import com.example.ui.theme.ConnectedGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MyraUiState
import com.example.viewmodel.MyraViewModel
import com.example.viewmodel.SubScreen

@Composable
fun SettingsScreen(
    viewModel: MyraViewModel,
    uiState: MyraUiState,
    onNavigateSubScreen: (SubScreen) -> Unit
) {
    val connectedCount = uiState.connectors.count { it.isConnected }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .testTag("settings_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "System Settings",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Profile Summary Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    backgroundColor = ObsidianCard,
                    borderColor = ObsidianCardBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(CrimsonPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "ES",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.userName,
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiState.userEmailInput,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // APK Export & Installation Card (Hero item in Settings)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    backgroundColor = ObsidianCard,
                    borderColor = CrimsonPrimary.copy(alpha = 0.5f),
                    onClick = { onNavigateSubScreen(SubScreen.APK_DOWNLOAD) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CrimsonPrimary.copy(alpha = 0.15f))
                                .border(1.dp, CrimsonPrimary.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Download APK",
                                tint = CrimsonPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Download APK File",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Direct download, QR installer & phone setup",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CrimsonPrimary)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "24 MB",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Integration & Customization Section
                Text(
                    text = "Core Configuration",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                SettingsActionRow(
                    icon = Icons.Default.Download,
                    title = "APK Download & Installation Hub",
                    subtitle = "Get standalone APK, QR scan & install guide",
                    badge = "v1.0.0",
                    onClick = { onNavigateSubScreen(SubScreen.APK_DOWNLOAD) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsActionRow(
                    icon = Icons.Default.Cable,
                    title = "Connectors",
                    subtitle = "$connectedCount of 20 connected (Gemini, Groq, Claude...)",
                    badge = "$connectedCount/20",
                    onClick = { onNavigateSubScreen(SubScreen.CONNECTORS) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsActionRow(
                    icon = Icons.Default.Tune,
                    title = "AURA Control",
                    subtitle = "Launcher core, haptic feedback & system modes",
                    badge = uiState.auraSettings.auraSignature.displayName,
                    onClick = { onNavigateSubScreen(SubScreen.AURA_CONTROL) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsActionRow(
                    icon = Icons.Default.BubbleChart,
                    title = "Floating Orb & Overlay Hub",
                    subtitle = "In-app floating HUD & system-wide overlay bubble",
                    badge = if (uiState.auraSettings.inAppFloatingOrb) "ON" else "OFF",
                    onClick = { onNavigateSubScreen(SubScreen.FLOATING_HUB) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsActionRow(
                    icon = Icons.Default.Storage,
                    title = "Neural SQLite Vault",
                    subtitle = "Browse stored chats, creations, scores & places",
                    badge = "${uiState.chatMessages.size + uiState.creations.size}",
                    onClick = { onNavigateSubScreen(SubScreen.SQL_VAULT) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsActionRow(
                    icon = Icons.Default.Stream,
                    title = "Orb Customization",
                    subtitle = "Particle style, energy physics & spectrum",
                    badge = uiState.auraSettings.orbType.name,
                    onClick = { onNavigateSubScreen(SubScreen.ORB_CUSTOMIZATION) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // App & Tour
                Text(
                    text = "Presentation & Account",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                SettingsActionRow(
                    icon = Icons.Default.Info,
                    title = "View Splash Screen",
                    subtitle = "Replay futuristic intro & cosmic vortex",
                    onClick = { viewModel.navigateToAppScreen(AppScreen.SPLASH) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsActionRow(
                    icon = Icons.Default.HelpOutline,
                    title = "Replay Onboarding",
                    subtitle = "Explore 4-step intelligence presentation",
                    onClick = { viewModel.navigateToAppScreen(AppScreen.ONBOARDING) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                SettingsActionRow(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    title = "Switch Account / Sign In",
                    subtitle = "Open authentication screen",
                    onClick = { viewModel.navigateToAppScreen(AppScreen.AUTH) }
                )

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String? = null,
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
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(CrimsonPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = CrimsonPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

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
                    fontSize = 11.sp
                )
            }

            if (badge != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianBackground)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badge,
                        color = CrimsonPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = "Navigate",
                tint = TextMuted,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
