package com.gatix.presentation.map.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.gatix.domain.model.GeoPoint
import com.gatix.domain.model.LiveTrainStatus
import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.TrainRoute
import com.gatix.presentation.components.DataSourceBadge
import com.gatix.presentation.theme.BrandBlue
import com.gatix.presentation.theme.BrandPurple
import com.gatix.presentation.theme.MapRouteColor
import com.gatix.presentation.theme.StatusGreen
import com.gatix.presentation.theme.StatusOrange
import kotlin.math.hypot

/**
 * Offline-ready, zero-API-key interactive railway map rendered via Jetpack Compose Canvas
 * with real WGS84 lat/lng projection over an approximate India outline.
 *
 * Kept decoupled from tracking repositories so MapLibre Compose (0.22.0) or Google Maps Compose
 * (10.0.0) can be substituted behind this same signature when tile/API configuration is added.
 */
@Composable
fun RailwayMapCanvas(
    modifier: Modifier = Modifier,
    route: TrainRoute? = null,
    stations: List<RailwayStation> = emptyList(),
    liveTrains: List<LiveTrainStatus> = emptyList(),
    focusedLiveTrain: LiveTrainStatus? = null,
    darkStyle: Boolean = isSystemInDarkTheme(),
    onStationTap: (RailwayStation) -> Unit = {},
    onTrainTap: (LiveTrainStatus) -> Unit = {}
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val waterColor = if (darkStyle) Color(0xFF071022) else Color(0xFFDCE8F8)
    val landFill = if (darkStyle) Color(0xFF13203B) else Color(0xFFF3F6FC)
    val landStroke = if (darkStyle) Color(0xFF2B3E66) else Color(0xFFB4C3DE)
    val gridColor = if (darkStyle) Color(0x18FFFFFF) else Color(0x18151C35)

    // Bounding box covering India railway network
    val minLat = 7.5
    val maxLat = 35.5
    val minLng = 67.5
    val maxLng = 96.5

    val routeStations = route?.stops?.map { it.station } ?: emptyList()
    val visibleStations = remember(stations, routeStations) {
        (stations + routeStations).distinctBy { it.code }
    }

    fun project(lat: Double, lng: Double, size: IntSize): Offset {
        if (size.width == 0 || size.height == 0) return Offset.Zero
        val pad = 28f
        val availW = (size.width - pad * 2f).coerceAtLeast(1f)
        val availH = (size.height - pad * 2f).coerceAtLeast(1f)
        val nx = ((lng - minLng) / (maxLng - minLng)).toFloat()
        val ny = (1.0 - (lat - minLat) / (maxLat - minLat)).toFloat()
        val baseX = pad + nx * availW
        val baseY = pad + ny * availH
        val cx = size.width / 2f
        val cy = size.height / 2f
        return Offset(
            x = cx + (baseX - cx) * scale + panOffset.x,
            y = cy + (baseY - cy) * scale + panOffset.y
        )
    }

    val allLiveMarkers = remember(liveTrains, focusedLiveTrain) {
        buildList {
            addAll(liveTrains)
            if (focusedLiveTrain != null && none { it.trainNumber == focusedLiveTrain.trainNumber }) {
                add(focusedLiveTrain)
            }
        }
    }

    Box(
        modifier = modifier
            .background(waterColor)
            .onSizeChanged { canvasSize = it }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.9f, 5.0f)
                    panOffset += pan
                }
            }
            .pointerInput(visibleStations, allLiveMarkers, scale, panOffset, canvasSize) {
                detectTapGestures { tap ->
                    val hitTrain = allLiveMarkers.minByOrNull { t ->
                        val p = project(t.latitude, t.longitude, canvasSize)
                        hypot(p.x - tap.x, p.y - tap.y)
                    }
                    if (hitTrain != null) {
                        val p = project(hitTrain.latitude, hitTrain.longitude, canvasSize)
                        if (hypot(p.x - tap.x, p.y - tap.y) < 38f) {
                            onTrainTap(hitTrain)
                            return@detectTapGestures
                        }
                    }

                    val hitStation = visibleStations.minByOrNull { s ->
                        val p = project(s.latitude, s.longitude, canvasSize)
                        hypot(p.x - tap.x, p.y - tap.y)
                    }
                    if (hitStation != null) {
                        val p = project(hitStation.latitude, hitStation.longitude, canvasSize)
                        if (hypot(p.x - tap.x, p.y - tap.y) < 34f) {
                            onStationTap(hitStation)
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = IntSize(size.width.toInt(), size.height.toInt())

            // Subtle lat/lng grid lines
            val latLines = listOf(10.0, 15.0, 20.0, 25.0, 30.0)
            latLines.forEach { lat ->
                val a = project(lat, minLng, s)
                val b = project(lat, maxLng, s)
                drawLine(gridColor, a, b, strokeWidth = 1f)
            }
            val lngLines = listOf(72.0, 77.0, 82.0, 87.0, 92.0)
            lngLines.forEach { lng ->
                val a = project(minLat, lng, s)
                val b = project(maxLat, lng, s)
                drawLine(gridColor, a, b, strokeWidth = 1f)
            }

            // Simplified India outline polygon
            val outlinePath = Path()
            indiaOutlinePoints.forEachIndexed { idx, pt ->
                val p = project(pt.latitude, pt.longitude, s)
                if (idx == 0) outlinePath.moveTo(p.x, p.y) else outlinePath.lineTo(p.x, p.y)
            }
            outlinePath.close()
            drawPath(outlinePath, color = landFill)
            drawPath(outlinePath, color = landStroke, style = Stroke(width = 2.2f))

            // Route polyline (remaining + completed highlight)
            if (route != null && route.polylinePoints.size >= 2) {
                val pts = route.polylinePoints.map { project(it.latitude, it.longitude, s) }
                val fullPath = Path().apply {
                    pts.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
                }
                drawPath(
                    path = fullPath,
                    color = BrandBlue.copy(alpha = 0.45f),
                    style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                val completedStopIdx = focusedLiveTrain?.completedStopIndex ?: -1
                if (completedStopIdx >= 0 && focusedLiveTrain != null) {
                    val completedPath = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 1..completedStopIdx.coerceAtMost(pts.lastIndex)) {
                            lineTo(pts[i].x, pts[i].y)
                        }
                        val trainPt = project(focusedLiveTrain.latitude, focusedLiveTrain.longitude, s)
                        lineTo(trainPt.x, trainPt.y)
                    }
                    drawPath(
                        path = completedPath,
                        color = MapRouteColor,
                        style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            // Station markers
            val routeCodes = routeStations.map { it.code }.toSet()
            visibleStations.forEachIndexed { idx, station ->
                val pos = project(station.latitude, station.longitude, s)
                val isSource = routeStations.firstOrNull()?.code == station.code
                val isDest = routeStations.lastOrNull()?.code == station.code
                val isOnRoute = station.code in routeCodes
                val color = when {
                    isSource -> StatusGreen
                    isDest -> StatusOrange
                    isOnRoute -> MapRouteColor
                    else -> BrandPurple.copy(alpha = 0.7f)
                }
                val radius = when {
                    isSource || isDest -> 10f
                    isOnRoute -> 7.5f
                    else -> 5.5f
                }
                drawCircle(color = Color.White, radius = radius + 2.5f, center = pos)
                drawCircle(color = color, radius = radius, center = pos)
            }

            // Live train markers
            allLiveMarkers.forEach { train ->
                val pos = project(train.latitude, train.longitude, s)
                val isFocused = focusedLiveTrain?.trainNumber == train.trainNumber
                val haloRadius = if (isFocused) 24f else 17f
                drawCircle(
                    color = (if (isFocused) BrandBlue else BrandPurple).copy(alpha = 0.25f),
                    radius = haloRadius,
                    center = pos
                )
                drawCircle(color = Color.White, radius = if (isFocused) 11f else 8f, center = pos)
                drawCircle(
                    color = if (isFocused) BrandBlue else BrandPurple,
                    radius = if (isFocused) 8.5f else 6f,
                    center = pos
                )
            }
        }

        // Top-left status badge
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            shape = MaterialTheme.shapes.small
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                DataSourceBadge(label = "OFFLINE VECTOR • SIMULATED")
                Text(
                    text = "Tap stations or train dots • Pinch to zoom",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Zoom controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SmallFloatingActionButton(
                onClick = { scale = (scale * 1.3f).coerceAtMost(5.0f) },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                elevation = FloatingActionButtonDefaults.elevation(2.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Zoom in", modifier = Modifier.size(18.dp))
            }
            SmallFloatingActionButton(
                onClick = { scale = (scale / 1.3f).coerceAtLeast(0.9f) },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                elevation = FloatingActionButtonDefaults.elevation(2.dp)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Zoom out", modifier = Modifier.size(18.dp))
            }
            SmallFloatingActionButton(
                onClick = {
                    scale = 1f
                    panOffset = Offset.Zero
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.surface,
                elevation = FloatingActionButtonDefaults.elevation(2.dp)
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Reset overview", modifier = Modifier.size(18.dp))
            }
        }
    }
}

private val indiaOutlinePoints = listOf(
    GeoPoint(34.8, 74.5), GeoPoint(34.0, 77.8), GeoPoint(32.5, 78.9),
    GeoPoint(30.3, 80.5), GeoPoint(28.7, 81.2), GeoPoint(27.5, 84.5),
    GeoPoint(26.8, 88.1), GeoPoint(28.0, 91.8), GeoPoint(28.1, 95.8),
    GeoPoint(26.3, 95.1), GeoPoint(23.8, 93.2), GeoPoint(22.1, 91.8),
    GeoPoint(22.6, 89.0), GeoPoint(21.4, 87.0), GeoPoint(19.6, 85.1),
    GeoPoint(17.7, 83.3), GeoPoint(15.6, 80.2), GeoPoint(13.0, 80.3),
    GeoPoint(10.3, 79.8), GeoPoint(8.1, 77.5), GeoPoint(9.9, 76.2),
    GeoPoint(12.9, 74.8), GeoPoint(15.4, 73.8), GeoPoint(18.9, 72.8),
    GeoPoint(21.2, 72.6), GeoPoint(22.3, 69.0), GeoPoint(23.7, 68.3),
    GeoPoint(24.7, 71.0), GeoPoint(27.0, 70.2), GeoPoint(29.9, 73.8),
    GeoPoint(32.3, 74.5)
)
