package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AgentType
import com.example.data.model.GisRouteCorridor
import com.example.data.model.SimulationParams
import com.example.data.model.WeatherCondition
import com.example.ui.RoadTwinUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.LineSeriesChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SyntheticDataBadge
import com.example.ui.theme.RoadTwinColors
import kotlin.math.cos
import kotlin.math.sin

private enum class TwinCameraPreset(val label: String, val tilt: Float, val yawDeg: Float, val zoom: Float) {
    TOP_DOWN("Top-Down", 0.0f, 0f, 1.0f),
    ISOMETRIC("Isometric 3D", 0.52f, -24f, 1.05f),
    GROUND_LEVEL("Ground-Level", 0.80f, -8f, 1.32f)
}

@Composable
fun DigitalTwinScreen(
    state: RoadTwinUiState,
    gisCorridor: GisRouteCorridor? = null,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onImportLiveWeather: (() -> Unit)? = null,
    onUpdateParams: ((SimulationParams) -> SimulationParams) -> Unit
) {
    val sem = RoadTwinColors.semantic
    val snap = state.liveSnapshot
    val params = state.simParams
    val metrics = snap.metrics ?: state.baselineMetrics

    var cameraPreset by remember {
        mutableStateOf(if (params.isIsometric3D) TwinCameraPreset.ISOMETRIC else TwinCameraPreset.TOP_DOWN)
    }
    var cameraYaw by remember { mutableFloatStateOf(cameraPreset.yawDeg) }
    var cameraZoom by remember { mutableFloatStateOf(cameraPreset.zoom) }
    var compareInterventions by remember { mutableStateOf(params.appliedInterventionIds.isNotEmpty()) }

    val corridorTitle = gisCorridor?.let { "${it.highwayCode}: ${it.startName} → ${it.endName}" }
        ?: "NH-44 Rural Highway Twin (18.6 km)"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    SyntheticDataBadge()
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            "Generated Scenery",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = "t=${"%.1f".format(snap.simTimeSec)}s | SEED ${params.seed}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Realistic Corridor-Linked 3D Digital Twin Viewport
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(corridorTitle, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            val geomNote = if (gisCorridor != null) {
                                "Mapped geometry: ${"%.1f".format(gisCorridor.totalDistanceKm)} km • ${state.intersections.size} nodes • ${gisCorridor.infraFeatures.size} OSM anchors"
                            } else {
                                "Default NH-44 corridor model • Import any corridor from GIS Map"
                            }
                            Text(geomNote, style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        }
                        if (gisCorridor?.weather != null && onImportLiveWeather != null) {
                            OutlinedButton(onClick = onImportLiveWeather) {
                                Icon(Icons.Outlined.WbCloudy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Live WX", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    // Camera Preset Selector
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TwinCameraPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = cameraPreset == preset,
                                onClick = {
                                    cameraPreset = preset
                                    cameraYaw = preset.yawDeg
                                    cameraZoom = preset.zoom
                                    onUpdateParams { it.copy(isIsometric3D = preset != TwinCameraPreset.TOP_DOWN) }
                                },
                                leadingIcon = {
                                    Icon(Icons.Outlined.ViewInAr, contentDescription = null, modifier = Modifier.size(15.dp))
                                },
                                label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        FilterChip(
                            selected = compareInterventions,
                            onClick = {
                                compareInterventions = !compareInterventions
                                onUpdateParams { p ->
                                    if (compareInterventions && p.appliedInterventionIds.isEmpty()) {
                                        p.copy(appliedInterventionIds = state.interventions.take(2).map { it.id }.toSet())
                                    } else if (!compareInterventions) {
                                        p.copy(appliedInterventionIds = emptySet())
                                    } else p
                                }
                            },
                            label = {
                                Text(
                                    if (compareInterventions) "Intervention View" else "Baseline View",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(295.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(sem.mapBackground)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val intMap = state.intersections.associateBy { it.id }
                            val tilt = cameraPreset.tilt
                            val rad = Math.toRadians(cameraYaw.toDouble())
                            val cosY = cos(rad).toFloat()
                            val sinY = sin(rad).toFloat()

                            fun project(nx: Float, ny: Float, elev: Float = 0f): Offset {
                                val cx = (nx - 0.5f) * cameraZoom
                                val cy = (ny - 0.5f) * cameraZoom
                                val rx = cx * cosY - cy * sinY
                                val ry = cx * sinY + cy * cosY
                                val perspective = if (tilt > 0.65f) 1f / (1f - ry * 0.42f).coerceIn(0.62f, 1.85f) else 1f
                                val px = 0.5f + rx * perspective * 0.88f
                                val py = 0.52f + ry * (1f - tilt * 0.46f) * perspective * 0.86f - elev * tilt * 0.25f
                                return Offset(px * size.width, py * size.height)
                            }

                            // Subtle rural terrain gradient (agricultural landscape)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = if (params.weather == WeatherCondition.NIGHT_LOW_LIGHT) {
                                        listOf(Color(0xFF060D19), Color(0xFF0B1626))
                                    } else {
                                        listOf(Color(0xFF0E1D27), Color(0xFF10242A), Color(0xFF0B1824))
                                    }
                                ),
                                size = size
                            )

                            // Field grid
                            for (i in 0..8) {
                                val t = i / 8f
                                drawLine(Color(0xFF1F384A).copy(alpha = 0.42f), project(t, 0f), project(t, 1f), 1f)
                                drawLine(Color(0xFF1F384A).copy(alpha = 0.42f), project(0f, t), project(1f, t), 1f)
                            }

                            // Generated vegetation & village buildings anchored around real node coordinates
                            state.intersections.forEachIndexed { idx, inter ->
                                val offSign = if (idx % 2 == 0) -1f else 1f
                                // Trees cluster
                                listOf(0.06f, 0.095f, -0.065f).forEachIndexed { ti, dx ->
                                    val tx = (inter.x + dx).coerceIn(0.04f, 0.96f)
                                    val ty = (inter.y + offSign * (0.055f + ti * 0.02f)).coerceIn(0.04f, 0.96f)
                                    val tp = project(tx, ty, 0.02f)
                                    drawCircle(Color(0xFF134E3A).copy(alpha = 0.82f), radius = 9f * cameraZoom, center = tp)
                                    drawCircle(Color(0xFF1F6F54).copy(alpha = 0.72f), radius = 5.5f * cameraZoom, center = Offset(tp.x - 1.5f, tp.y - 2f))
                                }
                                // Village building footprint / extruded prism near settlement nodes
                                if (inter.name.contains("Village", true) || inter.name.contains("School", true) ||
                                    inter.name.contains("Market", true) || idx % 2 == 0
                                ) {
                                    drawExtrudedBuilding(
                                        base = project((inter.x + offSign * 0.08f).coerceIn(0.06f, 0.94f), (inter.y - offSign * 0.06f).coerceIn(0.06f, 0.94f)),
                                        w = 18f * cameraZoom,
                                        h = 11f * cameraZoom,
                                        extrude = if (tilt > 0.1f) 11f * tilt else 0f,
                                        roofColor = if (inter.name.contains("School", true)) Color(0xFF785A28) else Color(0xFF283A52)
                                    )
                                    drawExtrudedBuilding(
                                        base = project((inter.x + offSign * 0.12f).coerceIn(0.06f, 0.94f), (inter.y - offSign * 0.03f).coerceIn(0.06f, 0.94f)),
                                        w = 14f * cameraZoom,
                                        h = 9f * cameraZoom,
                                        extrude = if (tilt > 0.1f) 8f * tilt else 0f,
                                        roofColor = Color(0xFF24344A)
                                    )
                                }
                            }

                            // Multi-layer asphalt roads: gravel shoulder -> asphalt -> dashed center markings
                            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            state.segments.forEach { seg ->
                                val a = intMap[seg.fromId] ?: return@forEach
                                val b = intMap[seg.toId] ?: return@forEach
                                val pA = project(a.x, a.y)
                                val pB = project(b.x, b.y)
                                // Shoulder
                                drawLine(Color(0xFF334155), pA, pB, strokeWidth = 26f * cameraZoom, cap = StrokeCap.Round)
                                // Asphalt carriageway
                                drawLine(Color(0xFF151E2C), pA, pB, strokeWidth = 20f * cameraZoom, cap = StrokeCap.Round)
                                // Edge lines
                                drawLine(Color(0xFF94A3B8).copy(alpha = 0.55f), pA, pB, strokeWidth = 1.5f)
                                // Dashed center line
                                drawLine(
                                    color = if (compareInterventions) Color(0xFF22D3EE).copy(alpha = 0.72f) else Color(0xFFFBBF24).copy(alpha = 0.65f),
                                    start = pA,
                                    end = pB,
                                    strokeWidth = 2f,
                                    pathEffect = dashEffect
                                )
                            }

                            // Intersections, bus bays, zebra crossings, roadside lights
                            state.intersections.forEach { inter ->
                                val c = project(inter.x, inter.y)
                                val sig = snap.signals[inter.id]
                                val sigColor = when {
                                    sig == null -> Color(0xFF22D3EE)
                                    sig.amber -> sem.warning
                                    sig.nsGreen -> sem.positive
                                    else -> sem.critical
                                }
                                if (tilt > 0.1f) {
                                    drawRoundRect(
                                        color = Color(0xFF0F1C30),
                                        topLeft = Offset(c.x - 16f, c.y - 6f),
                                        size = Size(32f, 16f),
                                        cornerRadius = CornerRadius(4f, 4f)
                                    )
                                }
                                drawCircle(Color(0xFF0F1C30), radius = 15f * cameraZoom, center = c)
                                // Zebra bars
                                for (zi in -2..2) {
                                    drawLine(
                                        Color(0xFFE2E8F0).copy(alpha = 0.65f),
                                        Offset(c.x + zi * 4f, c.y + 8f),
                                        Offset(c.x + zi * 4f, c.y + 13f),
                                        strokeWidth = 2f
                                    )
                                }
                                // Signal head
                                drawCircle(sigColor.copy(alpha = 0.30f), radius = 20f * cameraZoom, center = c)
                                drawCircle(sigColor, radius = 5.5f * cameraZoom, center = Offset(c.x - 6f, c.y - 6f))
                                // Roadside lighting glow when intervention mode active
                                if (compareInterventions) {
                                    drawCircle(Color(0xFFFDE68A).copy(alpha = 0.26f), radius = 17f, center = Offset(c.x + 12f, c.y - 8f))
                                    drawCircle(Color(0xFFFDE68A), radius = 2.4f, center = Offset(c.x + 12f, c.y - 8f))
                                }
                            }

                            // Active Conflict Pulses
                            snap.activeConflictPoints.forEach { (cx, cy) ->
                                val p = project(cx, cy)
                                drawCircle(sem.critical.copy(alpha = 0.34f), radius = 19f, center = p)
                                drawCircle(sem.critical, radius = 4.5f, center = p)
                            }

                            // 7 Distinct Recognizable Vehicle Classes
                            snap.vehicles.forEach { ag ->
                                val p = project(ag.x, ag.y, 0.008f)
                                val deg = Math.toDegrees(ag.headingRad.toDouble()).toFloat() + cameraYaw
                                when (ag.type) {
                                    AgentType.CAR -> rotate(deg, pivot = p) {
                                        drawRoundRect(Color(0xFF22D3EE), Offset(p.x - 7f, p.y - 3.6f), Size(14f, 7.2f), CornerRadius(2f, 2f))
                                        drawRect(Color(0xFF082F49), Offset(p.x - 2f, p.y - 2.6f), Size(5f, 5.2f))
                                    }
                                    AgentType.MOTORCYCLE -> rotate(deg, pivot = p) {
                                        drawRoundRect(Color(0xFF60A5FA), Offset(p.x - 4.5f, p.y - 1.8f), Size(9f, 3.6f), CornerRadius(1.5f, 1.5f))
                                    }
                                    AgentType.TRUCK -> rotate(deg, pivot = p) {
                                        drawRect(Color(0xFFF97316), Offset(p.x - 12f, p.y - 5f), Size(18f, 10f))
                                        drawRect(Color(0xFFFDBA74), Offset(p.x + 6f, p.y - 4.2f), Size(6f, 8.4f))
                                    }
                                    AgentType.BUS -> rotate(deg, pivot = p) {
                                        drawRoundRect(Color(0xFFF59E0B), Offset(p.x - 11f, p.y - 4.5f), Size(22f, 9f), CornerRadius(2f, 2f))
                                        drawRect(Color(0xFFFEF3C7), Offset(p.x + 7f, p.y - 3.6f), Size(3f, 7.2f))
                                    }
                                    AgentType.TRACTOR -> rotate(deg, pivot = p) {
                                        drawRect(Color(0xFFA78BFA), Offset(p.x - 8f, p.y - 4.5f), Size(12f, 9f))
                                        drawCircle(Color(0xFF4C1D95), radius = 3.2f, center = Offset(p.x - 5f, p.y - 4.5f))
                                        drawCircle(Color(0xFF4C1D95), radius = 3.2f, center = Offset(p.x - 5f, p.y + 4.5f))
                                    }
                                    AgentType.CYCLIST -> {
                                        drawCircle(Color(0xFFF472B6), radius = 3.2f, center = p)
                                        drawCircle(Color(0xFFFDF2F8), radius = 1.2f, center = p)
                                    }
                                    AgentType.PEDESTRIAN -> {
                                        drawCircle(Color(0xFF34D399), radius = 3.0f, center = p)
                                    }
                                }
                            }

                            // Weather atmosphere overlay
                            when (params.weather) {
                                WeatherCondition.HEAVY_RAIN -> drawRect(Color(0x2B38BDF8), Offset.Zero, size)
                                WeatherCondition.RAIN -> drawRect(Color(0x1838BDF8), Offset.Zero, size)
                                WeatherCondition.FOG -> drawRect(Color(0x38CBD5E1), Offset.Zero, size)
                                WeatherCondition.NIGHT_LOW_LIGHT -> drawRect(Color(0x4A020617), Offset.Zero, size)
                                else -> Unit
                            }
                        }

                        // Compact overlay HUD pill
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xCC080F1C),
                            border = BorderStroke(1.dp, Color(0xFF263449)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "${cameraPreset.label} • Yaw ${cameraYaw.toInt()}° • ${params.weather.label}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF22D3EE),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Free Camera Rotation & Zoom Sliders
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Orbit ${cameraYaw.toInt()}°", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                            Slider(value = cameraYaw, onValueChange = { cameraYaw = it }, valueRange = -90f..90f)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Zoom ${"%.2f".format(cameraZoom)}x", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                            Slider(value = cameraZoom, onValueChange = { cameraZoom = it }, valueRange = 0.75f..1.65f)
                        }
                    }

                    Text(
                        text = "Cyan:Car • Blue:Moto • Orange:Truck • Amber:Bus • Purple:Tractor • Pink:Cycle • Green:Ped • Red:Sim Conflict",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.textMuted
                    )
                }
            }
        }

        // Playback Controls
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { if (snap.isRunning) onPause() else onStart() },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sim_play_pause_button")
                ) {
                    Icon(
                        if (snap.isRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (snap.isRunning) "Pause" else if (snap.simTimeSec > 0) "Resume" else "Start")
                }
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("sim_reset_button")
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset")
                }
            }
        }

        // Live KPI Strip
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiTile("Speed Risk", "${"%.1f".format(metrics?.speedRiskIndex ?: 0.0)}", "SD ${"%.1f".format(metrics?.speedDispersionKmh ?: 0.0)} km/h", sem.critical, modifier = Modifier.weight(1f))
                KpiTile("Avg Delay", "${"%.1f".format(metrics?.avgVehicleDelaySec ?: 0.0)}s", "Flow ${metrics?.throughputVehPerHr ?: 0}/hr", MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiTile("Ped Wait", "${"%.1f".format(metrics?.pedestrianWaitSec ?: 0.0)}s", "Access ${"%.0f".format(metrics?.accessibilityIndex ?: 0.0)}/100", sem.positive, modifier = Modifier.weight(1f))
                KpiTile("Sim Conflicts", "${metrics?.simulatedConflicts ?: 0}", "${metrics?.criticalConflicts ?: 0} critical ΔV", sem.warning, modifier = Modifier.weight(1f))
            }
        }

        // Parameters Panel
        item {
            SectionHeader("Simulation Parameters", "Synthetic multi-agent engine linked to mapped corridor", Icons.Outlined.Tune)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ParamSlider("Traffic Volume Factor", "${"%.2f".format(params.trafficVolumeFactor)}x", params.trafficVolumeFactor.toFloat(), 0.5f..1.8f) { v ->
                        onUpdateParams { it.copy(trafficVolumeFactor = v.toDouble()) }
                    }
                    ParamSlider("Pedestrian Volume Factor", "${"%.2f".format(params.pedestrianVolumeFactor)}x", params.pedestrianVolumeFactor.toFloat(), 0.5f..1.8f) { v ->
                        onUpdateParams { it.copy(pedestrianVolumeFactor = v.toDouble()) }
                    }
                    ParamSlider("Signal Green-Phase Offset", "${params.greenPhaseOffsetSec}s", params.greenPhaseOffsetSec.toFloat(), -12f..12f) { v ->
                        onUpdateParams { it.copy(greenPhaseOffsetSec = v.toInt()) }
                    }
                    ParamSlider("Playback Speed", "${"%.1f".format(params.speedMultiplier)}x", params.speedMultiplier.toFloat(), 0.5f..3.0f) { v ->
                        onUpdateParams { it.copy(speedMultiplier = v.toDouble()) }
                    }

                    Text("Weather Condition", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WeatherCondition.entries.forEach { w ->
                            FilterChip(
                                selected = params.weather == w,
                                onClick = { onUpdateParams { it.copy(weather = w) } },
                                label = { Text(w.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("Quick Infrastructure Toggle", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.interventions.take(5).forEach { iv ->
                            val applied = iv.id in params.appliedInterventionIds
                            FilterChip(
                                selected = applied,
                                onClick = {
                                    onUpdateParams { p ->
                                        val s = p.appliedInterventionIds.toMutableSet()
                                        if (applied) s.remove(iv.id) else s.add(iv.id)
                                        p.copy(appliedInterventionIds = s)
                                    }
                                },
                                label = { Text("${iv.id}: ${iv.category}", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }

        // Synchronized Timeline
        item {
            SectionHeader("Synchronized Simulation Timeline", "Relative Risk vs Avg Queue Length")
            GlassCard {
                LineSeriesChart(
                    values = snap.timeline.map { it.riskIndex },
                    labels = snap.timeline.map { it.label },
                    lineColor = MaterialTheme.colorScheme.primary,
                    secondaryValues = snap.timeline.map { it.queueLength * 3.0 },
                    secondaryColor = sem.warning
                )
            }
        }
    }
}

private fun DrawScope.drawExtrudedBuilding(
    base: Offset,
    w: Float,
    h: Float,
    extrude: Float,
    roofColor: Color
) {
    // Wall shadow / side face
    if (extrude > 1f) {
        val side = Path().apply {
            moveTo(base.x - w / 2f, base.y)
            lineTo(base.x + w / 2f, base.y)
            lineTo(base.x + w / 2f, base.y - extrude)
            lineTo(base.x - w / 2f, base.y - extrude)
            close()
        }
        drawPath(side, color = roofColor.copy(alpha = 0.65f))
    }
    drawRect(
        color = roofColor,
        topLeft = Offset(base.x - w / 2f, base.y - h / 2f - extrude),
        size = Size(w, h)
    )
}

@Composable
private fun ParamSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
