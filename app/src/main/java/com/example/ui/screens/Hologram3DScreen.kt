package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class Vec3(val x: Float, val y: Float, val z: Float)
private data class Edge3(val a: Int, val b: Int, val color: Color)

private val holoModels = listOf("MYRA Reactor Core", "Orbital Ring System", "Stealth Interceptor", "DNA Double Helix")

@Composable
fun Hologram3DScreen(
    onBack: () -> Unit
) {
    var selectedModel by remember { mutableIntStateOf(0) }
    var yaw by remember { mutableFloatStateOf(0.5f) }
    var pitch by remember { mutableFloatStateOf(0.35f) }
    var zoom by remember { mutableFloatStateOf(1.0f) }
    var autoRotate by remember { mutableStateOf(true) }
    var wireframeOnly by remember { mutableStateOf(false) }

    LaunchedEffect(autoRotate) {
        while (autoRotate) {
            delay(16L)
            yaw += 0.018f
        }
    }

    val (vertices, edges) = remember(selectedModel) {
        buildHoloGeometry(selectedModel)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .testTag("hologram_3d_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("hologram_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "3D HOLOGRAM ENGINE",
                    color = CrimsonPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp
                )
                Text(
                    text = "Interactive 3D Orbit • Drag & Pinch to Inspect",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
            IconButton(onClick = { autoRotate = !autoRotate }) {
                Icon(
                    imageVector = if (autoRotate) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Toggle Auto-Spin",
                    tint = CyberBlue
                )
            }
        }

        // Model Selector
        LazyRow(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(holoModels) { index, title ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selectedModel == index) CrimsonPrimary else ObsidianCard)
                        .border(1.dp, if (selectedModel == index) CrimsonPrimary else ObsidianCardBorder, RoundedCornerShape(14.dp))
                        .clickable { selectedModel = index }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive 3D Viewport Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF060911))
                .border(1.dp, CyberBlue.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        yaw += pan.x * 0.008f
                        pitch = (pitch + pan.y * 0.008f).coerceIn(-1.45f, 1.45f)
                        zoom = (zoom * gestureZoom).coerceIn(0.55f, 2.1f)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val scale = size.minDimension * 0.32f * zoom

                // Holographic projection base ring
                drawOval(
                    brush = Brush.radialGradient(listOf(CyberBlue.copy(alpha = 0.25f), Color.Transparent)),
                    topLeft = Offset(cx - scale * 1.15f, cy + scale * 0.72f),
                    size = androidx.compose.ui.geometry.Size(scale * 2.3f, scale * 0.45f)
                )

                val cosY = cos(yaw)
                val sinY = sin(yaw)
                val cosP = cos(pitch)
                val sinP = sin(pitch)

                val projected = vertices.map { v ->
                    // Rotate Y
                    val x1 = v.x * cosY - v.z * sinY
                    val z1 = v.x * sinY + v.z * cosY
                    // Rotate X (pitch)
                    val y2 = v.y * cosP - z1 * sinP
                    val z2 = v.y * sinP + z1 * cosP

                    val depth = (3.4f / (3.4f - z2)).coerceIn(0.4f, 2.2f)
                    Triple(cx + x1 * scale * depth, cy + y2 * scale * depth, z2)
                }

                // Painter's algorithm depth-sorted edges
                val sortedEdges = edges.sortedBy { edge ->
                    (projected[edge.a].third + projected[edge.b].third) * 0.5f
                }

                for (edge in sortedEdges) {
                    val pA = projected[edge.a]
                    val pB = projected[edge.b]
                    val avgZ = (pA.third + pB.third) * 0.5f
                    val alpha = ((avgZ + 1.5f) / 3.0f).coerceIn(0.25f, 1.0f)

                    if (!wireframeOnly) {
                        drawLine(
                            color = edge.color.copy(alpha = alpha * 0.28f),
                            start = Offset(pA.first, pA.second),
                            end = Offset(pB.first, pB.second),
                            strokeWidth = 7f
                        )
                    }
                    drawLine(
                        color = edge.color.copy(alpha = alpha),
                        start = Offset(pA.first, pA.second),
                        end = Offset(pB.first, pB.second),
                        strokeWidth = 2.4f
                    )
                }

                // Glowing vertex nodes
                projected.forEach { (px, py, pz) ->
                    val alpha = ((pz + 1.5f) / 3.0f).coerceIn(0.25f, 1.0f)
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.85f),
                        radius = 3.2f,
                        center = Offset(px, py)
                    )
                }
            }

            Column(modifier = Modifier.align(Alignment.TopStart).padding(16.dp)) {
                Text(holoModels[selectedModel].uppercase(), color = CyberBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("VERTS: ${vertices.size} • EDGES: ${edges.size}", color = ConnectedGreen, fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            shape = RoundedCornerShape(16.dp),
            backgroundColor = ObsidianCard,
            borderColor = ObsidianCardBorder
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Zoom: ${String.format("%.1fx", zoom)}", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (wireframeOnly) CyberBlue else ObsidianBackground)
                            .border(1.dp, CyberBlue.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .clickable { wireframeOnly = !wireframeOnly }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (wireframeOnly) "Wireframe Mode" else "Glow Shader Mode",
                            color = if (wireframeOnly) Color.Black else CyberBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Slider(
                    value = zoom,
                    onValueChange = { zoom = it },
                    valueRange = 0.55f..2.1f,
                    colors = SliderDefaults.colors(thumbColor = CrimsonPrimary, activeTrackColor = CrimsonPrimary)
                )
            }
        }
    }
}

