package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.AuraSignature
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.NeonGreen

@Composable
fun AuraBorderOverlay(
    signature: AuraSignature,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "aura_border")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val primary = signature.color

    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeWidthPx = 3.dp.toPx()
        val cornerRadius = 28.dp.toPx()

        // Rotating gradient border along the screen boundary
        val brush = Brush.sweepGradient(
            listOf(
                primary.copy(alpha = 0.85f * glowPulse),
                NeonGreen.copy(alpha = 0.6f * glowPulse),
                CyberBlue.copy(alpha = 0.85f * glowPulse),
                primary.copy(alpha = 0.85f * glowPulse)
            ),
            center = Offset(size.width / 2f, size.height / 2f)
        )

        drawRoundRect(
            brush = brush,
            topLeft = Offset(strokeWidthPx / 2f, strokeWidthPx / 2f),
            size = androidx.compose.ui.geometry.Size(
                size.width - strokeWidthPx,
                size.height - strokeWidthPx
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
        )
    }
}
