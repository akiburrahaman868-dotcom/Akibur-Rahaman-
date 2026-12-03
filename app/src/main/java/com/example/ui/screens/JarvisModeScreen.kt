package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.ConnectedGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.InputBackground
import com.example.ui.theme.InputBorder
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MyraViewModel

@Composable
fun JarvisModeScreen(
    viewModel: MyraViewModel,
    onBack: () -> Unit
) {
    var jarvisLinked by remember { mutableStateOf(true) }
    var commandInput by remember { mutableStateOf("") }
    val terminalLogs = remember {
        mutableStateListOf(
            "[SYSTEM] J.A.R.V.I.S. Core v4.8 booted.",
            "[NETWORK] Host link encrypted over SSL (TLS 1.3).",
            "[STATUS] 8 Cores online. Standing by for voice or CLI directives."
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .testTag("jarvis_mode_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            text = "JARVIS MODE",
                            color = CrimsonPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Autonomous PC Assistant & System Command Matrix",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Connection Node Banner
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
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (jarvisLinked) ConnectedGreen.copy(alpha = 0.15f) else CrimsonPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Computer,
                                contentDescription = "Node",
                                tint = if (jarvisLinked) ConnectedGreen else CrimsonPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WORKSTATION-PRIME",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (jarvisLinked) "Latency: 6ms • Secure WebSocket Active" else "Disconnected",
                                color = if (jarvisLinked) ConnectedGreen else TextMuted,
                                fontSize = 12.sp
                            )
                        }

                        Button(
                            onClick = {
                                jarvisLinked = !jarvisLinked
                                terminalLogs.add(if (jarvisLinked) "[NODE] Re-established secure bridge." else "[NODE] Bridge severed.")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (jarvisLinked) Color(0xFF262635) else CrimsonPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (jarvisLinked) "Linked" else "Pair Host", fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Hardware Telemetry Gauges
                Text(
                    text = "Live Hardware Telemetry",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        title = "CPU Neural Load",
                        value = "19.4%",
                        sub = "3.4 GHz Clock",
                        progress = 0.20f,
                        color = CrimsonPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    MetricBox(
                        title = "Unified RAM",
                        value = "14.8 GB",
                        sub = "of 32 GB",
                        progress = 0.46f,
                        color = CyberBlue,
                        modifier = Modifier.weight(1f)
                    )

                    MetricBox(
                        title = "NPU Thermals",
                        value = "41°C",
                        sub = "Optimal Cool",
                        progress = 0.32f,
                        color = NeonGreen,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Interactive Terminal Console
                Text(
                    text = "JARVIS Neural CLI Terminal",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Terminal Box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF07070B))
                        .border(1.dp, CrimsonPrimary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Terminal, contentDescription = "Terminal", tint = CrimsonPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("jarvis@myra-core:~$", color = NeonGreen, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    terminalLogs.takeLast(5).forEach { log ->
                        Text(
                            text = log,
                            color = if (log.startsWith("[ERROR]")) CrimsonPrimary else TextSecondary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Terminal Input Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(InputBackground)
                            .border(1.dp, InputBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = commandInput,
                            onValueChange = { commandInput = it },
                            placeholder = { Text("type 'help', 'status', 'clean'...", color = TextMuted, fontSize = 12.sp) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        IconButton(onClick = {
                            if (commandInput.isNotBlank()) {
                                val cmd = commandInput.trim().lowercase()
                                terminalLogs.add("> $commandInput")
                                when (cmd) {
                                    "help" -> terminalLogs.add("[SYS] Available: status, ping, clean, diagnose, boost")
                                    "status" -> terminalLogs.add("[STATUS] All telemetry nominal. 0 faults.")
                                    "ping" -> terminalLogs.add("[PING] Round-trip latency: 4.2ms to Gemini LPU cluster.")
                                    "clean" -> terminalLogs.add("[SYS] Flushed 2.4 GB transient cache. Memory freed.")
                                    "boost" -> terminalLogs.add("[BOOST] Overclocking neural bus to max throughput.")
                                    else -> terminalLogs.add("[EXEC] Running: $commandInput... Completed successfully.")
                                }
                                commandInput = ""
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Run", tint = CrimsonPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Autonomous Commands Quick Grid
                Text(
                    text = "One-Touch Assistant Actions",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                CommandActionItem(
                    title = "Run Full System Diagnostics",
                    desc = "Tests all sensor buses, NPU threads and network encryption",
                    icon = Icons.Default.Speed,
                    onClick = {
                        terminalLogs.add("[DIAG] Starting full diagnostics...")
                        terminalLogs.add("[DIAG] Sensors: PASS | NPU: PASS | Crypto: PASS")
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                CommandActionItem(
                    title = "Flush Memory & Purge Cache",
                    desc = "Optimizes RAM allocations and dumps dead threads",
                    icon = Icons.Default.Memory,
                    onClick = {
                        terminalLogs.add("[MEM] 1.8 GB memory reclaimed. Performance maximized.")
                    }
                )

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    sub: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        backgroundColor = ObsidianCard,
        borderColor = ObsidianCardBorder
    ) {
        Column {
            Text(title, color = TextMuted, fontSize = 10.sp, maxLines = 1)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(sub, color = TextSecondary, fontSize = 10.sp, maxLines = 1)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = color,
                trackColor = ObsidianBackground
            )
        }
    }
}

@Composable
private fun CommandActionItem(
    title: String,
    desc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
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
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CrimsonPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = CrimsonPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = desc,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}