private fun buildHoloGeometry(modelIdx: Int): Pair<List<Vec3>, List<Edge3>> {
    val verts = mutableListOf<Vec3>()
    val edges = mutableListOf<Edge3>()

    when (modelIdx) {
        0 -> {
            // MYRA Reactor Core: Octahedron inside Rotating Cube + Equatorial Ring
            val c = 0.72f
            val cube = listOf(
                Vec3(-c, -c, -c), Vec3(c, -c, -c), Vec3(c, c, -c), Vec3(-c, c, -c),
                Vec3(-c, -c, c), Vec3(c, -c, c), Vec3(c, c, c), Vec3(-c, c, c)
            )
            verts.addAll(cube)
            val cubePairs = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 0, 4 to 5, 5 to 6, 6 to 7, 7 to 4, 0 to 4, 1 to 5, 2 to 6, 3 to 7)
            cubePairs.forEach { edges += Edge3(it.first, it.second, CyberBlue) }

            val base = verts.size
            val r = 0.48f
            verts.addAll(listOf(Vec3(0f, -r, 0f), Vec3(r, 0f, 0f), Vec3(0f, 0f, r), Vec3(-r, 0f, 0f), Vec3(0f, 0f, -r), Vec3(0f, r, 0f)))
            for (i in 1..4) {
                val next = if (i == 4) 1 else i + 1
                edges += Edge3(base, base + i, CrimsonPrimary)
                edges += Edge3(base + 5, base + i, CrimsonPrimary)
                edges += Edge3(base + i, base + next, SolarGold)
            }
        }
        1 -> {
            // Orbital Planet Sphere + Tilted Rings
            val latSteps = 6
            val lonSteps = 14
            for (i in 0..latSteps) {
                val theta = PI * i / latSteps
                for (j in 0 until lonSteps) {
                    val phi = 2 * PI * j / lonSteps
                    val x = (0.58 * sin(theta) * cos(phi)).toFloat()
                    val y = (0.58 * cos(theta)).toFloat()
                    val z = (0.58 * sin(theta) * sin(phi)).toFloat()
                    verts += Vec3(x, y, z)
                }
            }
            for (i in 0 until latSteps) {
                for (j in 0 until lonSteps) {
                    val cur = i * lonSteps + j
                    val nextLon = i * lonSteps + (j + 1) % lonSteps
                    val below = (i + 1) * lonSteps + j
                    edges += Edge3(cur, nextLon, CyberBlue)
                    edges += Edge3(cur, below, CyberBlue)
                }
            }
            val ringStart = verts.size
            val ringPts = 28
            for (k in 0 until ringPts) {
                val a = 2 * PI * k / ringPts
                val rx = (1.12 * cos(a)).toFloat()
                val rz = (1.12 * sin(a)).toFloat()
                verts += Vec3(rx, rz * 0.28f, rz)
            }
            for (k in 0 until ringPts) {
                edges += Edge3(ringStart + k, ringStart + (k + 1) % ringPts, CrimsonPrimary)
            }
        }
        2 -> {
            // Stealth Interceptor Jet
            verts.addAll(
                listOf(
                    Vec3(0f, 0f, 1.15f),     // 0 Nose
                    Vec3(-0.22f, -0.1f, 0.2f), // 1 Left Fuselage
                    Vec3(0.22f, -0.1f, 0.2f),  // 2 Right Fuselage
                    Vec3(0f, 0.22f, 0.1f),   // 3 Canopy top
                    Vec3(-1.05f, 0.05f, -0.55f), // 4 Left Wingtip
                    Vec3(1.05f, 0.05f, -0.55f),  // 5 Right Wingtip
                    Vec3(-0.3f, 0f, -0.8f),  // 6 Left Tail
                    Vec3(0.3f, 0f, -0.8f),   // 7 Right Tail
                    Vec3(-0.42f, -0.35f, -0.85f), // 8 Left Fin
                    Vec3(0.42f, -0.35f, -0.85f)   // 9 Right Fin
                )
            )
            val shipEdges = listOf(
                0 to 1, 0 to 2, 0 to 3, 1 to 3, 2 to 3,
                1 to 4, 4 to 6, 6 to 1, 2 to 5, 5 to 7, 7 to 2,
                6 to 7, 6 to 8, 8 to 1, 7 to 9, 9 to 2
            )
            shipEdges.forEachIndexed { idx, p ->
                edges += Edge3(p.first, p.second, if (idx < 5) CrimsonPrimary else CyberBlue)
            }
        }
        else -> {
            // DNA Double Helix Matrix
            val rungs = 16
            for (i in 0 until rungs) {
                val y = -1.0f + (2.0f * i / (rungs - 1))
                val angle = i * 0.55f
                val r = 0.62f
                verts += Vec3(r * cos(angle), y, r * sin(angle))
                verts += Vec3(-r * cos(angle), y, -r * sin(angle))
            }
            for (i in 0 until rungs) {
                val a = i * 2
                val b = i * 2 + 1
                edges += Edge3(a, b, ConnectedGreen)
                if (i < rungs - 1) {
                    edges += Edge3(a, a + 2, CrimsonPrimary)
                    edges += Edge3(b, b + 2, CyberBlue)
                }
            }
        }
    }
    return verts to edges
}
