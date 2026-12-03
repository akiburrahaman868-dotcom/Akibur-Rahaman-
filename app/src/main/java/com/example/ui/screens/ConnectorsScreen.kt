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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiConnector
import com.example.model.ConnectorCategory
import com.example.ui.components.GlassCard
import com.example.ui.theme.ConnectedGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.InputBackground
import com.example.ui.theme.InputBorder
import com.example.ui.theme.NotConnectedBadge
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ConnectorFilter
import com.example.viewmodel.MyraUiState
import com.example.viewmodel.MyraViewModel

@Composable
fun ConnectorsScreen(
    viewModel: MyraViewModel,
    uiState: MyraUiState,
    onBack: () -> Unit
) {
    var selectedConnectorForDialog by remember { mutableStateOf<AiConnector?>(null) }
    var apiKeyInput by remember { mutableStateOf("") }

    val connectedCount = uiState.connectors.count { it.isConnected }
    val totalCount = 20

    val filteredList = uiState.connectors.filter { connector ->
        val matchesSearch = connector.name.contains(uiState.connectorSearchQuery, ignoreCase = true) ||
                connector.subtitle.contains(uiState.connectorSearchQuery, ignoreCase = true)
        val matchesCategory = when (uiState.connectorFilter) {
            ConnectorFilter.ALL -> true
            ConnectorFilter.CONNECTED -> connector.isConnected
            ConnectorFilter.NOT_CONNECTED -> !connector.isConnected
        }
        matchesSearch && matchesCategory
    }

    val aiModels = filteredList.filter { it.category == ConnectorCategory.AI_MODELS }
    val creativeModels = filteredList.filter { it.category == ConnectorCategory.CREATIVE }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .testTag("connectors_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Top Header (Screenshot 5/8 replica)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("connectors_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Column {
                        Text(
                            text = "Connectors",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$connectedCount of $totalCount connected",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(InputBackground)
                        .border(1.dp, InputBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    TextField(
                        value = uiState.connectorSearchQuery,
                        onValueChange = { viewModel.setConnectorSearchQuery(it) },
                        placeholder = {
                            Text(
                                text = "Search connectors...",
                                color = TextMuted,
                                fontSize = 14.sp
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("connectors_search_input"),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Filter Chips (Screenshot 5/8 replica)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChipPill(
                        label = "All",
                        isSelected = uiState.connectorFilter == ConnectorFilter.ALL,
                        onClick = { viewModel.setConnectorFilter(ConnectorFilter.ALL) }
                    )
                    FilterChipPill(
                        label = "Connected",
                        isSelected = uiState.connectorFilter == ConnectorFilter.CONNECTED,
                        onClick = { viewModel.setConnectorFilter(ConnectorFilter.CONNECTED) }
                    )
                    FilterChipPill(
                        label = "Not Connected",
                        isSelected = uiState.connectorFilter == ConnectorFilter.NOT_CONNECTED,
                        onClick = { viewModel.setConnectorFilter(ConnectorFilter.NOT_CONNECTED) }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // AI & Models Section
            if (aiModels.isNotEmpty()) {
                item {
                    Text(
                        text = "AI & Models",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                items(aiModels, key = { it.id }) { connector ->
                    ConnectorItemCard(
                        connector = connector,
                        onClick = {
                            selectedConnectorForDialog = connector
                            apiKeyInput = connector.apiKey
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            // Creative Section
            if (creativeModels.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Creative",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                items(creativeModels, key = { it.id }) { connector ->
                    ConnectorItemCard(
                        connector = connector,
                        onClick = {
                            selectedConnectorForDialog = connector
                            apiKeyInput = connector.apiKey
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        // Connection / Key Configuration Modal
        selectedConnectorForDialog?.let { conn ->
            AlertDialog(
                onDismissRequest = { selectedConnectorForDialog = null },
                containerColor = ObsidianCard,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = conn.initial,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = conn.name,
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Column {
                        Text(
                            text = conn.description,
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Status: ${if (conn.isConnected) "Active & Synced" else "Disconnected"}",
                            color = if (conn.isConnected) ConnectedGreen else CrimsonPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = { apiKeyInput = it },
                            label = { Text("API Key (Optional)", color = TextMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = CrimsonPrimary,
                                unfocusedBorderColor = InputBorder
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.toggleConnector(conn.id)
                            selectedConnectorForDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (conn.isConnected) Color(0xFF333344) else CrimsonPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (conn.isConnected) "Disconnect" else "Connect Now")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedConnectorForDialog = null }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) CrimsonPrimary else ObsidianCard)
            .border(
                1.dp,
                if (isSelected) CrimsonPrimary else ObsidianCardBorder,
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.White else TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun ConnectorItemCard(
    connector: AiConnector,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = ObsidianCard,
        borderColor = ObsidianCardBorder,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular initial badge (Screenshot 5/8 replica)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = connector.initial,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = connector.name,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = connector.subtitle,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Status Badge (Screenshot 5/8 replica)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (connector.isConnected) ConnectedGreen.copy(alpha = 0.15f) else NotConnectedBadge)
                    .border(
                        1.dp,
                        if (connector.isConnected) ConnectedGreen.copy(alpha = 0.5f) else Color.Transparent,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (connector.isConnected) "Connected" else "Not connected",
                    color = if (connector.isConnected) ConnectedGreen else TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
