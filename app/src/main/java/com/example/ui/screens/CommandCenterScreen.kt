package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Signpost
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppDestination
import com.example.data.model.Intersection
import com.example.data.model.RiskSeverity
import com.example.data.model.RoadCategory
import com.example.data.model.RoadSegment
import com.example.data.model.TimeRange
import com.example.data.model.WeatherCondition
import com.example.data.model.color
import com.example.ui.RoadTwinUiState
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalBarList
import com.example.ui.components.KpiTile
import com.example.ui.components.LineSeriesChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityChip
import com.example.ui.components.SyntheticDataBadge
import com.example.ui.theme.RoadTwinColors

@Composable
fun CommandCenterScreen(
    state: RoadTwinUiState,
    filteredIntersections: List<Intersection>,
    filteredSegments: List<RoadSegment>,
    activeBoardsCount: Int = 0,
    citizenReportsCount: Int = 0,
    projectsCount: Int = 0,
    onLaunchDemo: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onRoadCategoryChange: (RoadCategory) -> Unit,
    onTimeRangeChange: (TimeRange) -> Unit,
    onWeatherChange: (WeatherCondition?) -> Unit,
    onSeverityChange: (RiskSeverity?) -> Unit
) {
    val sem = RoadTwinColors.semantic
    val bm = state.baselineMetrics
    val totalDeficiencies = filteredIntersections.sumOf { it.infrastructureDeficiencies.size }
    val highRiskCount = filteredIntersections.count { it.baselineRisk >= 60.0 }
    val optSpend = state.optimizationResult?.recommended?.totalCostLakhs ?: 0.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Enterprise Hero Banner (Clean Midnight Navy + Electric Cyan)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF080F1C))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.command_hero_banner_1798064293433),
                    contentDescription = "RoadTwin-X NH-44 rural highway digital twin aerial visualization",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x70080F1C),
                                    Color(0xD9080F1C),
                                    Color(0xF8080F1C)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SyntheticDataBadge()
                        Text(
                            text = "${if (state.isLiveGisTwinSynced) "LIVE GIS" else "SYNTHETIC"} • ${"%.1f".format(bm?.highwayLengthKm ?: 18.6)} KM",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF22D3EE)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "RoadTwin-X",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color(0xFFF1F5F9)
                        )
                        Text(
                            text = "Causal Multi-Agent Digital Twin for Safer Speeds on Rural Roads & Highways",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1),
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onLaunchDemo,
                                modifier = Modifier.testTag("launch_demo_button"),
                                shape = MaterialTheme.shapes.small,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF22D3EE),
                                    contentColor = Color(0xFF041A24)
                                )
                            ) {
                                Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Launch Demo")
                            }
                            OutlinedButton(
                                onClick = { onNavigate(AppDestination.GIS_MAP) },
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, Color(0xFF334155)),
                                modifier = Modifier.testTag("open_gis_button")
                            ) {
                                Text("Explore Platform", color = Color(0xFFF1F5F9))
                            }
                        }
                    }
                }
            }
        }

        // Three Integrated User Portals Quick-Access Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PortalQuickTile("Gov Portal", "Command", Icons.Outlined.AdminPanelSettings, MaterialTheme.colorScheme.primary, Modifier.weight(1f)) {
                    onNavigate(AppDestination.PORTAL_AUTH)
                }
                PortalQuickTile("Driver", "Pre-trip", Icons.Outlined.DirectionsCar, sem.positive, Modifier.weight(1f)) {
                    onNavigate(AppDestination.DRIVER_PORTAL)
                }
                PortalQuickTile("Citizen", "Reports", Icons.Outlined.Groups, sem.research, Modifier.weight(1f)) {
                    onNavigate(AppDestination.CITIZEN_INTEL)
                }
            }
        }

        // Compact KPI Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    label = "Corridor",
                    value = "${"%.1f".format(bm?.highwayLengthKm ?: 18.6)}km",
                    unitOrDelta = "$highRiskCount high-risk zones",
                    accent = MaterialTheme.colorScheme.primary,
                    icon = Icons.Outlined.Map,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Speed Risk",
                    value = "${"%.1f".format(bm?.speedRiskIndex ?: 0.0)}",
                    unitOrDelta = "SD ${"%.1f".format(bm?.speedDispersionKmh ?: 0.0)} km/h",
                    accent = sem.critical,
                    icon = Icons.Outlined.Speed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    label = "Sim Conflicts",
                    value = "${bm?.simulatedConflicts ?: 0}",
                    unitOrDelta = "${bm?.criticalConflicts ?: 0} critical near-miss",
                    accent = sem.warning,
                    icon = Icons.Outlined.ReportProblem,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Opt Budget",
                    value = "₹${"%.1f".format(optSpend)}L",
                    unitOrDelta = "$totalDeficiencies infra gaps",
                    accent = sem.positive,
                    icon = Icons.Outlined.Shield,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Central Interactive Corridor Map Preview (Map prioritized!)
        item {
            SectionHeader(
                title = "Geospatial Command Map",
                subtitle = "${state.activeCorridorLabel} • Tap to launch Live OSM Map",
                icon = Icons.Outlined.Map,
                trailing = {
                    OutlinedButton(onClick = { onNavigate(AppDestination.GIS_MAP) }, shape = MaterialTheme.shapes.small) {
                        Text("Full Map", style = MaterialTheme.typography.labelSmall)
                    }
                }
            )
            GlassCard {
                Column {
                    CorridorRiskMapCanvas(
                        intersections = filteredIntersections,
                        segments = filteredSegments,
                        onTapNode = { onNavigate(AppDestination.GIS_MAP) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Seed ${state.globalSeed} • ${if (state.isLiveGisTwinSynced) "OSM Geometry" else "Synthetic Twin"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = sem.textMuted
                        )
                        Text(
                            text = "Uncertainty ±${"%.1f".format(state.uncertaintyReport?.bootstrapStdDev ?: 0.0)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = sem.warning
                        )
                    }
                }
            }
        }

        // Ecosystem Intelligence Summary Strip
        item {
            SectionHeader("Ecosystem Status", "Live overview across core modules")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPillCard("Weather", state.weatherReport?.current?.conditionLabel ?: "Scenario", Icons.Outlined.WbCloudy, sem.info) {
                    onNavigate(AppDestination.WEATHER_INTEL)
                }
                StatusPillCard("Golden Hour", "~${"%.0f".format(state.goldenHourReport?.avgEstimatedMinutes ?: 0.0)}m est", Icons.Outlined.LocalHospital, sem.critical) {
                    onNavigate(AppDestination.GOLDEN_HOUR)
                }
                StatusPillCard("Schools", "${state.schoolZones.size} audited", Icons.Outlined.School, sem.warning) {
                    onNavigate(AppDestination.SCHOOL_ZONES)
                }
                StatusPillCard("Boards", "$activeBoardsCount active", Icons.Outlined.Signpost, sem.positive) {
                    onNavigate(AppDestination.ADVISORY_BOARDS)
                }
                StatusPillCard("Projects", "$projectsCount tracked", Icons.Outlined.AssignmentTurnedIn, MaterialTheme.colorScheme.secondary) {
                    onNavigate(AppDestination.ACTION_TRACKING)
                }
                StatusPillCard("Citizen", "$citizenReportsCount logged", Icons.Outlined.Groups, sem.research) {
                    onNavigate(AppDestination.CITIZEN_INTEL)
                }
            }
        }

        // Corridor Filters
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CORRIDOR FILTERS",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.textMuted
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RoadCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = state.filters.roadCategory == cat,
                                onClick = { onRoadCategoryChange(cat) },
                                label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TimeRange.entries.forEach { tr ->
                            FilterChip(
                                selected = state.filters.timeRange == tr,
                                onClick = { onTimeRangeChange(tr) },
                                label = { Text(tr.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        FilterChip(
                            selected = state.filters.weather == WeatherCondition.HEAVY_RAIN,
                            onClick = { onWeatherChange(if (state.filters.weather == WeatherCondition.HEAVY_RAIN) null else WeatherCondition.HEAVY_RAIN) },
                            label = { Text("Monsoon", style = MaterialTheme.typography.labelSmall) }
                        )
                        FilterChip(
                            selected = state.filters.severity == RiskSeverity.CRITICAL,
                            onClick = { onSeverityChange(if (state.filters.severity == RiskSeverity.CRITICAL) null else RiskSeverity.CRITICAL) },
                            label = { Text("Critical Only", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        // Time-Series Risk Trajectory
        item {
            SectionHeader(
                title = "Risk & Delay Trajectory",
                subtitle = "Horizon: ${state.filters.timeRange.label} • Weather: ${state.filters.weather?.label ?: "Clear"}",
                icon = Icons.Outlined.TrendingUp
            )
            GlassCard {
                LineSeriesChart(
                    values = state.commandTimeline.map { it.riskIndex },
                    labels = state.commandTimeline.map { it.label },
                    lineColor = MaterialTheme.colorScheme.primary,
                    secondaryValues = state.commandTimeline.map { it.avgDelay },
                    secondaryColor = sem.warning
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cyan: Relative Risk Index   •   Amber: Avg Vehicle Delay (s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = sem.textMuted
                )
            }
        }

        // Risk Factor Contributions
        item {
            SectionHeader("Risk Factor Contributions", "Relative exposure share across corridor", Icons.Outlined.Analytics)
            GlassCard {
                HorizontalBarList(
                    items = state.riskContributions.map { it.factor to it.contributionPct },
                    barColor = MaterialTheme.colorScheme.secondary,
                    suffix = "%"
                )
            }
        }

        // Priority Nodes
        item {
            SectionHeader("Priority Corridor Nodes", "Ranked by relative safety risk")
        }
        items(filteredIntersections.sortedByDescending { it.baselineRisk }.size) { idx ->
            val inter = filteredIntersections.sortedByDescending { it.baselineRisk }[idx]
            GlassCard(modifier = Modifier.clickable { onNavigate(AppDestination.INFRA_PASSPORT) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${inter.id} • ${inter.name}", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Posted ${inter.postedSpeedKmh} vs Avg ${"%.0f".format(inter.avgObservedSpeedKmh)} km/h • ${inter.infrastructureDeficiencies.size} gaps",
                            style = MaterialTheme.typography.bodySmall,
                            color = sem.textMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${"%.1f".format(inter.baselineRisk)}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = inter.severity.color(sem.positive, sem.warning, sem.high, sem.critical)
                        )
                        SeverityChip(inter.severity)
                    }
                }
            }
        }

        // Responsible AI & Transparency Notice
        item {
            DecisionSupportBanner(
                "Responsible AI & Data Transparency: RoadTwin-X is advisory decision-support only and never controls live signals, boards, or vehicles. Simulated metrics and illustrative INR costs are labeled explicitly. Posted legal limits differ from context-dependent risk."
            )
        }
    }
}

@Composable
private fun PortalQuickTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = RoadTwinColors.semantic.textMuted, maxLines = 1)
        }
    }
}

