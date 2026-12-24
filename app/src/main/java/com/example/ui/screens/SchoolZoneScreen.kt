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
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.SchoolZoneAssessment
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalBarList
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityChip
import com.example.ui.theme.RoadTwinColors

@Composable
fun SchoolZoneScreen(zones: List<SchoolZoneAssessment>) {
    val sem = RoadTwinColors.semantic
    val avgScore = if (zones.isNotEmpty()) zones.map { it.compositeScore }.average() else 0.0
    val totalCost = zones.sumOf { it.illustrativeCostLakhs }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("School Zone Safety Intelligence", "Facility-level crossing, footpath & lighting scorecards", Icons.Outlined.School)
            DecisionSupportBanner("Privacy guarantee: Evaluates road infrastructure near educational facilities ONLY. Zero child identities, images, or location tracking.")
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    label = "Avg Scorecard",
                    value = "${"%.0f".format(avgScore)}",
                    unitOrDelta = "${zones.size} zones audited",
                    accent = if (avgScore < 60) sem.warning else sem.positive,
                    icon = Icons.Outlined.School,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Upgrade Estimate",
                    value = "₹${"%.1f".format(totalCost)}L",
                    unitOrDelta = "Illustrative PWD cost",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        items(zones, key = { it.id }) { z ->
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(z.schoolName, style = MaterialTheme.typography.titleMedium)
                            Text("${z.id} • ~${z.distanceFromHighwayM}m from corridor • Est ₹${"%.1f".format(z.illustrativeCostLakhs)}L", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        }
                        SeverityChip(z.severity, labelOverride = "SCORE ${z.compositeScore}")
                    }
                    HorizontalBarList(
                        items = listOf(
                            "Pedestrian Crossing" to z.crossingScore.toDouble(),
                            "Footpath / Separation" to z.footpathScore.toDouble(),
                            "Dusk/Dawn Lighting" to z.lightingScore.toDouble(),
                            "Accessibility" to z.accessibilityScore.toDouble()
                        ),
                        barColor = MaterialTheme.colorScheme.primary,
                        suffix = "/100",
                        maxValue = 100.0
                    )
                    Text("Deficiencies:", style = MaterialTheme.typography.labelSmall, color = sem.warning)
                    z.deficiencies.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = sem.textMuted) }
                    Text("Proposed Upgrades:", style = MaterialTheme.typography.labelSmall, color = sem.positive)
                    z.proposedUpgrades.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }
}
