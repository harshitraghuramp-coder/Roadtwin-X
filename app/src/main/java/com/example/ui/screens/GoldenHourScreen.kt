package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.GoldenHourReport
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalBarList
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityChip
import com.example.ui.theme.RoadTwinColors

@Composable
fun GoldenHourScreen(report: GoldenHourReport?) {
    val sem = RoadTwinColors.semantic
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Golden Hour Accessibility", "Emergency medical coverage & travel-time gaps", Icons.Outlined.LocalHospital)
            if (report != null) {
                DecisionSupportBanner(report.disclaimer)
            }
        }
        if (report != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(
                        label = "Avg Est. Travel",
                        value = "${"%.0f".format(report.avgEstimatedMinutes)}m",
                        unitOrDelta = "Max ${report.maxEstimatedMinutes} min",
                        accent = if (report.avgEstimatedMinutes > 40) sem.warning else sem.positive,
                        icon = Icons.Outlined.AccessTime,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "≤ 60m Coverage",
                        value = "${"%.0f".format(report.pctWithin60Min)}%",
                        unitOrDelta = "≤30m: ${"%.0f".format(report.pctWithin30Min)}%",
                        accent = MaterialTheme.colorScheme.primary,
                        icon = Icons.Outlined.LocalHospital,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Estimated Travel Time by Corridor Node (Minutes)", style = MaterialTheme.typography.titleSmall)
                        HorizontalBarList(
                            items = report.segmentGaps.map { it.segmentName to it.estimatedMin.toDouble() },
                            barColor = MaterialTheme.colorScheme.secondary,
                            suffix = " min",
                            maxValue = 75.0
                        )
                    }
                }
            }
            item { SectionHeader("Emergency Coverage Gaps", "Prioritized by estimated road-transit time") }
            items(report.segmentGaps, key = { it.segmentId }) { g ->
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${g.segmentId} • ${g.segmentName}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            SeverityChip(g.severity, labelOverride = "${g.estimatedMin} MIN EST")
                        }
                        Text("Nearest: ${g.nearestFacilityName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(g.recommendation, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                }
            }
            item { SectionHeader("Mapped Facilities", "${report.facilities.size} hospitals, trauma posts & PHCs") }
            items(report.facilities, key = { it.id }) { fac ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fac.name, style = MaterialTheme.typography.titleSmall)
                            Text("${fac.facilityType} • ${fac.sourceLabel}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                            Text("${"%.4f".format(fac.lat)}, ${"%.4f".format(fac.lon)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("~${fac.estimatedTravelMin} min", style = MaterialTheme.typography.titleMedium, color = if (fac.hasEmergencyCare) sem.positive else sem.warning)
                            Text("${"%.1f".format(fac.distanceKm)} km", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        }
                    }
                }
            }
        }
    }
}
