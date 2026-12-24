package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Intersection
import com.example.data.model.RoadSegment
import com.example.ui.RoadTwinUiState
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.LineSeriesChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SyntheticDataBadge
import com.example.ui.theme.RoadTwinColors

@Composable
fun CounterfactualScreen(
    state: RoadTwinUiState,
    onToggleIntervention: (String) -> Unit,
    onRunComparison: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    val cf = state.counterfactualComparison

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SyntheticDataBadge()
                Text(
                    "${state.selectedCounterfactualIds.size} selected",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Intervention Selector
        item {
            SectionHeader("What-If Intervention Bundle", "Select interventions to compare against baseline", Icons.Outlined.CompareArrows)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val presets = listOf(
                            "Signage + Feedback" to setOf("SP-02", "SP-06", "SP-18"),
                            "Village Gateway" to setOf("SP-01", "SP-08", "SP-15"),
                            "Agri Night Safety" to setOf("SP-04", "SP-07", "SP-16"),
                            "Bus Bay & VRU" to setOf("SP-03", "SP-10", "SP-14")
                        )
                        presets.forEach { (label, bundleIds) ->
                            val isActive = state.selectedCounterfactualIds == bundleIds
                            FilterChip(
                                selected = isActive,
                                onClick = {
                                    // Toggle off items not in bundle, toggle on missing items
                                    state.selectedCounterfactualIds.filterNot { it in bundleIds }.forEach(onToggleIntervention)
                                    bundleIds.filterNot { it in state.selectedCounterfactualIds }.forEach(onToggleIntervention)
                                },
                                label = { Text("Preset: $label", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.interventions.forEach { iv ->
                            val selected = iv.id in state.selectedCounterfactualIds
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleIntervention(iv.id) },
                                label = { Text("${iv.id}: ${iv.category} (₹${iv.costLakhs}L)", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val estCost = state.interventions.filter { it.id in state.selectedCounterfactualIds }.sumOf { it.costLakhs }
                        Text("Est. ₹${"%.1f".format(estCost)}L (illustrative)", style = MaterialTheme.typography.labelMedium, color = sem.warning)
                        Button(
                            onClick = onRunComparison,
                            modifier = Modifier.testTag("run_counterfactual_button")
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Run Paired Sim")
                        }
                    }
                }
            }
        }

        if (cf != null) {
            // Side-by-Side Digital Twin Visual Comparison
            item {
                SectionHeader("Side-by-Side Twin Comparison", "Matched seeds: ${cf.seedsUsed.joinToString(", ")}")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniTwinCard(
                        title = "BASELINE",
                        risk = cf.baseline.relativeSafetyRisk,
                        conflicts = cf.baseline.simulatedConflicts,
                        accent = sem.critical,
                        intersections = state.intersections,
                        segments = state.segments,
                        riskScale = 1.0f,
                        modifier = Modifier.weight(1f)
                    )
                    MiniTwinCard(
                        title = "COUNTERFACTUAL",
                        risk = cf.counterfactual.relativeSafetyRisk,
                        conflicts = cf.counterfactual.simulatedConflicts,
                        accent = sem.positive,
                        intersections = state.intersections,
                        segments = state.segments,
                        riskScale = (cf.counterfactual.relativeSafetyRisk / cf.baseline.relativeSafetyRisk.coerceAtLeast(1.0)).toFloat().coerceIn(0.35f, 1.0f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Outcome Deltas
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(
                        label = "Risk Delta",
                        value = "${"%.1f".format(cf.riskDeltaMean)}",
                        unitOrDelta = "95% CI [${"%.1f".format(cf.riskDeltaCiLow)}, ${"%.1f".format(cf.riskDeltaCiHigh)}]",
                        accent = if (cf.riskDeltaMean < 0) sem.positive else sem.critical,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Conflict Δ",
                        value = "-${"%.1f".format(cf.conflictReductionPct)}%",
                        unitOrDelta = "${cf.baseline.simulatedConflicts} → ${cf.counterfactual.simulatedConflicts}",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(
                        label = "Vehicle Delay Δ",
                        value = "${if (cf.delayDeltaSec >= 0) "+" else ""}${"%.1f".format(cf.delayDeltaSec)}s",
                        unitOrDelta = "${"%.1f".format(cf.baseline.avgVehicleDelaySec)}s → ${"%.1f".format(cf.counterfactual.avgVehicleDelaySec)}s",
                        accent = if (cf.delayDeltaSec <= 0) sem.positive else sem.warning,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Ped Access Δ",
                        value = "${if (cf.accessibilityDelta >= 0) "+" else ""}${"%.1f".format(cf.accessibilityDelta)}",
                        unitOrDelta = "Cost ₹${"%.1f".format(cf.estimatedCostLakhs)}L (illus.)",
                        accent = sem.positive,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Paired-Seed Variability Plot
            item {
                SectionHeader("Paired-Seed Replication Stability", "Baseline (red) vs Counterfactual (cyan) risk")
                GlassCard {
                    LineSeriesChart(
                        values = cf.pairedSeedResults.map { it.second.second },
                        labels = cf.pairedSeedResults.map { "S${it.first}" },
                        lineColor = MaterialTheme.colorScheme.primary,
                        secondaryValues = cf.pairedSeedResults.map { it.second.first },
                        secondaryColor = sem.critical
                    )
                }
            }

            // Recommendation & Unintended Consequences
            item {
                GlassCard(accentBorder = sem.positive.copy(alpha = 0.5f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Decision Recommendation", style = MaterialTheme.typography.titleSmall, color = sem.positive)
                        Text(cf.recommendation, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Potential Unintended Consequences", style = MaterialTheme.typography.labelSmall, color = sem.warning)
                        cf.unintendedConsequences.forEach { u ->
                            Text("• $u", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Underlying Assumptions", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        cf.assumptions.forEach { a ->
                            Text("• $a", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        }
                    }
                }
            }
        }

        item {
            DecisionSupportBanner("Simulated safety improvements are illustrative comparative estimates — never guaranteed real-world crash reductions.")
        }
    }
}

@Composable
private fun MiniTwinCard(
    title: String,
    risk: Double,
    conflicts: Int,
    accent: Color,
    intersections: List<Intersection>,
    segments: List<RoadSegment>,
    riskScale: Float,
    modifier: Modifier = Modifier
) {
    val sem = RoadTwinColors.semantic
    GlassCard(modifier = modifier, accentBorder = accent.copy(alpha = 0.45f)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(105.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(sem.mapBackground)
            ) {
                val map = intersections.associateBy { it.id }
                segments.forEach { s ->
                    val a = map[s.fromId] ?: return@forEach
                    val b = map[s.toId] ?: return@forEach
                    drawLine(
                        accent.copy(alpha = 0.4f),
                        Offset(a.x * size.width, a.y * size.height),
                        Offset(b.x * size.width, b.y * size.height),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
                intersections.forEach { i ->
                    val r = (i.baselineRisk * riskScale / 100.0).toFloat()
                    drawCircle(
                        accent.copy(alpha = 0.25f + r * 0.4f),
                        radius = 8f + r * 12f,
                        center = Offset(i.x * size.width, i.y * size.height)
                    )
                    drawCircle(Color.White, radius = 2.5f, center = Offset(i.x * size.width, i.y * size.height))
                }
            }
            Text("Risk: ${"%.1f".format(risk)}/100", style = MaterialTheme.typography.titleSmall, color = accent)
            Text("$conflicts sim conflicts", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
        }
    }
}
