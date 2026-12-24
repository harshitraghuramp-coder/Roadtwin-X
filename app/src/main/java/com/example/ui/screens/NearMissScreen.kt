package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.RoadTwinUiState
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalBarList
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityChip
import com.example.ui.components.SyntheticDataBadge
import com.example.ui.components.VerticalBarChart
import com.example.ui.theme.RoadTwinColors

@Composable
fun NearMissScreen(state: RoadTwinUiState) {
    val sem = RoadTwinColors.semantic
    val surr = state.surrogateSummary ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SyntheticDataBadge()
                Text("${surr.conflicts.size} conflicts analyzed", style = MaterialTheme.typography.labelMedium, color = sem.textMuted)
            }
        }

        // Surrogate Metrics KPIs
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiTile("Mean TTC", "${"%.2f".format(surr.avgTtcSec)}s", "Collision", sem.critical, modifier = Modifier.weight(1f))
                KpiTile("Mean PET", "${"%.2f".format(surr.avgPetSec)}s", "Encroach", sem.warning, modifier = Modifier.weight(1f))
                KpiTile("Mean ΔV", "${"%.1f".format(surr.avgSpeedDiffKmh)}", "km/h diff", MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            }
        }

        // Conflict Density Heatmap
        item {
            SectionHeader("Conflict Density Heatmap & Trajectories", "Anonymized synthetic road-user interactions", Icons.Outlined.GridOn)
            GlassCard {
                Column {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(sem.mapBackground)
                    ) {
                        val cw = size.width / 10f
                        val ch = size.height / 10f
                        for (r in 0..9) {
                            for (c in 0..9) {
                                val v = surr.heatmapGrid[r][c]
                                if (v > 0.04f) {
                                    val color = when {
                                        v > 0.72f -> sem.critical.copy(alpha = 0.25f + v * 0.55f)
                                        v > 0.42f -> sem.warning.copy(alpha = 0.20f + v * 0.45f)
                                        else -> Color(0xFF22D3EE).copy(alpha = 0.14f + v * 0.35f)
                                    }
                                    drawRect(color, Offset(c * cw, r * ch), Size(cw, ch))
                                }
                            }
                        }
                        // Overlay anonymized sample trajectories
                        state.trajectories.take(140).forEach { t ->
                            drawCircle(Color.White.copy(alpha = 0.26f), radius = 2.2f, center = Offset(t.x * size.width, t.y * size.height))
                        }
                        // Intersection markers
                        state.intersections.forEach { inter ->
                            drawCircle(Color.White, radius = 5f, center = Offset(inter.x * size.width, inter.y * size.height))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Critical: ${surr.criticalCount}  •  High: ${surr.highCount}  •  Moderate: ${surr.moderateCount}  •  Low: ${surr.lowCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.textMuted
                    )
                }
            }
        }

        // Temporal Pattern
        item {
            SectionHeader("Temporal Conflict Profile (24h)", "Peak AM (08–10h) and PM (17–20h) surges", Icons.Outlined.Schedule)
            GlassCard {
                VerticalBarChart(
                    items = surr.byHour.map { "${it.first}h" to it.second.toDouble() },
                    barColor = sem.warning
                )
            }
        }

        // Conflict Types & Environmental Breakdown
        item {
            SectionHeader("Interaction & Weather Breakdown", "Synthetic video-free surrogate trajectory pipeline", Icons.Outlined.Radar)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    HorizontalBarList(
                        items = surr.byType.map { it.first to it.second.toDouble() },
                        barColor = sem.critical,
                        suffix = " evts"
                    )
                    HorizontalBarList(
                        items = surr.byWeather.map { it.first.label to it.second.toDouble() },
                        barColor = MaterialTheme.colorScheme.primary,
                        suffix = " evts"
                    )
                }
            }
        }

        // Metric Definitions & Limitations
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Surrogate Safety Metric Definitions", style = MaterialTheme.typography.titleSmall)
                    Text("• TTC = gap / closingSpeed. Values < 1.5s indicate critical collision imminence; ignores evasive steering.", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    Text("• PET = |t_follow − t_lead|. Values < 1.0s reflect narrow clearance across a shared zone.", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    Text("• DRAC = Δv² / (2 × gap). Values > 4.5 m/s² exceed routine rural highway braking comfort.", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                }
            }
        }

        // Recent Flagged Conflicts
        item { SectionHeader("Top Critical Near-Miss Records", "Anonymized IDs — no user PII stored") }
        items(surr.conflicts.sortedBy { it.ttcSec }.take(8).size) { idx ->
            val c = surr.conflicts.sortedBy { it.ttcSec }[idx]
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${c.id} • ${c.conflictType}", style = MaterialTheme.typography.titleSmall)
                        Text("${c.intersectionId} • ${c.weather.label} • ${c.hourOfDay}:00", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("TTC ${"%.2f".format(c.ttcSec)}s  |  PET ${"%.2f".format(c.petSec)}s  |  DRAC ${"%.1f".format(c.dracMs2)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    SeverityChip(c.severity)
                }
            }
        }

        item {
            DecisionSupportBanner("Video computer-vision processing is optional; this module uses a reproducible synthetic anonymized trajectory pipeline.")
        }
    }
}
