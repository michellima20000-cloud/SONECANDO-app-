package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.InteractiveMapView
import com.example.viewmodel.AlarmViewModel

@Composable
fun SetupAlarmScreen(
    viewModel: AlarmViewModel,
    onNavigateBack: () -> Unit
) {
    val userLat by viewModel.userLatitude.collectAsState()
    val userLon by viewModel.userLongitude.collectAsState()
    val mapCenterLat by viewModel.mapCenterLat.collectAsState()
    val mapCenterLon by viewModel.mapCenterLon.collectAsState()
    val selectedLat by viewModel.selectedLat.collectAsState()
    val selectedLon by viewModel.selectedLon.collectAsState()
    val radiusInMeters by viewModel.radiusInMeters.collectAsState()
    val destinationName by viewModel.destinationName.collectAsState()

    val primaryBlue = Color(0xFF004AC6)

    val displayedRadiusLabel = remember(radiusInMeters) {
        if (radiusInMeters >= 1000.0) "${"%.1f".format(radiusInMeters / 1000.0)}km"
        else "${radiusInMeters.toInt()}m"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Embed live background Map centred on chosen coordinates
        InteractiveMapView(
            modifier = Modifier.fillMaxSize(),
            userLat = userLat,
            userLon = userLon,
            centerLat = selectedLat ?: mapCenterLat,
            centerLon = selectedLon ?: mapCenterLon,
            selectedLat = selectedLat,
            selectedLon = selectedLon,
            radiusInMeters = radiusInMeters,
            onLocationTap = { _, _ -> },
            onCameraChange = { _, _ -> }
        )

        // Navigation elements: back chevron at top left
        Box(
            modifier = Modifier
                .padding(top = 28.dp, start = 16.dp)
                .align(Alignment.TopStart)
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.White, CircleShape)
                    .border(1.dp, Color(0xFFC3C6D7).copy(alpha = 0.5f), CircleShape)
                    .testTag("setup_back_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Voltar para o mapa",
                    tint = Color(0xFF191C1D)
                )
            }
        }

        // Active State Radar Badge inside top center
        Box(
            modifier = Modifier
                .padding(top = 28.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(primaryBlue, CircleShape)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Radar,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Raio: $displayedRadiusLabel",
                    fontSize = 14.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Config sheet card aligned at bottom
        Card(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Drag marker line
                Box(
                    modifier = Modifier
                        .size(48.dp, 6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFC3C6D7))
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Configuração do Alarme",
                        fontSize = 14.sp,
                        color = Color(0xFF434655),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Me avise quando eu estiver a:",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF191C1D),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Trio design spacing buttons (500m, 1km, 2km)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Button 500m
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (radiusInMeters == 500.0) primaryBlue.copy(alpha = 0.1f)
                                else Color(0xFFF3F4F5)
                            )
                            .border(
                                width = 2.dp,
                                color = if (radiusInMeters == 500.0) primaryBlue else Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.setRadius(500.0) }
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.NearMe,
                                contentDescription = null,
                                tint = if (radiusInMeters == 500.0) primaryBlue else Color(0xFF434655),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "500m",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (radiusInMeters == 500.0) primaryBlue else Color(0xFF191C1D)
                            )
                        }
                    }

                    // Button 1km
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (radiusInMeters == 1000.0) primaryBlue.copy(alpha = 0.1f)
                                else Color(0xFFF3F4F5)
                            )
                            .border(
                                width = 2.dp,
                                color = if (radiusInMeters == 1000.0) primaryBlue else Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.setRadius(1000.0) }
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Straighten,
                                contentDescription = null,
                                tint = if (radiusInMeters == 1000.0) primaryBlue else Color(0xFF434655),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "1km",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (radiusInMeters == 1000.0) primaryBlue else Color(0xFF191C1D)
                            )
                        }
                    }

                    // Button 2km
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (radiusInMeters == 2000.0) primaryBlue.copy(alpha = 0.1f)
                                else Color(0xFFF3F4F5)
                            )
                            .border(
                                width = 2.dp,
                                color = if (radiusInMeters == 2000.0) primaryBlue else Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.setRadius(2000.0) }
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.TravelExplore,
                                contentDescription = null,
                                tint = if (radiusInMeters == 2000.0) primaryBlue else Color(0xFF434655),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "2km",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (radiusInMeters == 2000.0) primaryBlue else Color(0xFF191C1D)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Custom slider for precision geofencing
                Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                    Slider(
                        value = radiusInMeters.toFloat(),
                        onValueChange = { viewModel.setRadius(it.toDouble()) },
                        valueRange = 200f..5000f,
                        steps = 48,
                        colors = SliderDefaults.colors(
                            thumbColor = primaryBlue,
                            activeTrackColor = primaryBlue,
                            inactiveTrackColor = Color(0xFFEDEEEF)
                        ),
                        modifier = Modifier.testTag("radius_adjustment_slider")
                    )

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().alpha(0.7f)
                    ) {
                        Text(text = "200m", fontSize = 12.sp, color = Color(0xFF434655), fontWeight = FontWeight.Medium)
                        Text(text = "5km", fontSize = 12.sp, color = Color(0xFF434655), fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Principal trigger activation button "Iniciar Alarme"
                Button(
                    onClick = {
                        viewModel.armLocationAlarm()
                        onNavigateBack() // Redirect dynamically back to map where they instantly track!
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("iniciar_alarme_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AlarmOn,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Iniciar Alarme",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
