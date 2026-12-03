package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SolarGold

enum class OrbType {
    CLASSIC,
    ENERGY,
    NEON
}

enum class LauncherCoreTheme(val title: String, val color: Color) {
    DEFAULT("Default", CrimsonPrimary),
    AURA_RED("Aura Red", Color(0xFFFF1744)),
    MIDNIGHT("Midnight", Color(0xFF7C4DFF))
}

enum class AuraSignature(val displayName: String, val color: Color) {
    CRIMSON("Crimson Aura", CrimsonPrimary),
    NEON_GREEN("Matrix Neon", NeonGreen),
    CYBER_BLUE("Cyber Plasma", CyberBlue),
    SOLAR_GOLD("Solar Flare", SolarGold)
}

data class AuraSettings(
    val orbType: OrbType = OrbType.NEON,
    val orbSize: Float = 0.85f,
    val auraBorderMode: Boolean = true,
    val voiceVisualizer: Boolean = true,
    val hapticFeedback: Boolean = true,
    val launcherCore: LauncherCoreTheme = LauncherCoreTheme.DEFAULT,
    val auraSignature: AuraSignature = AuraSignature.CRIMSON,
    val inAppFloatingOrb: Boolean = true,
    val floatingOrbSizeDp: Float = 58f,
    val searchGroundingEnabled: Boolean = true,
    val voiceAutoSpeak: Boolean = false
)
