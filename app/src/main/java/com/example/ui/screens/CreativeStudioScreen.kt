package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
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
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CreativeStudioScreen(
    viewModel: MyraViewModel,
    uiState: MyraUiState,
    onBack: () -> Unit
) {
    var activeMode by remember { mutableIntStateOf(0) } // 0 = Music Synth, 1 = Motion Storyboard
    var musicPrompt by remember { mutableStateOf("Neon cyberpunk skyline synthwave anthem") }
    var bpmSlider by remember { mutableFloatStateOf(118f) }
    var videoPrompt by remember { mutableStateOf("Astronaut discovering a crimson AI monolith on Mars") }
    var activeSceneIndex by remember { mutableIntStateOf(0) }
    var isPlayingReel by remember { mutableStateOf(false) }

    val storyboard = uiState.storyboardPlan
    LaunchedEffect(isPlayingReel, storyboard) {
        if (isPlayingReel && storyboard != null && storyboard.scenes.isNotEmpty()) {
            while (isPlayingReel) {
                delay(2800)
                activeSceneIndex = (activeSceneIndex + 1) % storyboard.scenes.size
            }
        }
    }

    val anim = rememberInfiniteTransition(label = "creative_anim")
    val phase by anim.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .padding(horizontal = 18.dp)
            .testTag("creative_studio_screen")
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("creative_studio_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "MUSIC & MOTION STUDIO",
                        color = CrimsonPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "AI Synth AudioTrack Engine & Animated Video Storyboards",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mode Switch Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudioTabButton(
                    title = "Music Synth Lab",
                    icon = Icons.Default.MusicNote,
                    selected = activeMode == 0,
                    modifier = Modifier.weight(1f),
                    onClick = { activeMode = 0 }
                )
                StudioTabButton(
                    title = "Motion Storyboard",
                    icon = Icons.Default.MovieCreation,
                    selected = activeMode == 1,
                    modifier = Modifier.weight(1f),
                    onClick = { activeMode = 1 }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (activeMode == 0) {
                // Music Composer Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    backgroundColor = ObsidianCard,
                    borderColor = ObsidianCardBorder
                ) {
                    Column {
                        Text("AI Track Prompt", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = musicPrompt,
                            onValueChange = { musicPrompt = it },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = InputBackground,
                                unfocusedContainerColor = InputBackground,
                                focusedBorderColor = CrimsonPrimary,
                                unfocusedBorderColor = InputBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Tempo: ${bpmSlider.toInt()} BPM", color = TextSecondary, fontSize = 12.sp)
                        Slider(
                            value = bpmSlider,
                            onValueChange = { bpmSlider = it },
                            valueRange = 80f..160f,
                            colors = SliderDefaults.colors(thumbColor = CrimsonPrimary, activeTrackColor = CrimsonPrimary)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.composeAndPlayMusic(musicPrompt, bpmSlider.toInt()) },
                                enabled = !uiState.creativeLoading,
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(46.dp).testTag("btn_compose_music")
                            ) {
                                if (uiState.creativeLoading) {
                                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Composing...")
                                } else {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Compose & Play", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }

                            if (uiState.isPlayingMusic) {
                                Button(
                                    onClick = { viewModel.stopMusic() },
                                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianBackground),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(46.dp).border(1.dp, CrimsonPrimary, RoundedCornerShape(12.dp))
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = "Stop Music", tint = CrimsonPrimary)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Quick Offline Hardware Synth Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SynthPresetChip("Cyber Pulse", Modifier.weight(1f)) {
                        viewModel.playPresetSynth("Cyber Pulse", listOf(220.0, 261.63, 329.63, 392.0, 440.0, 523.25, 440.0, 329.63), 124)
                    }
                    SynthPresetChip("Orbital Ambient", Modifier.weight(1f)) {
                        viewModel.playPresetSynth("Orbital Ambient", listOf(196.0, 246.94, 293.66, 392.0, 493.88, 392.0, 293.66, 246.94), 92)
                    }
                    SynthPresetChip("Overdrive Bass", Modifier.weight(1f)) {
                        viewModel.playPresetSynth("Overdrive Bass", listOf(130.81, 164.81, 196.0, 261.63, 196.0, 164.81, 146.83, 174.61), 138)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Audio Visualizer & Lyrics Card
                val music = uiState.musicComposition
                if (music != null) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp),
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = ObsidianCard,
                        borderColor = CyberBlue.copy(alpha = 0.5f)
                    ) {
                        Column {
                            Text(music.title, color = CyberBlue, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("${music.genre} • ${music.bpm} BPM • ${music.keySignature}", color = TextSecondary, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(70.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianBackground)
                            ) {
                                val bars = 24
                                val barW = size.width / (bars * 1.5f)
                                val amp = if (uiState.isPlayingMusic) (0.4f + uiState.voiceAmplitude * 0.6f) else 0.15f
                                for (i in 0 until bars) {
                                    val hNorm = ((sin(phase + i * 0.45f) + 1f) * 0.5f) * amp
                                    val bh = (size.height * 0.85f * hNorm).coerceAtLeast(8f)
                                    val x = (i + 0.5f) * (size.width / bars)
                                    drawLine(
                                        brush = Brush.verticalGradient(listOf(CyberBlue, CrimsonPrimary)),
                                        start = Offset(x, size.height / 2f - bh / 2f),
                                        end = Offset(x, size.height / 2f + bh / 2f),
                                        strokeWidth = barW
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(music.lyrics, color = TextPrimary, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }
            } else {
                // Video Storyboard Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    backgroundColor = ObsidianCard,
                    borderColor = ObsidianCardBorder
                ) {
                    Column {
                        Text("Video Concept Prompt", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = videoPrompt,
                            onValueChange = { videoPrompt = it },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = InputBackground,
                                unfocusedContainerColor = InputBackground,
                                focusedBorderColor = CrimsonPrimary,
                                unfocusedBorderColor = InputBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.generateStoryboard(videoPrompt) },
                            enabled = !uiState.creativeLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_generate_storyboard")
                        ) {
                            if (uiState.creativeLoading) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Directing Scenes...")
                            } else {
                                Icon(Icons.Default.MovieCreation, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate AI Video Storyboard", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (storyboard != null && storyboard.scenes.isNotEmpty()) {
                    val scene = storyboard.scenes[activeSceneIndex.coerceIn(0, storyboard.scenes.lastIndex)]
                    Spacer(modifier = Modifier.height(14.dp))
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp),
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = ObsidianCard,
                        borderColor = CrimsonPrimary.copy(alpha = 0.6f)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(storyboard.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text("Mood: ${storyboard.mood}", color = SolarGold, fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { isPlayingReel = !isPlayingReel },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isPlayingReel) CyberBlue else CrimsonPrimary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(if (isPlayingReel) "Pause Reel" else "Play Reel", color = if (isPlayingReel) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Animated Cinema Viewport
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ObsidianBackground)
                                    .border(1.dp, CrimsonPrimary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = size.width / 2f + cos(phase) * 40f
                                    val cy = size.height / 2f + sin(phase) * 20f
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            listOf(CrimsonPrimary.copy(alpha = 0.55f), PurpleAura.copy(alpha = 0.25f), Color.Transparent),
                                            center = Offset(cx, cy),
                                            radius = size.minDimension * 0.8f
                                        ),
                                        radius = size.minDimension * 0.8f,
                                        center = Offset(cx, cy)
                                    )
                                }
                                Column(
                                    modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
                                ) {
                                    Text(
                                        text = "SCENE 0${scene.sceneNumber} / 0${storyboard.scenes.size}",
                                        color = ConnectedGreen,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(scene.title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text(scene.visualDirection, color = TextSecondary, fontSize = 11.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Narration: \"${scene.narration}\"", color = TextPrimary, fontSize = 12.sp)

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                storyboard.scenes.forEachIndexed { idx, s ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (idx == activeSceneIndex) CrimsonPrimary else ObsidianBackground)
                                            .clickable { activeSceneIndex = idx }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("S${s.sceneNumber}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.creativeError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(uiState.creativeError, color = SolarGold, fontSize = 12.sp, modifier = Modifier.padding(bottom = 24.dp))
            }
        }
    }
}

@Composable
private fun StudioTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) CrimsonPrimary else ObsidianCard)
            .border(1.dp, if (selected) CrimsonPrimary else ObsidianCardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SynthPresetChip(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianCardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
