package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.InteractiveMapView
import com.example.viewmodel.AlarmViewModel

@Composable
fun PermissionScreen(
    viewModel: AlarmViewModel,
    onPermissionGranted: () -> Unit
) {
    var showInfoModal by remember { mutableStateOf(false) }

    val primaryBlue = Color(0xFF004AC6)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF8F9FA),
                        Color(0xFFEDEEEF)
                    )
                )
            )
    ) {
        // Embedded map background layer with heavy styling for a modern visual backdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.15f)
        ) {
            InteractiveMapView(
                modifier = Modifier.fillMaxSize(),
                userLat = -23.5592,
                userLon = -46.6622,
                centerLat = -23.5592,
                centerLon = -46.6622,
                selectedLat = null,
                selectedLon = null,
                radiusInMeters = 500.0,
                onLocationTap = { _, _ -> },
                onCameraChange = { _, _ -> }
            )
        }

        // Header Header styling
        Text(
            text = "Sonecando",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = primaryBlue,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 28.dp)
        )

        // Contents Center area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant illustrative halo with Map pin
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(primaryBlue.copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center
            ) {
                // Outer subtle core
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(primaryBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Pin de localização",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    // Simulated floating notifications active icon
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 10.dp, end = 10.dp)
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = primaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Precisamos da sua localização",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF191C1D),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Para te acordar no ponto certo, precisamos acessar sua localização em segundo plano e enviar notificações.",
                fontSize = 16.sp,
                color = Color(0xFF434655),
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Action Primary button
            Button(
                onClick = {
                    viewModel.setPermissionGranted(true)
                    onPermissionGranted()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("permitir_acesso_button"),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                shape = RoundedCornerShape(100.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Permitir Acesso",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Support info why link
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showInfoModal = true }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = primaryBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Por que isso é necessário?",
                    fontSize = 14.sp,
                    color = primaryBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Trust factor seals at footer
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(0.6f)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = Color(0xFF737686)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Privacidade Protegida",
                    fontSize = 11.sp,
                    color = Color(0xFF737686),
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFC3C6D7))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(0.6f)
            ) {
                Icon(
                    imageVector = Icons.Default.BatterySaver,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = Color(0xFF737686)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Baixo consumo",
                    fontSize = 11.sp,
                    color = Color(0xFF737686),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Information dialog sheet modal overlay
        AnimatedVisibility(
            visible = showInfoModal,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            AlertDialog(
                onDismissRequest = { showInfoModal = false },
                title = {
                    Text(
                        text = "Sobre sua privacidade",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF191C1D)
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = primaryBlue,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Sua localização é processada localmente para disparar o alarme quando você entra no raio definido.",
                                fontSize = 14.sp,
                                color = Color(0xFF434655)
                            )
                        }

                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = primaryBlue,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Não vendemos seus dados para terceiros. Seus destinos e rotas permanecem privados de forma offline.",
                                fontSize = 14.sp,
                                color = Color(0xFF434655)
                            )
                        }

                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = primaryBlue,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "O acesso em segundo plano é necessário para continuar monitorando de forma estável enquanto a tela estiver desligada.",
                                fontSize = 14.sp,
                                color = Color(0xFF434655)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { showInfoModal = false }
                    ) {
                        Text(
                            text = "Entendi",
                            fontWeight = FontWeight.Bold,
                            color = primaryBlue
                        )
                    }
                },
                shape = RoundedCornerShape(28.dp),
                containerColor = Color.White
            )
        }
    }
}
