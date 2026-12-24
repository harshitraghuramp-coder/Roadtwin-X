package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AltRoute
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SpeedTransitionZone
import com.example.data.model.color
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityChip
import com.example.ui.theme.RoadTwinColors

@Composable
fun SpeedTransitionScreen(
    transitions: List<SpeedTransitionZone>,
    hasLiveCorridor: Boolean,
    onOpenGisMap: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    val criticalCount = transitions.count { it.severity.name == "CRITICAL" || it.severity.name == "HIGH" }
    val avgRisk = transitions.map { it.relativeRiskIndex }.average().takeIf { !it.isNaN() } ?: 0.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile("Transitions Found", "${transitions.size}", if (hasLiveCorridor) "Live OSM geometry" else "Synthetic baseline", MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                KpiTile("High / Crit Zones", "$criticalCount", "Avg risk ${"%.1f".format(avgRisk)}/100", sem.critical, modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionHeader("Rural Speed Transition Zones", "Highway → Village / School / Curve step-downs", Icons.Outlined.AltRoute)
            }
            if (!hasLiveCorridor) {
                Button(onClick = onOpenGisMap, modifier = Modifier.fillMaxWidth()) {
                    Text("Select Real Highway Corridor on GIS Map")
                }
            }
        }
        items(transitions, key = { it.id }) { z ->
            val accent = z.severity.color(sem.positive, sem.warning, androidx.compose.ui.graphics.Color(0xFFF97316), sem.critical)
            GlassCard(accentBorder = accent.copy(alpha = 0.55f)) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(z.title, style = MaterialTheme.typography.titleSmall)
                            Text("${z.fromContext} → ${z.toContext}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        }
                        SeverityChip(z.severity)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${z.fromSpeedKmh} → ${z.toAdvisorySpeedKmh} km/h advisory context",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                        Text("• Risk ${"%.1f".format(z.relativeRiskIndex)}/100", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    }
                    z.factors.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = sem.textMuted) }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Recommended Categories:", style = MaterialTheme.typography.labelSmall, color = sem.positive)
                    z.recommendedCategories.forEach { Text("✓ $it", style = MaterialTheme.typography.bodySmall) }
                    Text("${z.provenance.shortLabel} • Limitation: ${z.dataLimitations}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                }
            }
        }
        item {
            DecisionSupportBanner("Speed transition assessments are advisory engineering indicators — never legal enforcement orders or direct vehicle speed commands.")
        }
    }
}
