package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.GlassCard
import com.example.ui.theme.ConnectedGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.InputBackground
import com.example.ui.theme.InputBorder
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.SolarGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MyraUiState
import com.example.viewmodel.MyraViewModel
import com.google.android.gms.location.LocationServices
import kotlin.math.cos
import kotlin.math.sin

private val placeCategories = listOf("Cafes & Coffee", "Restaurants", "Hospitals & Clinics", "Metro & Transit", "Tech Hubs", "Parks")

@SuppressLint("MissingPermission")
@Composable
fun MapsExplorerScreen(
    viewModel: MyraViewModel,
    uiState: MyraUiState,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var areaInput by remember { mutableStateOf(uiState.areaLabel) }
    var searchCategory by remember { mutableStateOf(placeCategories[0]) }
    var hasLocationPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val fetchGps: () -> Unit = {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                viewModel.updateCoordinates(loc.latitude, loc.longitude, "GPS (${String.format("%.3f", loc.latitude)}, ${String.format("%.3f", loc.longitude)})")
                areaInput = "Live GPS Fix"
            } else {
                Toast.makeText(context, "GPS coordinates pending; enter city or tap Search.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_FINE_LOCATION] == true
        hasLocationPerm = granted
        if (granted) fetchGps()
    }

    val radarAnim = rememberInfiniteTransition(label = "radar_sweep")
    val sweepDeg by radarAnim.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .padding(horizontal = 18.dp)
            .testTag("maps_explorer_screen")
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("maps_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MAPS & RADAR EXPLORER",
                        color = CrimsonPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = "GPS Telemetry & Search-Grounded Local Discovery",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
                IconButton(
                    onClick = {
                        if (hasLocationPerm) {
                            fetchGps()
                        } else {
                            permLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier.testTag("btn_gps_fix")
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "Get GPS Location", tint = CyberBlue)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sci-Fi Spatial Radar Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0A0D14))
                    .border(1.dp, CyberBlue.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.minDimension * 0.43f

                    for (i in 1..3) {
                        drawCircle(
                            color = CyberBlue.copy(alpha = 0.22f),
                            radius = maxR * (i / 3f),
                            center = center,
                            style = Stroke(width = 1.5f)
                        )
                    }
                    drawLine(CyberBlue.copy(alpha = 0.2f), Offset(center.x - maxR, center.y), Offset(center.x + maxR, center.y))
                    drawLine(CyberBlue.copy(alpha = 0.2f), Offset(center.x, center.y - maxR), Offset(center.x, center.y + maxR))

                    val sweepRad = Math.toRadians(sweepDeg.toDouble())
                    drawLine(
                        brush = Brush.linearGradient(listOf(CyberBlue, Color.Transparent)),
                        start = center,
                        end = Offset(
                            center.x + (maxR * cos(sweepRad)).toFloat(),
                            center.y + (maxR * sin(sweepRad)).toFloat()
                        ),
                        strokeWidth = 3f
                    )

                    // Center user node
                    drawCircle(ConnectedGreen, radius = 8f, center = center)

                    // Discovered place blips
                    uiState.discoveredPlaces.forEachIndexed { idx, place ->
                        val rad = Math.toRadians(place.bearingDeg.toDouble())
                        val dist = maxR * (0.35f + (idx % 3) * 0.25f)
                        val px = center.x + (dist * cos(rad)).toFloat()
                        val py = center.y + (dist * sin(rad)).toFloat()
                        drawCircle(CrimsonPrimary, radius = 9f, center = Offset(px, py))
                        drawCircle(Color.White, radius = 3.5f, center = Offset(px, py))
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                ) {
                    Text(
                        text = "LAT ${String.format("%.4f", uiState.currentLat)} • LNG ${String.format("%.4f", uiState.currentLng)}",
                        color = CyberBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (hasLocationPerm) "GPS Sensor Ready" else "Tap Target Icon for GPS",
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Area & Category Search Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                backgroundColor = ObsidianCard,
                borderColor = ObsidianCardBorder
            ) {
                Column {
                    OutlinedTextField(
                        value = areaInput,
                        onValueChange = {
                            areaInput = it
                            viewModel.updateCoordinates(uiState.currentLat, uiState.currentLng, it)
                        },
                        label = { Text("City / Area / Coordinates", color = TextSecondary, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = InputBackground,
                            unfocusedContainerColor = InputBackground,
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = InputBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(placeCategories) { cat ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (searchCategory == cat) CrimsonPrimary else ObsidianBackground)
                                    .border(1.dp, if (searchCategory == cat) CrimsonPrimary else ObsidianCardBorder, RoundedCornerShape(12.dp))
                                    .clickable { searchCategory = cat }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(cat, color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.searchNearbyPlaces(searchCategory) },
                        enabled = !uiState.mapsLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("btn_scan_places")
                    ) {
                        if (uiState.mapsLoading) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scanning Sector...")
                        } else {
                            Icon(Icons.Default.Search, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scan Nearby $searchCategory", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (uiState.mapsError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(uiState.mapsError, color = SolarGold, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(14.dp))
        }

        items(uiState.discoveredPlaces) { place ->
            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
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
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(place.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(place.distanceLabel, color = ConnectedGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(place.address, color = CyberBlue, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(place.summary, color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val lat = uiState.currentLat + place.latOffset
                                val lng = uiState.currentLng + place.lngOffset
                                val geoUri = Uri.parse("geo:$lat,$lng?q=${Uri.encode(place.name)}")
                                val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching { context.startActivity(mapIntent) }
                                    .onFailure {
                                        Toast.makeText(context, "No maps app found to open location.", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = "Open Maps", modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Google Maps", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.savePlaceToVault(place)
                                Toast.makeText(context, "Saved to SQL Vault!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianBackground, contentColor = TextPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(38.dp).border(1.dp, ObsidianCardBorder, RoundedCornerShape(10.dp))
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = "Save Place", tint = CrimsonPrimary, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Save SQL", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        if (uiState.savedPlaces.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text("Saved Places (${uiState.savedPlaces.size})", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(uiState.savedPlaces, key = { it.id }) { saved ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    backgroundColor = ObsidianCard,
                    borderColor = ConnectedGreen.copy(alpha = 0.4f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(saved.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("${saved.category} • ${saved.address}", color = TextSecondary, fontSize = 11.sp)
                        }
                        Text(
                            text = "Remove",
                            color = CrimsonPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { viewModel.deletePlaceFromVault(saved.id) }.padding(6.dp)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(28.dp)) }
    }
}
