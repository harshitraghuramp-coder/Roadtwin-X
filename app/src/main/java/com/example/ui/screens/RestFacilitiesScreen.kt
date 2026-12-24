package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.RestCoverageReport
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun RestFacilitiesScreen(report: RestCoverageReport?) {
    val sem = RoadTwinColors.semantic
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Rest & Fatigue Prevention Planning", "Wayside amenities, truck parking, toilets & fuel spacing", Icons.Outlined.Hotel)
            if (report != null) DecisionSupportBanner(report.disclaimer)
        }
        if (report != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(
                        label = "Mapped Stops",
                        value = "${report.facilities.size}",
                        unitOrDelta = "${"%.1f".format(report.corridorLengthKm)} km corridor",
                        accent = MaterialTheme.colorScheme.primary,
                        icon = Icons.Outlined.LocalGasStation,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Max Unserved Gap",
                        value = "${"%.1f".format(report.maxGapKm)} km",
                        unitOrDelta = "Avg gap ${"%.1f".format(report.avgGapKm)} km",
                        accent = if (report.maxGapKm >= 8.0) sem.warning else sem.positive,
                        icon = Icons.Outlined.Hotel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (report.gapZones.isNotEmpty()) {
                item {
                    GlassCard(accentBorder = sem.warning.copy(alpha = 0.55f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Identified Spacing Gaps", style = MaterialTheme.typography.titleSmall, color = sem.warning)
                            report.gapZones.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
            }
            item { SectionHeader("Wayside Amenity Inventory", "Reference facility availability") }
            items(report.facilities, key = { it.id }) { rf ->
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rf.name, style = MaterialTheme.typography.titleSmall)
                                Text("${rf.facilityType} • ${rf.sourceLabel}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                            }
                            Text("KM ${"%.1f".format(rf.kmMarker)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AmenityChip("Parking", rf.hasParking)
                            AmenityChip("Toilets", rf.hasToilets)
                            AmenityChip("Food/Water", rf.hasWaterFood)
                            AmenityChip("Fuel", rf.hasFuel)
                            AmenityChip("Lighting", rf.hasLighting)
                        }
                    }
                }
            }
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Planning Recommendations", style = MaterialTheme.typography.titleSmall, color = sem.positive)
                        report.planningRecommendations.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AmenityChip(label: String, available: Boolean) {
    val sem = RoadTwinColors.semantic
    val color = if (available) sem.positive else sem.textMuted
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = if (available) sem.positiveContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = if (available) "✓ $label" else "✕ $label",
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}
