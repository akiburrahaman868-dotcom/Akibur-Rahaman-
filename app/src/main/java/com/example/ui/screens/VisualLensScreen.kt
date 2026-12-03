package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.NavDestination
import com.example.ui.theme.ConnectedGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MyraUiState
import com.example.viewmodel.MyraViewModel

private val sceneModes = listOf("Live Lens", "Text OCR", "Code Tokenizer", "Object Breakdown")

@Composable
fun VisualLensScreen(
    viewModel: MyraViewModel,
    uiState: MyraUiState,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedMode by remember { mutableStateOf("Live Lens") }
    var pickedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    pickedBitmap = bmp
                    if (bmp != null) {
                        viewModel.analyzeLensImage(
                            bitmap = bmp,
                            mode = selectedMode,
                            customPrompt = "Analyze this image in $selectedMode mode."
                        )
                    }
                }
            }
        }
    }

    val transition = rememberInfiniteTransition(label = "scan_laser")
    val laserY by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .testTag("visual_lens_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text("VISUAL LENS", color = CrimsonPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Gemini Multimodal Photo & OCR Vision", color = TextSecondary, fontSize = 11.sp)
            }
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sceneModes) { mode ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selectedMode == mode) CrimsonPrimary else ObsidianCard)
                        .border(1.dp, if (selectedMode == mode) CrimsonPrimary else ObsidianCardBorder, RoundedCornerShape(16.dp))
                        .clickable {
                            selectedMode = mode
                            pickedBitmap?.let { bmp ->
                                viewModel.analyzeLensImage(bmp, mode, "Analyze this image in $mode mode.")
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(mode, color = if (selectedMode == mode) Color.White else TextSecondary, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0C0C14))
                .border(1.5.dp, ObsidianCardBorder, RoundedCornerShape(24.dp))
        ) {
            if (pickedBitmap != null) {
                Image(
                    bitmap = pickedBitmap!!.asImageBitmap(),
                    contentDescription = "Selected photo for Visual Lens",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val bracketLen = 32.dp.toPx()
                val bracketStroke = 2.5.dp.toPx()

                drawLine(CrimsonPrimary, Offset(20f, 20f), Offset(20f + bracketLen, 20f), bracketStroke)
                drawLine(CrimsonPrimary, Offset(20f, 20f), Offset(20f, 20f + bracketLen), bracketStroke)
                drawLine(CrimsonPrimary, Offset(w - 20f, 20f), Offset(w - 20f - bracketLen, 20f), bracketStroke)
                drawLine(CrimsonPrimary, Offset(w - 20f, 20f), Offset(w - 20f, 20f + bracketLen), bracketStroke)
                drawLine(CrimsonPrimary, Offset(20f, h - 20f), Offset(20f + bracketLen, h - 20f), bracketStroke)
                drawLine(CrimsonPrimary, Offset(20f, h - 20f), Offset(20f, h - 20f - bracketLen), bracketStroke)
                drawLine(CrimsonPrimary, Offset(w - 20f, h - 20f), Offset(w - 20f - bracketLen, h - 20f), bracketStroke)
                drawLine(CrimsonPrimary, Offset(w - 20f, h - 20f), Offset(w - 20f, h - 20f - bracketLen), bracketStroke)

                val beamY = h * laserY
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, CrimsonPrimary, Color.White, CrimsonPrimary, Color.Transparent)),
                    start = Offset(0f, beamY),
                    end = Offset(w, beamY),
                    strokeWidth = 3.dp.toPx()
                )
            }

            Column(modifier = Modifier.align(Alignment.TopStart).padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(NeonGreen))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("NEURAL VISION: $selectedMode", color = NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Text("ENGINE: GEMINI 2.5 MULTIMODAL", color = TextMuted, fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(18.dp),
            backgroundColor = ObsidianCard,
            borderColor = ObsidianCardBorder
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DocumentScanner, contentDescription = "Analysis", tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Visual Intelligence", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    if (uiState.visionLoading) {
                        CircularProgressIndicator(color = CrimsonPrimary, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Photo Picker Ready", color = ConnectedGreen, fontSize = 11.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(uiState.visionAnalysisResult, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary, contentColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_lens_pick_photo")
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Select Photo", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (pickedBitmap == null) "Select Photo" else "Analyze New", fontSize = 13.sp)
            }

            Button(
                onClick = {
                    val bmp = pickedBitmap
                    if (bmp != null) {
                        viewModel.analyzeLensImage(bmp, selectedMode, "Extract all details and insights in $selectedMode mode.")
                    } else {
                        viewModel.sendUserMessage("Explain what Visual Lens can analyze in $selectedMode mode.")
                        viewModel.navigateToMainTab(NavDestination.CHAT)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianCard, contentColor = TextPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(48.dp).border(1.dp, ObsidianCardBorder, RoundedCornerShape(16.dp))
            ) {
                Icon(
                    imageVector = if (pickedBitmap != null) Icons.Default.Camera else Icons.Default.ChatBubbleOutline,
                    contentDescription = "Re-scan or Ask AI",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (pickedBitmap != null) "Re-Analyze" else "Ask AI", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }
}
