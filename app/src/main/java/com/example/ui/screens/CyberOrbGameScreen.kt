package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.ConnectedGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MyraUiState
import com.example.viewmodel.MyraViewModel
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

private enum class GamePhase {
    TITLE,
    PLAYING,
    PAUSED,
    GAME_OVER
}

private data class GameEntity(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val isHazard: Boolean,
    val isShield: Boolean = false
)

@Composable
fun CyberOrbGameScreen(
    viewModel: MyraViewModel,
    uiState: MyraUiState,
    onBack: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var phase by remember { mutableStateOf(GamePhase.TITLE) }
    var boardSize by remember { mutableStateOf(IntSize(800, 1100)) }

    var playerX by remember { mutableFloatStateOf(400f) }
    var playerY by remember { mutableFloatStateOf(800f) }
    var score by remember { mutableIntStateOf(0) }
    var wave by remember { mutableIntStateOf(1) }
    var shardsCollected by remember { mutableIntStateOf(0) }
    var shieldTicks by remember { mutableIntStateOf(0) }
    var elapsedTicks by remember { mutableIntStateOf(0) }

    val entities = remember { mutableStateListOf<GameEntity>() }

    fun resetGame() {
        playerX = boardSize.width * 0.5f
        playerY = boardSize.height * 0.78f
        score = 0
        wave = 1
        shardsCollected = 0
        shieldTicks = 120
        elapsedTicks = 0
        entities.clear()
        phase = GamePhase.PLAYING
    }

    LaunchedEffect(phase) {
        if (phase != GamePhase.PLAYING) return@LaunchedEffect
        while (phase == GamePhase.PLAYING) {
            delay(16L)
            elapsedTicks++
            if (shieldTicks > 0) shieldTicks--
            if (elapsedTicks % 60 == 0) score += 5 * wave
            wave = 1 + (elapsedTicks / 540)

            val w = boardSize.width.toFloat().coerceAtLeast(300f)
            val h = boardSize.height.toFloat().coerceAtLeast(400f)
            val playerR = w * 0.045f

            // Spawn shards & hazards
            if (elapsedTicks % (32 - (wave * 2).coerceAtMost(18)) == 0) {
                val speedBoost = 1f + wave * 0.22f
                val isHazard = Random.nextFloat() < 0.58f
                val isShield = !isHazard && Random.nextFloat() < 0.16f
                entities += GameEntity(
                    x = Random.nextFloat() * (w - 80f) + 40f,
                    y = -30f,
                    vx = (Random.nextFloat() - 0.5f) * 2.5f * speedBoost,
                    vy = (4.8f + Random.nextFloat() * 3.8f) * speedBoost,
                    radius = if (isHazard) w * 0.038f else w * 0.026f,
                    isHazard = isHazard,
                    isShield = isShield
                )
            }

            // Update positions & check collisions
            val iterator = entities.listIterator()
            var crashed = false
            while (iterator.hasNext()) {
                val e = iterator.next()
                e.x += e.vx
                e.y += e.vy
                if (e.x < e.radius || e.x > w - e.radius) e.vx = -e.vx

                val dist = hypot(e.x - playerX, e.y - playerY)
                if (dist < playerR + e.radius) {
                    if (e.isHazard) {
                        if (shieldTicks > 0) {
                            shieldTicks = 0
                            score += 40
                            iterator.remove()
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        } else {
                            crashed = true
                            break
                        }
                    } else {
                        shardsCollected++
                        score += if (e.isShield) 75 else 30 * wave
                        if (e.isShield) shieldTicks = 300
                        iterator.remove()
                        if (uiState.auraSettings.hapticFeedback) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                } else if (e.y > h + 60f) {
                    iterator.remove()
                }
            }

            if (crashed) {
                phase = GamePhase.GAME_OVER
                viewModel.recordGameScore(
                    score = score,
                    wave = wave,
                    shards = shardsCollected,
                    durationSec = (elapsedTicks * 16) / 1000
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .testTag("cyber_game_screen")
    ) {
        // Header HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("game_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("NEON ORB: OVERDRIVE", color = CrimsonPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text("WAVE $wave • SCORE $score • SHARDS $shardsCollected", color = CyberBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            if (phase == GamePhase.PLAYING || phase == GamePhase.PAUSED) {
                IconButton(onClick = {
                    phase = if (phase == GamePhase.PLAYING) GamePhase.PAUSED else GamePhase.PLAYING
                }) {
                    Icon(
                        imageVector = if (phase == GamePhase.PLAYING) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Pause or Resume",
                        tint = Color.White
                    )
                }
            }
        }

        // Playable Game Arena
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF06060C))
                .border(1.5.dp, CrimsonPrimary.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                .onSizeChanged { boardSize = it }
                .pointerInput(phase) {
                    detectDragGestures { change, dragAmount ->
                        if (phase == GamePhase.PLAYING) {
                            change.consume()
                            val pad = boardSize.width * 0.05f
                            playerX = (playerX + dragAmount.x).coerceIn(pad, (boardSize.width - pad).coerceAtLeast(pad))
                            playerY = (playerY + dragAmount.y).coerceIn(pad, (boardSize.height - pad).coerceAtLeast(pad))
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Subtle cyber grid
                val step = size.width / 8f
                var gx = step
                while (gx < size.width) {
                    drawLine(Color(0xFF151524), Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                    gx += step
                }

                // Draw Entities
                entities.forEach { e ->
                    if (e.isHazard) {
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color.White, CrimsonPrimary, Color.Transparent), center = Offset(e.x, e.y), radius = e.radius * 1.4f),
                            radius = e.radius * 1.3f,
                            center = Offset(e.x, e.y)
                        )
                        drawCircle(CrimsonPrimary, radius = e.radius, center = Offset(e.x, e.y))
                    } else if (e.isShield) {
                        drawCircle(SolarGold, radius = e.radius, center = Offset(e.x, e.y))
                        drawCircle(Color.White, radius = e.radius * 0.45f, center = Offset(e.x, e.y))
                    } else {
                        drawCircle(CyberBlue, radius = e.radius, center = Offset(e.x, e.y))
                        drawCircle(Color.White, radius = e.radius * 0.4f, center = Offset(e.x, e.y))
                    }
                }

                // Draw Player MYRA Core Orb
                val pr = size.width * 0.045f
                if (shieldTicks > 0) {
                    drawCircle(
                        color = SolarGold.copy(alpha = 0.65f),
                        radius = pr * 1.65f,
                        center = Offset(playerX, playerY),
                        style = Stroke(width = 4f)
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, ConnectedGreen, Color.Transparent), center = Offset(playerX, playerY), radius = pr * 1.8f),
                    radius = pr * 1.8f,
                    center = Offset(playerX, playerY)
                )
                drawCircle(ConnectedGreen, radius = pr, center = Offset(playerX, playerY))
            }

            if (phase == GamePhase.TITLE || phase == GamePhase.PAUSED || phase == GamePhase.GAME_OVER) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.78f))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when (phase) {
                                GamePhase.TITLE -> "READY TO PILOT MYRA CORE?"
                                GamePhase.PAUSED -> "SIMULATION PAUSED"
                                else -> "CORE BREACHED — GAME OVER"
                            },
                            color = if (phase == GamePhase.GAME_OVER) CrimsonPrimary else CyberBlue,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (phase == GamePhase.GAME_OVER) "Final Score: $score • Wave $wave • Shards: $shardsCollected"
                            else "Drag anywhere to steer. Collect Cyan Shards & Gold Shields. Dodge Crimson Drones.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (phase == GamePhase.PAUSED) phase = GamePhase.PLAYING else resetGame()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("btn_start_game")
                        ) {
                            Icon(if (phase == GamePhase.GAME_OVER) Icons.Default.Refresh else Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (phase) {
                                    GamePhase.TITLE -> "Launch Overdrive"
                                    GamePhase.PAUSED -> "Resume"
                                    else -> "Play Again"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (uiState.topScores.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SolarGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("SQLite Top Scores", color = SolarGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyColumn(modifier = Modifier.height(120.dp).fillMaxWidth()) {
                                itemsIndexed(uiState.topScores.take(5)) { idx, row ->
                                    GlassCard(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        backgroundColor = ObsidianCard,
                                        borderColor = ObsidianCardBorder
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("#${idx + 1} • Wave ${row.waveReached}", color = TextPrimary, fontSize = 12.sp)
                                            Text("${row.score} pts", color = ConnectedGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