@Composable
private fun StatusPillCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .width(126.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = RoadTwinColors.semantic.textMuted)
            }
            Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CorridorRiskMapCanvas(
    intersections: List<Intersection>,
    segments: List<RoadSegment>,
    onTapNode: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    val byId = intersections.associateBy { it.id }
    val low = sem.positive
    val mod = sem.warning
    val high = sem.high
    val crit = sem.critical

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(sem.mapBackground)
            .clickable { onTapNode() }
    ) {
        for (i in 1..5) {
            val gx = size.width * i / 6f
            val gy = size.height * i / 6f
            drawLine(sem.gridLine.copy(alpha = 0.45f), Offset(gx, 0f), Offset(gx, size.height), 1f)
            drawLine(sem.gridLine.copy(alpha = 0.45f), Offset(0f, gy), Offset(size.width, gy), 1f)
        }
        segments.forEach { seg ->
            val a = byId[seg.fromId] ?: return@forEach
            val b = byId[seg.toId] ?: return@forEach
            val col = seg.severity.color(low, mod, high, crit)
            drawLine(
                color = col.copy(alpha = 0.6f),
                start = Offset(a.x * size.width, a.y * size.height),
                end = Offset(b.x * size.width, b.y * size.height),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }
        intersections.forEach { inter ->
            val center = Offset(inter.x * size.width, inter.y * size.height)
            val col = inter.severity.color(low, mod, high, crit)
            drawCircle(col.copy(alpha = 0.22f), radius = 24f + (inter.baselineRisk.toFloat() * 0.14f), center = center)
            drawCircle(col, radius = 10f, center = center)
            drawCircle(Color.White, radius = 3f, center = center)
        }
    }
}
