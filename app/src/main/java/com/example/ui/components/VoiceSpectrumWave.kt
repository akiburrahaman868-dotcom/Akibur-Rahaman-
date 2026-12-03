package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CrimsonPrimary
import kotlin.math.sin

@Composable
fun VoiceSpectrumWave(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 28,
    primaryColor: Color = CrimsonPrimary
) {
    val transition = rememberInfiniteTransition(label = "spectrum_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
    ) {
        val width = size.width
        val height = size.height
        val centerY = height / 2f
        val spacing = width / barCount

        for (i in 0 until barCount) {
            val x = i * spacing + (spacing / 2f)
            val amplitudeFactor = if (isActive) {
                // Harmonic waves combining multiple frequencies
                val wave = sin((i * 0.45f) + phase) * 0.5f + sin((i * 0.9f) - phase * 0.8f) * 0.5f
                0.25f + Math.abs(wave).toFloat() * 0.75f
            } else {
                0.12f + (sin(i * 0.3f).toFloat() * 0.05f)
            }

            val barHeight = (height * 0.85f) * amplitudeFactor
            val topY = centerY - (barHeight / 2f)
            val bottomY = centerY + (barHeight / 2f)

            drawLine(
                color = if (isActive) primaryColor else primaryColor.copy(alpha = 0.35f),
                start = Offset(x, topY),
                end = Offset(x, bottomY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
