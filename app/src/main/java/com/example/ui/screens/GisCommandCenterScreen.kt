package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.GpsOff
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Traffic
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.AnimalCrossingReportEntity
import com.example.data.local.CitizenReportEntity
import com.example.data.local.GovernmentProjectEntity
import com.example.data.local.InfraPassportEntity
import com.example.data.model.DataProvenance
import com.example.data.model.GisLayerMode
import com.example.data.model.GisOverlayKey
import com.example.data.model.GisRoadSegment
import com.example.data.model.GisSearchResult
import com.example.data.model.GisUiState
import com.example.data.model.HighwayPreset
import com.example.data.model.IndianHighwayPresets
import com.example.data.model.color
import com.example.ui.components.GlassCard
import com.example.ui.components.SeverityChip
import com.example.ui.theme.RoadTwinColors

@Composable
fun GisCommandCenterScreen(
    gis: GisUiState,
    citizenReports: List<CitizenReportEntity>,
    animalReports: List<AnimalCrossingReportEntity>,
    govProjects: List<GovernmentProjectEntity>,
    infraPassports: List<InfraPassportEntity>,
    onSearchQueryChange: (String) -> Unit,
    onRunSearch: () -> Unit,
    onSelectSearchResult: (GisSearchResult) -> Unit,
    onApplyQuickCategory: (String) -> Unit,
    onSelectPreset: (HighwayPreset) -> Unit,
    onSelectAlternativeRoute: (Int) -> Unit,
    onSetSelectingEndpoint: (String) -> Unit,
    onMapLongPress: (Double, Double) -> Unit,
    onLoadCorridor: () -> Unit,
    onSetLayerMode: (GisLayerMode) -> Unit,
    onToggleOverlay: (GisOverlayKey) -> Unit,
    onToggleLayerPanel: () -> Unit,
    onSelectSegment: (String?) -> Unit,
    onToggleFullscreen: () -> Unit,
    onTogglePanel: () -> Unit,
    onToggle3D: () -> Unit,
    onToggleMeasureDistance: () -> Unit,
    onMeasureUpdated: (Double) -> Unit,
    onCameraChanged: (Double, Double, Double, Double, Double) -> Unit,
    onToggleFollowGps: () -> Unit,
    onStartGps: () -> Unit,
    onStopGps: () -> Unit,
    onPermissionDenied: () -> Unit,
    onImportWeatherToTwin: () -> Unit,
    onAnalyzeSegment: () -> Unit,
    onGenerateDigitalTwin: () -> Unit,
    onOpenInfraPassport: () -> Unit,
    onRunCounterfactual: () -> Unit,
    onGenerateReport: () -> Unit
) {
    val context = LocalContext.current
    val sem = RoadTwinColors.semantic
    var fitTrigger by remember { mutableIntStateOf(0) }
    var zoomInTrigger by remember { mutableIntStateOf(0) }
    var zoomOutTrigger by remember { mutableIntStateOf(0) }
    var resetNorthTrigger by remember { mutableIntStateOf(0) }
    var clearMeasureTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        if (gis.corridor == null && !gis.isLoadingCorridor) {
            onLoadCorridor()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (gis.gps.isTracking) onStopGps()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) onStartGps() else onPermissionDenied()
    }

    val requestOrToggleGps: () -> Unit = {
        if (gis.gps.isTracking) {
            onStopGps()
        } else {
            val hasFine = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val hasCoarse = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (hasFine || hasCoarse) {
                onStartGps()
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Primary MapLibre GL WebGL Map Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (gis.isFullscreen) 1f else if (gis.isPanelExpanded) 0.50f else 0.78f)
        ) {
            MapLibreGisMapView(
                corridor = gis.corridor,
                layerMode = gis.layerMode,
                enabledOverlays = gis.enabledOverlays,
                selectedSegmentId = gis.selectedSegmentId,
                citizenReports = citizenReports,
                animalReports = animalReports,
                govProjects = govProjects,
                gps = gis.gps,
                followGps = gis.followGps,
                isFullscreen = gis.isFullscreen,
                is3DView = gis.is3DView,
                isMeasuringDistance = gis.isMeasuringDistance,
                fitTrigger = fitTrigger,
                zoomInTrigger = zoomInTrigger,
                zoomOutTrigger = zoomOutTrigger,
                resetNorthTrigger = resetNorthTrigger,
                clearMeasureTrigger = clearMeasureTrigger,
                onSegmentClicked = { onSelectSegment(it) },
                onAlternativeRouteClicked = onSelectAlternativeRoute,
                onMapLongPress = onMapLongPress,
                onCameraChanged = onCameraChanged,
                onMeasureUpdated = onMeasureUpdated,
                modifier = Modifier.fillMaxSize()
            )

            // Google Maps–style Floating Search + Categories + Dropdown
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        OutlinedTextField(
                            value = gis.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    "Search highway, village, hospital or lat, lon…",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gis_search_input")
                        )
                        IconButton(
                            onClick = onRunSearch,
                            modifier = Modifier.testTag("gis_search_button")
                        ) {
                            if (gis.isSearching) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Outlined.Search, contentDescription = "Search location or coordinates")
                            }
                        }
                    }
                }

                // Quick Search Category Chips
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Hospitals", "Schools", "Fuel", "NH-44", "Rest Area", "Villages").forEach { cat ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.clickable { onApplyQuickCategory(cat) }
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (gis.gps.isTracking) sem.positive else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, if (gis.gps.isTracking) sem.positive else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .clickable(onClick = requestOrToggleGps)
                            .testTag("gis_gps_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                if (gis.gps.isTracking) Icons.Outlined.GpsFixed else Icons.Outlined.MyLocation,
                                contentDescription = "Track My Location",
                                tint = if (gis.gps.isTracking) Color.White else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (gis.gps.isTracking) "Stop GPS" else "Track Me",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (gis.gps.isTracking) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Autocomplete / Recent Searches Dropdown
                if (gis.searchResults.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(
                                text = "Set as ${if (gis.selectingEndpoint == "START") "ORIGIN (A)" else "DESTINATION (B)"} • OSM Nominatim / Coords",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                            gis.searchResults.take(5).forEach { res ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectSearchResult(res) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Route, contentDescription = null, modifier = Modifier.size(16.dp), tint = sem.textMuted)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(res.displayName, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                } else if (gis.searchQuery.isBlank() && gis.recentSearches.isNotEmpty() && gis.isLayerPanelExpanded.not() && gis.isFullscreen) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(14.dp), tint = sem.textMuted)
                            gis.recentSearches.take(4).forEach { recent ->
                                Text(
                                    text = recent,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clickable { onApplyQuickCategory(recent) }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // Active distance measurement HUD pill
                AnimatedVisibility(visible = gis.isMeasuringDistance) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.Straighten, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onPrimary)
                            Text(
                                text = "Tap map to measure • ${"%.2f".format(gis.measuredDistanceKm)} km",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    clearMeasureTrigger++
                                    onMeasureUpdated(0.0)
                                }
                            )
                        }
                    }
                }
            }

            // Right Floating Control Stack (Zoom +/-, Compass, 2D/3D, Measure, Fit, Fullscreen)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                MapControlCircleButton(Icons.Outlined.Add, "Zoom in") { zoomInTrigger++ }
                MapControlCircleButton(Icons.Outlined.Remove, "Zoom out") { zoomOutTrigger++ }
                MapControlCircleButton(Icons.Outlined.Explore, "Reset north / bearing") { resetNorthTrigger++ }
                MapControlCircleButton(
                    icon = Icons.Outlined.ViewInAr,
                    description = "Toggle 2D / 3D terrain view",
                    active = gis.is3DView || gis.layerMode == GisLayerMode.TERRAIN_3D
                ) { onToggle3D() }
                MapControlCircleButton(
                    icon = Icons.Outlined.Straighten,
                    description = "Distance measurement tool",
                    active = gis.isMeasuringDistance
                ) { onToggleMeasureDistance() }
                MapControlCircleButton(Icons.Outlined.CenterFocusStrong, "Fit corridor") { fitTrigger++ }
                MapControlCircleButton(
                    icon = if (gis.isFullscreen) Icons.Outlined.FullscreenExit else Icons.Outlined.Fullscreen,
                    description = if (gis.isFullscreen) "Exit full screen" else "Full screen map",
                    testTag = "gis_fullscreen_button"
                ) { onToggleFullscreen() }
            }

            // Bottom Map Mode Selector Carousel + Live Coordinate Readout
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${"%.4f".format(gis.cameraLat)}, ${"%.4f".format(gis.cameraLon)} • Z${"%.1f".format(gis.cameraZoom)} • P${gis.cameraPitch.toInt()}°",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (gis.isLoadingCorridor) {
                                CircularProgressIndicator(modifier = Modifier.size(11.dp), strokeWidth = 2.dp)
                            }
                        }
                    }

                    // Compact Risk Dots Legend
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendDot("L", sem.positive)
                            LegendDot("M", sem.warning)
                            LegendDot("H", Color(0xFFF97316))
                            LegendDot("C", sem.critical)
                        }
                    }
                }

                // 8-Mode MapLibre Style Selector
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    GisLayerMode.entries.forEach { mode ->
                        val active = gis.layerMode == mode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .clickable { onSetLayerMode(mode) }
                                .testTag("gis_layer_${mode.id}")
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // Collapsible Geospatial Command & Segment Intelligence Drawer
        if (!gis.isFullscreen) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (gis.isPanelExpanded) 0.50f else 0.22f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTogglePanel() }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = gis.corridor?.let { "${it.highwayCode}: ${it.corridorTitle}" } ?: "Select a Highway Corridor",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val meta = gis.corridor?.let {
                                "${"%.1f".format(it.totalDistanceKm)} km • ${it.estimatedDurationMin.toInt()} min • ${it.segments.size} segs • ${it.infraFeatures.size} OSM pts"
                            } ?: "Long-press map to set A/B or choose an Indian highway"
                            Text(meta, style = MaterialTheme.typography.labelSmall, color = sem.textMuted, fontFamily = FontFamily.Monospace)
                        }
                        Icon(
                            if (gis.isPanelExpanded) Icons.Outlined.ExpandMore else Icons.Outlined.ExpandLess,
                            contentDescription = "Toggle intelligence panel"
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Selected Road Segment Intelligence Drawer (with 5 functional buttons)
                        gis.selectedSegment?.let { seg ->
                            val matchingPassport = infraPassports.firstOrNull {
                                it.segmentId.equals(seg.id, ignoreCase = true) ||
                                    it.name.contains(seg.roadName.take(8), ignoreCase = true)
                            }
                            item {
                                SegmentIntelligenceCard(
                                    segment = seg,
                                    citizenCount = citizenReports.size,
                                    passportPreview = matchingPassport?.let {
                                        "Health ${"%.0f".format(it.conditionScore)}/100 • Inspected ${it.lastInspectionDate}"
                                    },
                                    onDismiss = { onSelectSegment(null) },
                                    onAnalyzeSegment = onAnalyzeSegment,
                                    onOpenDigitalTwin = onGenerateDigitalTwin,
                                    onOpenPassport = onOpenInfraPassport,
                                    onEvaluateInterventions = onRunCounterfactual,
                                    onGenerateReport = onGenerateReport
                                )
                            }
                        }

                        // Alternative Routes Comparison Strip
                        val alts = gis.corridor?.alternativeRoutes.orEmpty()
                        if (alts.size > 1) {
                            item {
                                GlassCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("OSRM Route Alternatives (Tap to switch & analyze)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        Row(
                                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            alts.forEachIndexed { idx, alt ->
                                                val selected = idx == gis.corridor?.selectedRouteIndex
                                                FilterChip(
                                                    selected = selected,
                                                    onClick = { onSelectAlternativeRoute(idx) },
                                                    label = {
                                                        Text(
                                                            "${alt.label}: ${"%.1f".format(alt.distanceMeters / 1000.0)} km • ${(alt.durationSeconds / 60.0).toInt()}m",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontFamily = FontFamily.Monospace
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Primary Twin & Counterfactual Action Row
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onGenerateDigitalTwin,
                                    enabled = gis.corridor != null && !gis.isLoadingCorridor,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("gis_generate_twin_button")
                                ) {
                                    Icon(Icons.Outlined.Traffic, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Import to Twin", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onRunCounterfactual,
                                    enabled = gis.corridor != null && !gis.isLoadingCorridor,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("gis_run_counterfactual_button")
                                ) {
                                    Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Interventions", maxLines = 1)
                                }
                            }
                        }

                        // Expandable 13-Layer Safety Manager
                        item {
                            GlassCard {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onToggleLayerPanel() },
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Outlined.Layers, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                "Safety Layers (${gis.enabledOverlays.size}/${GisOverlayKey.entries.size} active • Clustered)",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                        Icon(
                                            if (gis.isLayerPanelExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                            contentDescription = "Expand layer manager"
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        GisOverlayKey.entries.forEach { key ->
                                            FilterChip(
                                                selected = key in gis.enabledOverlays,
                                                onClick = { onToggleOverlay(key) },
                                                label = { Text(key.label, style = MaterialTheme.typography.labelSmall) }
                                            )
                                        }
                                    }
                                    AnimatedVisibility(visible = gis.isLayerPanelExpanded) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            Text(
                                                "Layer Provenance Guide (tap chips above to toggle):",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = sem.textMuted
                                            )
                                            GisOverlayKey.entries.forEach { key ->
                                                val pColor = when (key.provenanceTag) {
                                                    "OSM REAL" -> MaterialTheme.colorScheme.primary
                                                    "LIVE WX" -> sem.info
                                                    "HIST DATA" -> sem.research
                                                    "CITIZEN" -> Color(0xFFF472B6)
                                                    "SIMULATED" -> sem.warning
                                                    "VERIFIED" -> sem.positive
                                                    else -> Color(0xFFF97316)
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(key.label, style = MaterialTheme.typography.bodySmall)
                                                    ProvenanceBadge(key.provenanceTag, pColor)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Live Open-Meteo Weather Card + Import to Twin
                        gis.corridor?.weather?.let { wx ->
                            item {
                                GlassCard(accentBorder = sem.info.copy(alpha = 0.45f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Outlined.WbCloudy, contentDescription = null, tint = sem.info, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    "LIVE WX: ${wx.conditionLabel} (${"%.1f".format(wx.temperatureC)}°C)",
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                                val visText = wx.visibilityKm?.let { " • Vis ${"%.1f".format(it)} km" } ?: ""
                                                Text(
                                                    "Wind ${"%.0f".format(wx.windSpeedKmh)} km/h • Precip ${wx.precipitationMm}mm$visText",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = sem.textMuted
                                                )
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = onImportWeatherToTwin,
                                            modifier = Modifier.testTag("gis_import_weather_button")
                                        ) {
                                            Text("Use in Twin", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }

                        // Live Foreground GPS Strip
                        item {
                            GlassCard(accentBorder = if (gis.gps.isTracking) sem.positive.copy(alpha = 0.5f) else null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                if (gis.gps.isTracking) Icons.Outlined.GpsFixed else Icons.Outlined.GpsOff,
                                                contentDescription = null,
                                                tint = if (gis.gps.isTracking) sem.positive else sem.textMuted,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                if (gis.gps.isTracking) "LIVE GPS (Foreground Only • Never Saved)" else "Optional GPS Location",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (gis.gps.isTracking) sem.positive else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        val gpsDetail = if (gis.gps.lat != null && gis.gps.lon != null) {
                                            "${"%.5f".format(gis.gps.lat)}, ${"%.5f".format(gis.gps.lon)} • ±${gis.gps.accuracyMeters?.toInt() ?: 0}m"
                                        } else gis.gps.statusMessage
                                        Text(gpsDetail, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (gis.gps.isTracking) {
                                            FilterChip(
                                                selected = gis.followGps,
                                                onClick = onToggleFollowGps,
                                                label = { Text("Follow", style = MaterialTheme.typography.labelSmall) }
                                            )
                                        }
                                        OutlinedButton(onClick = requestOrToggleGps) {
                                            Text(if (gis.gps.isTracking) "Stop" else "Track")
                                        }
                                    }
                                }
                            }
                        }

                        // Indian Highway Presets
                        item {
                            Text("Indian Highway Corridors (Real Coordinates)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IndianHighwayPresets.presets.forEach { preset ->
                                    FilterChip(
                                        selected = gis.activePresetId == preset.id,
                                        onClick = { onSelectPreset(preset) },
                                        label = {
                                            Text("${preset.code} • ${preset.state.take(3)}", style = MaterialTheme.typography.labelSmall)
                                        }
                                    )
                                }
                            }
                        }

                        // Origin / Destination Picker
                        item {
                            GlassCard {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Route Endpoints (Search, Coords or Long-Press Map)", style = MaterialTheme.typography.labelMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = gis.selectingEndpoint == "START",
                                            onClick = { onSetSelectingEndpoint("START") },
                                            label = { Text("A: ${gis.startName.take(18)}", style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        FilterChip(
                                            selected = gis.selectingEndpoint == "END",
                                            onClick = { onSetSelectingEndpoint("END") },
                                            label = { Text("B: ${gis.endName.take(18)}", style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = gis.corridorError ?: (gis.corridor?.routeSource ?: "OSRM Public Routing API"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (gis.corridorError != null) sem.warning else sem.textMuted,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        OutlinedButton(
                                            onClick = onLoadCorridor,
                                            enabled = !gis.isLoadingCorridor,
                                            modifier = Modifier.testTag("gis_load_route_button")
                                        ) {
                                            Text("Refresh")
                                        }
                                    }
                                }
                            }
                        }

                        // Attribution & Provenance Transparency
                        item {
                            GlassCard {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Data Provenance & Tile Attribution", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ProvenanceBadge(DataProvenance.LIVE_GPS.shortLabel, sem.positive)
                                        ProvenanceBadge(DataProvenance.LIVE_WEATHER.shortLabel, sem.info)
                                        ProvenanceBadge(DataProvenance.REAL_OSM_INFRA.shortLabel, MaterialTheme.colorScheme.primary)
                                        ProvenanceBadge(DataProvenance.HISTORICAL_DATASET.shortLabel, sem.research)
                                        ProvenanceBadge(DataProvenance.CITIZEN_REPORT.shortLabel, Color(0xFFF472B6))
                                        ProvenanceBadge(DataProvenance.SIMULATED_TRAFFIC.shortLabel, sem.warning)
                                        ProvenanceBadge(DataProvenance.AI_ESTIMATED_RISK.shortLabel, Color(0xFFF97316))
                                    }
                                    Text(
                                        "Active style: ${gis.layerMode.label} (${gis.layerMode.attribution}). Missing OSM speed limits are labeled \"Unknown\" rather than fabricated. Optional official Google Maps APIs require separate user credentials.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sem.textMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapControlCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    active: Boolean = false,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 3.dp
    ) {
        IconButton(
            onClick = onClick,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        ) {
            Icon(
                icon,
                contentDescription = description,
                tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun SegmentIntelligenceCard(
    segment: GisRoadSegment,
    citizenCount: Int,
    passportPreview: String?,
    onDismiss: () -> Unit,
    onAnalyzeSegment: () -> Unit,
    onOpenDigitalTwin: () -> Unit,
    onOpenPassport: () -> Unit,
    onEvaluateInterventions: () -> Unit,
    onGenerateReport: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    val sevColor = segment.severity.color(sem.positive, sem.warning, Color(0xFFF97316), sem.critical)
    val docLimitText = segment.documentedSpeedLimitKmh?.let { "$it km/h (OSM maxspeed)" } ?: "Unknown (not tagged in OSM)"

    GlassCard(accentBorder = sevColor.copy(alpha = 0.72f)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(segment.roadName, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${segment.highwayClass} • ${"%.2f".format(segment.lengthMeters / 1000.0)} km • ${segment.surface}",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.textMuted
                    )
                }
                SeverityChip(segment.severity)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close segment panel", modifier = Modifier.size(18.dp))
                }
            }
            Text(
                "Coords: ${"%.4f".format(segment.center.lat)}, ${"%.4f".format(segment.center.lon)} • Sinuosity: ${"%.2f".format(segment.curveSinuosity)} • OSM Features: ${segment.nearbyInfraCount}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = sem.textMuted
            )
            Text(
                "Documented Speed Limit: $docLimitText",
                style = MaterialTheme.typography.bodySmall,
                color = if (segment.documentedSpeedLimitKmh != null) MaterialTheme.colorScheme.primary else sem.warning
            )
            Text(
                "Relative Risk: ${"%.1f".format(segment.relativeRiskScore)}/100 • Speed Risk: ${"%.1f".format(segment.speedRiskIndex)}/100 (±${"%.1f".format(segment.uncertaintyPct)}%)",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = sevColor
            )
            val contextFlags = buildList {
                if (segment.nearbyVillage) add("Village approach")
                if (segment.nearbySchoolOrHospital) add("School/Hospital zone")
                if (segment.nearbyCrossing) add("Bus stop/Crossing")
                if (segment.hasBridgeOrJunction) add("Bridge/Junction")
            }.joinToString(" • ").ifBlank { "Open rural highway" }
            Text("Nearby Context: $contextFlags • Linked Citizen Reports: $citizenCount", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
            if (passportPreview != null) {
                Text("Passport Preview: $passportPreview", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Text("Contributing Factors:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            segment.contributingFactors.take(3).forEach {
                Text("• $it", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
            }
            if (segment.recommendedInterventions.isNotEmpty()) {
                Text("Proposed Interventions:", style = MaterialTheme.typography.labelSmall, color = sem.positive)
                segment.recommendedInterventions.take(2).forEach {
                    Text("• $it", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                }
            }

            // 5 Functional Segment Action Buttons
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(onClick = onAnalyzeSegment, modifier = Modifier.testTag("seg_analyze_button")) {
                    Icon(Icons.Outlined.Speed, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Analyze Road Segment", style = MaterialTheme.typography.labelSmall)
                }
                Button(onClick = onOpenDigitalTwin, modifier = Modifier.testTag("seg_open_twin_button")) {
                    Icon(Icons.Outlined.Traffic, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Open Digital Twin", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(onClick = onOpenPassport, modifier = Modifier.testTag("seg_passport_button")) {
                    Icon(Icons.Outlined.QrCode2, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("View Infrastructure Passport", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(onClick = onEvaluateInterventions, modifier = Modifier.testTag("seg_eval_interventions_button")) {
                    Icon(Icons.Outlined.CompareArrows, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Evaluate Interventions", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(onClick = onGenerateReport, modifier = Modifier.testTag("seg_report_button")) {
                    Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Generate Report", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun ProvenanceBadge(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(5.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
