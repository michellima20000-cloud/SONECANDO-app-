package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

// Representation of street mapping
data class MapStreet(val name: String, val startLat: Double, val startLon: Double, val endLat: Double, val endLon: Double, val isPrimary: Boolean = false)
data class MapLandmark(val name: String, val lat: Double, val lon: Double, val type: String)

@Composable
fun InteractiveMapView(
    modifier: Modifier = Modifier,
    userLat: Double,
    userLon: Double,
    centerLat: Double,
    centerLon: Double,
    selectedLat: Double?,
    selectedLon: Double?,
    radiusInMeters: Double,
    onLocationTap: (Double, Double) -> Unit,
    onCameraChange: (Double, Double) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()

    // Interactive zoom and pan states
    var scaleFactor by remember { mutableStateOf(1f) }
    var translationOffset by remember { mutableStateOf(Offset.Zero) }

    // Pulsing circle factor for target
    var pulseAnim by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (coroutineScope.isActive) {
            launch {
                for (i in 0..100) {
                    pulseAnim = i / 100f
                    kotlinx.coroutines.delay(20)
                }
            }
            kotlinx.coroutines.delay(2000)
        }
    }

    // Base mock map features around Avenida Paulista, SP
    val streets = remember {
        listOf(
            MapStreet("Avenida Paulista", -23.5570, -46.6660, -23.5690, -46.6430, isPrimary = true),
            MapStreet("Alameda Santos", -23.5590, -46.6640, -23.5710, -46.6410),
            MapStreet("Alameda Jaú", -23.5560, -46.6670, -23.5680, -46.6440),
            MapStreet("Rua Augusta", -23.5530, -46.6630, -23.5630, -46.6580),
            MapStreet("Alameda Casa Branca", -23.5550, -46.6600, -23.5663, -46.6540),
            MapStreet("Rua Peixoto Gomide", -23.5575, -46.6570, -23.5685, -46.6515),
            MapStreet("Rua Pamplona", -23.5595, -46.6545, -23.5715, -46.6490),
            MapStreet("Alameda Campinas", -23.5605, -46.6525, -23.5725, -46.6470),
            MapStreet("Rua Augusta (Norte)", -23.5530, -46.6630, -23.5410, -46.6680)
        )
    }

    val landmarks = remember {
        listOf(
            MapLandmark("MASP (Museu de Arte)", -23.5615, -46.6560, "museum"),
            MapLandmark("Parque Trianon", -23.5628, -46.6542, "park"),
            MapLandmark("Shopping Cidade SP", -23.5598, -46.6506, "mall"),
            MapLandmark("Estação Consolação 🚇", -23.5585, -46.6600, "station"),
            MapLandmark("Estação Trianon-Masp 🚇", -23.5610, -46.6550, "station"),
            MapLandmark("Estação Brigadeiro 🚇", -23.5682, -46.6472, "station")
        )
    }

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scaleFactor = (scaleFactor * zoomChange).coerceIn(0.5f, 3f)
        val latChange = -(panChange.y / (180000.0 * scaleFactor))
        val lonChange = (panChange.x / (180000.0 * scaleFactor))
        onCameraChange(centerLat + latChange, centerLon + lonChange)
    }

    // Palette configs
    val gridColor = Color(0xFFE2E8F0)
    val streetColor = Color(0xFFF1F5F9)
    val mainStreetColor = Color(0xFFCBD5E1)
    val parkColor = Color(0xFFDCFCE7)
    val primaryBlue = Color(0xFF004AC6)
    val alertRed = Color(0xFFB61722)

    Box(
        modifier = modifier
            .fillMaxSize()
            .transformable(state = transformState)
            .pointerInput(centerLat, centerLon, scaleFactor) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        // Reverse Map projection to Latitude/Longitude
                        val widthVec = size.width
                        val heightVec = size.height
                        val currentScale = 300000 * scaleFactor

                        val dx = offset.x - widthVec / 2f
                        val dy = offset.y - heightVec / 2f

                        val tappedLon = centerLon + dx / currentScale
                        val tappedLat = centerLat - dy / currentScale
                        onLocationTap(tappedLat, tappedLon)
                    },
                    onLongPress = { offset ->
                        val widthVec = size.width
                        val heightVec = size.height
                        val currentScale = 300000 * scaleFactor

                        val dx = offset.x - widthVec / 2f
                        val dy = offset.y - heightVec / 2f

                        val tappedLon = centerLon + dx / currentScale
                        val tappedLat = centerLat - dy / currentScale
                        onLocationTap(tappedLat, tappedLon)
                    }
                )
            }
            .testTag("interactive_map_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val widthVec = size.width
            val heightVec = size.height
            val currentScale = 300000 * scaleFactor // Scale multiplier

            // Helper Lambda to project Coordinates (Lat,Lon) -> Canvas Coordinate Offset(X,Y)
            fun coordToOffset(lat: Double, lon: Double): Offset {
                val x = widthVec / 2f + (lon - centerLon).toFloat() * currentScale
                val y = heightVec / 2f - (lat - centerLat).toFloat() * currentScale
                return Offset(x, y)
            }

            // Draw abstract land grid representation
            drawRect(color = Color(0xFFF8FAFC))

            // Draw a major green park (Parque do Trianon)
            val parkCenter = coordToOffset(-23.5628, -46.6542)
            drawCircle(
                color = parkColor,
                radius = 120f * scaleFactor,
                center = parkCenter
            )

            // Draw streets
            streets.forEach { street ->
                val start = coordToOffset(street.startLat, street.startLon)
                val end = coordToOffset(street.endLat, street.endLon)

                drawLine(
                    color = if (street.isPrimary) mainStreetColor else streetColor,
                    start = start,
                    end = end,
                    strokeWidth = (if (street.isPrimary) 32f else 18f) * scaleFactor
                )

                // Optional tiny street borders (outline look)
                drawLine(
                    color = Color(0x33475569),
                    start = start,
                    end = end,
                    strokeWidth = (if (street.isPrimary) 34f else 20f) * scaleFactor,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }

            // Draw landmark text labels
            landmarks.forEach { landmark ->
                val pos = coordToOffset(landmark.lat, landmark.lon)
                // Draw a nice badge circle
                drawCircle(
                    color = Color.White,
                    radius = 24f * scaleFactor,
                    center = pos,
                    style = Stroke(width = 4f)
                )
                drawCircle(
                    color = if (landmark.type == "park") Color(0xFF4ADE80) else Color(0xFF94A3B8),
                    radius = 16f * scaleFactor,
                    center = pos
                )

                // Draw label texts if zoomed in reasonably
                if (scaleFactor > 0.8f) {
                    val labelOffset = Offset(pos.x - 60f * scaleFactor, pos.y + 24f * scaleFactor)
                    val textLayoutResult = textMeasurer.measure(
                        text = landmark.name,
                        style = TextStyle(
                            fontSize = (10 * scaleFactor).coerceIn(8f, 14f).sp,
                            color = Color(0xFF1E293B)
                        )
                    )
                    drawText(
                        textLayoutResult = textLayoutResult,
                        topLeft = labelOffset
                    )
                }
            }

            // Draw Active target selection pinpoint + transclucent geofencing radius
            if (selectedLat != null && selectedLon != null) {
                val targetPos = coordToOffset(selectedLat, selectedLon)

                // Mathematically calculate geofence radius projection
                // At São Paulo's latitude, 1 degree of Lat is ~111,000 meters.
                val metersPerDegree = 111320.0
                val radiusDegrees = radiusInMeters / metersPerDegree
                val radiusInPixels = radiusDegrees * currentScale

                // 1. Draw solid translucent coverage circle
                drawCircle(
                    color = primaryBlue.copy(alpha = 0.12f),
                    radius = radiusInPixels.toFloat(),
                    center = targetPos
                )

                // 2. Draw crisp bounding border
                drawCircle(
                    color = primaryBlue.copy(alpha = 0.7f),
                    radius = radiusInPixels.toFloat(),
                    center = targetPos,
                    style = Stroke(
                        width = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
                    )
                )

                // 3. Draw pulsating marker shadow rings
                drawCircle(
                    color = alertRed.copy(alpha = 0.4f * (1f - pulseAnim)),
                    radius = 80f * scaleFactor * pulseAnim,
                    center = targetPos
                )

                // 4. Draw Teardrop Marker Pin (Red or Blue selection)
                val pinPath = androidx.compose.ui.graphics.Path().apply {
                    val pSize = 36f * scaleFactor
                    moveTo(targetPos.x, targetPos.y)
                    cubicTo(
                        targetPos.x - pSize, targetPos.y - pSize * 2f,
                        targetPos.x + pSize, targetPos.y - pSize * 2f,
                        targetPos.x, targetPos.y
                    )
                }
                drawPath(
                    path = pinPath,
                    color = alertRed
                )
                drawCircle(
                    color = Color.White,
                    radius = 10f * scaleFactor,
                    center = Offset(targetPos.x, targetPos.y - 40f * scaleFactor)
                )
            }

            // Draw Live User coordinate position marker
            val userPos = coordToOffset(userLat, userLon)

            // Inner core breathing halo ring
            drawCircle(
                color = primaryBlue.copy(alpha = 0.25f),
                radius = 45f * scaleFactor,
                center = userPos
            )

            // Dynamic blue tracker dot
            drawCircle(
                color = Color.White,
                radius = 18f * scaleFactor,
                center = userPos
            )
            drawCircle(
                color = primaryBlue,
                radius = 12f * scaleFactor,
                center = userPos
            )
        }
    }
}
