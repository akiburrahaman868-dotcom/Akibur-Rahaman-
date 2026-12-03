package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AuraSignature
import com.example.model.OrbType
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.NeonGreen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SciFiVoiceOrb(
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
    orbType: OrbType = OrbType.NEON,
    signature: AuraSignature = AuraSignature.CRIMSON,
    isListening: Boolean = false,
    onClick: () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_animation")

    // Slow rotation for orbit 1
    val rotation1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening) 4000 else 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation1"
    )

    // Reverse rotation for orbit 2
    val rotation2 by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening) 3000 else 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation2"
    )

    // Tilting rotation for orbit 3
    val rotation3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening) 5000 else 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation3"
    )

    // Breathing pulse expansion
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = if (isListening) 0.92f else 0.95f,
        targetValue = if (isListening) 1.15f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening) 600 else 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Glow alpha pulse
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = if (isListening) 0.85f else 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening) 500 else 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val primaryColor = signature.color
    val secondaryColor = when (orbType) {
        OrbType.NEON -> NeonGreen
        OrbType.ENERGY -> CyberBlue
        OrbType.CLASSIC -> CrimsonPrimary
    }

    Box(
        modifier = modifier
            .size(size)
            .testTag("scifi_voice_orb"),
        contentAlignment = Alignment.Center
    ) {
        // Outer interactive Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = (this.size.minDimension / 2f) * 0.82f * pulseScale

            // Draw radial glow backdrop
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = glowAlpha * 0.45f),
                        secondaryColor.copy(alpha = glowAlpha * 0.2f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * 1.4f
                ),
                radius = baseRadius * 1.4f,
                center = center
            )

            when (orbType) {
                OrbType.CLASSIC -> {
                    // Classic concentric circular energy rings
                    for (i in 1..4) {
                        val ringRadius = baseRadius * (0.35f + i * 0.16f)
                        val alpha = (0.2f + (0.15f * i)).coerceIn(0.1f, 0.9f)
                        drawCircle(
                            color = primaryColor.copy(alpha = alpha),
                            radius = ringRadius,
                            center = center,
                            style = Stroke(width = if (i == 4) 2.5f else 1.5f)
                        )
                    }

                    // Rotating particle marks
                    rotate(rotation1, pivot = center) {
                        for (angle in listOf(0.0, 90.0, 180.0, 270.0)) {
                            val rad = Math.toRadians(angle)
                            val px = center.x + (baseRadius * 0.85f * cos(rad)).toFloat()
                            val py = center.y + (baseRadius * 0.85f * sin(rad)).toFloat()
                            drawCircle(color = primaryColor, radius = 4f, center = Offset(px, py))
                        }
                    }
                }
                OrbType.ENERGY -> {
                    // Swirling multi-elliptical vortex rings
                    rotate(rotation1, pivot = center) {
                        drawOval(
                            color = primaryColor.copy(alpha = 0.8f),
                            topLeft = Offset(center.x - baseRadius * 0.95f, center.y - baseRadius * 0.55f),
                            size = Size(baseRadius * 1.9f, baseRadius * 1.1f),
                            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                        )
                    }
                    rotate(rotation2, pivot = center) {
                        drawOval(
                            color = secondaryColor.copy(alpha = 0.7f),
                            topLeft = Offset(center.x - baseRadius * 0.75f, center.y - baseRadius * 0.85f),
                            size = Size(baseRadius * 1.5f, baseRadius * 1.7f),
                            style = Stroke(width = 2f, cap = StrokeCap.Round)
                        )
                    }
                    rotate(rotation3, pivot = center) {
                        drawOval(
                            color = primaryColor.copy(alpha = 0.5f),
                            topLeft = Offset(center.x - baseRadius * 0.85f, center.y - baseRadius * 0.75f),
                            size = Size(baseRadius * 1.7f, baseRadius * 1.5f),
                            style = Stroke(width = 1.5f)
                        )
                    }
                }
                OrbType.NEON -> {
                    // Flowing smooth harmonic loop knot (Screenshot 6 replica)
                    rotate(rotation1, pivot = center) {
                        val path = Path()
                        val points = 180
                        for (i in 0..points) {
                            val t = (i.toFloat() / points) * 2f * PI.toFloat()
                            // Harmonic rose curve modulation
                            val r = baseRadius * 0.82f + (baseRadius * 0.14f * sin(3f * t))
                            val x = center.x + r * cos(t)
                            val y = center.y + r * sin(t)
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        path.close()
                        drawPath(
                            path = path,
                            brush = Brush.sweepGradient(
                                listOf(secondaryColor, primaryColor, CyberBlue, secondaryColor),
                                center = center
                            ),
                            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                        )
                    }

                    rotate(rotation2, pivot = center) {
                        val path2 = Path()
                        val points = 180
                        for (i in 0..points) {
                            val t = (i.toFloat() / points) * 2f * PI.toFloat()
                            val r = baseRadius * 0.72f + (baseRadius * 0.18f * cos(4f * t))
                            val x = center.x + r * cos(t)
                            val y = center.y + r * sin(t)
                            if (i == 0) path2.moveTo(x, y) else path2.lineTo(x, y)
                        }
                        path2.close()
                        drawPath(
                            path = path2,
                            color = secondaryColor.copy(alpha = 0.85f),
                            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                        )
                    }

                    // Floating glowing neon particle sparks
                    rotate(rotation3, pivot = center) {
                        for (a in listOf(30.0, 110.0, 190.0, 275.0, 330.0)) {
                            val rad = Math.toRadians(a)
                            val px = center.x + (baseRadius * 0.95f * cos(rad)).toFloat()
                            val py = center.y + (baseRadius * 0.95f * sin(rad)).toFloat()
                            drawCircle(color = secondaryColor, radius = 5f, center = Offset(px, py))
                            drawCircle(color = Color.White, radius = 2f, center = Offset(px, py))
                        }
                    }
                }
            }

            // High intensity glowing core center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        primaryColor,
                        primaryColor.copy(alpha = 0.7f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * 0.45f
                ),
                radius = baseRadius * 0.42f,
                center = center
            )
        }

        // Inner glowing core button with microphone icon
        val innerSize = size * 0.38f
        Box(
            modifier = Modifier
                .size(innerSize)
                .shadow(elevation = 16.dp, shape = CircleShape, spotColor = primaryColor)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.25f),
                            primaryColor.copy(alpha = 0.95f),
                            primaryColor
                        )
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = if (isListening) "Listening to speech" else "Tap to speak",
                tint = Color.White,
                modifier = Modifier.size(innerSize * 0.48f)
            )
        }
    }
}
