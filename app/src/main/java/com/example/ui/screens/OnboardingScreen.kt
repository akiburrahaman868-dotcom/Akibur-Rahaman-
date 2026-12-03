package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val onboardingPages = listOf(
    Triple(
        "Discover Intelligence with MYRA AI",
        "MYRA AI, crafted to bring you smarter, advanced & intuitive AI solutions.",
        "Get Started"
    ),
    Triple(
        "Seamless Multi-Model Neural Hub",
        "Connect Gemini, Groq, Claude, and ElevenLabs under one unified sensory interface.",
        "Next"
    ),
    Triple(
        "Interactive Aura & Voice Orb",
        "Full tactile haptic feedback with customizable cosmic particle visualizers.",
        "Next"
    ),
    Triple(
        "JARVIS-Grade Autonomy",
        "Deep web research, vision scanning, and proactive assistant workflows at your command.",
        "Enter MYRA"
    )
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit
) {
    var currentPage by remember { mutableIntStateOf(0) }
    val (title, subtitle, buttonText) = onboardingPages[currentPage]

    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .padding(horizontal = 24.dp, vertical = 32.dp)
            .testTag("onboarding_screen")
    ) {
        // Skip button top right
        Text(
            text = "Skip",
            color = TextMuted,
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clickable { onFinish() }
                .padding(8.dp)
        )

        // Center concentric radar visual (Screenshot 6/8 replica)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(modifier = Modifier.size(240.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseR = (size.minDimension / 2f) * 0.85f * pulse

                // Radar concentric lines
                for (i in 1..4) {
                    val r = baseR * (i * 0.25f)
                    drawCircle(
                        color = CrimsonPrimary.copy(alpha = 0.15f + i * 0.1f),
                        radius = r,
                        center = center,
                        style = Stroke(width = 1.5f)
                    )
                }

                // Center glowing red orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF8A80),
                            CrimsonPrimary,
                            Color(0xFF880E1E),
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseR * 0.45f
                    ),
                    radius = baseR * 0.4f,
                    center = center
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = title,
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 30.sp,
                modifier = Modifier.fillMaxWidth(0.9f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.fillMaxWidth(0.85f)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 4 pager dots (Screenshot 6/8 replica)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0..3) {
                    Box(
                        modifier = Modifier
                            .size(if (i == currentPage) 9.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (i == currentPage) CrimsonPrimary else TextMuted.copy(alpha = 0.4f))
                            .clickable { currentPage = i }
                    )
                }
            }
        }

        // Bottom "Get Started" Red Pill Button with arrow icon (Screenshot 6/8 replica)
        Button(
            onClick = {
                if (currentPage < 3) {
                    currentPage++
                } else {
                    onFinish()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = CrimsonPrimary,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.85f)
                .height(54.dp)
                .testTag("onboarding_get_started_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Forward",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = buttonText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
