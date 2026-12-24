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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.AddLink
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.RoadTwinUiState
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.LineSeriesChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SyntheticDataBadge
import com.example.ui.theme.RoadTwinColors
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CausalLabScreen(
    state: RoadTwinUiState,
    onToggleEdge: (String, String) -> Unit,
    onAddEdge: (String, String) -> Unit,
    onSelectQuery: (String, String) -> Unit,
    onToggleConfounder: (String) -> Unit
) {
    val sem = RoadTwinColors.semantic
    val est = state.causalEstimate
    var customFrom by remember { mutableStateOf("infra") }
    var customTo by remember { mutableStateOf("risk") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SyntheticDataBadge()
                if (state.causalHasCycle) {
                    Text("CYCLE DETECTED", style = MaterialTheme.typography.labelSmall, color = sem.critical)
                } else {
                    Text("VALID ACYCLIC DAG", style = MaterialTheme.typography.labelSmall, color = sem.positive)
                }
            }
        }

        // Interactive Causal DAG Visualization
        item {
            SectionHeader("Directed Acyclic Graph (DAG)", "Toggle edges below to test causal assumptions", Icons.Outlined.AccountTree)
            GlassCard {
                val nodeMap = state.causalNodes.associateBy { it.id }
                val primaryColor = MaterialTheme.colorScheme.primary
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(225.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(sem.mapBackground)
                ) {
                    state.causalEdges.forEach { edge ->
                        val a = nodeMap[edge.from] ?: return@forEach
                        val b = nodeMap[edge.to] ?: return@forEach
                        val p1 = Offset(a.x * size.width, a.y * size.height)
                        val p2 = Offset(b.x * size.width, b.y * size.height)
                        val isActive = edge.enabled
                        val col = when {
                            !isActive -> sem.textMuted.copy(alpha = 0.2f)
                            edge.weight < 0 -> sem.positive
                            else -> sem.warning
                        }
                        drawLine(col, p1, p2, strokeWidth = if (isActive) 3.5f else 1.5f)
                        if (isActive) {
                            val angle = atan2((p2.y - p1.y).toDouble(), (p2.x - p1.x).toDouble())
                            val tip = Offset(p2.x - (cos(angle) * 20f).toFloat(), p2.y - (sin(angle) * 20f).toFloat())
                            val left = Offset(tip.x - (cos(angle - 0.5) * 10f).toFloat(), tip.y - (sin(angle - 0.5) * 10f).toFloat())
                            val right = Offset(tip.x - (cos(angle + 0.5) * 10f).toFloat(), tip.y - (sin(angle + 0.5) * 10f).toFloat())
                            drawLine(col, tip, left, 3f)
                            drawLine(col, tip, right, 3f)
                        }
                    }

                    state.causalNodes.forEach { node ->
                        val c = Offset(node.x * size.width, node.y * size.height)
                        val col = when (node.id) {
                            state.causalTreatmentId -> primaryColor
                            state.causalOutcomeId -> sem.critical
                            in state.selectedConfounders -> sem.research
                            else -> Color(0xFF475569)
                        }
                        drawCircle(col.copy(alpha = 0.26f), radius = 22f, center = c)
                        drawCircle(col, radius = 14f, center = c)
                        drawCircle(Color.White, radius = 3.5f, center = c)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Cyan: Treatment do(X)  •  Red: Outcome Y  •  Purple: Adjusted Confounder Z  •  Green/Amber arrows: −/+ effect",
                    style = MaterialTheme.typography.labelSmall,
                    color = sem.textMuted
                )
            }
        }

        // Estimates Comparison: Correlation vs Backdoor ATE
        if (est != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(
                        label = "Observational r",
                        value = "${"%.2f".format(est.observationalCorr)}",
                        unitOrDelta = "Raw association",
                        accent = sem.warning,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Backdoor ATE",
                        value = "${"%.2f".format(est.backdoorAteEstimate)}",
                        unitOrDelta = "95% CI [${"%.2f".format(est.ciLow)}, ${"%.2f".format(est.ciHigh)}]",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Treatment & Confounder Selection
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Intervention Variable do(X)", style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.causalNodes.filter { it.id != "risk" }.forEach { node ->
                            FilterChip(
                                selected = state.causalTreatmentId == node.id,
                                onClick = { onSelectQuery(node.id, state.causalOutcomeId) },
                                label = { Text(node.label.replace("\n", " "), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("Adjustment / Confounder Set (Z)", style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.causalNodes.filter { it.id != state.causalTreatmentId && it.id != state.causalOutcomeId }.forEach { node ->
                            FilterChip(
                                selected = node.id in state.selectedConfounders,
                                onClick = { onToggleConfounder(node.id) },
                                label = { Text(node.label.replace("\n", " "), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }

        // Edge Editor (Add / Toggle Assumed Causal Edges)
        item {
            SectionHeader("Edit Assumed Relationships", "Add or toggle directed edges", Icons.Outlined.AddLink)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.causalEdges.forEach { edge ->
                            FilterChip(
                                selected = edge.enabled,
                                onClick = { onToggleEdge(edge.from, edge.to) },
                                label = { Text("${edge.from} → ${edge.to}", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Add:", style = MaterialTheme.typography.labelSmall)
                        FilterChip(
                            selected = customFrom == "infra",
                            onClick = { customFrom = if (customFrom == "infra") "weather" else "infra" },
                            label = { Text(customFrom, style = MaterialTheme.typography.labelSmall) }
                        )
                        Text("→", style = MaterialTheme.typography.labelSmall)
                        FilterChip(
                            selected = customTo == "speed_var",
                            onClick = { customTo = if (customTo == "speed_var") "risk" else "speed_var" },
                            label = { Text(customTo, style = MaterialTheme.typography.labelSmall) }
                        )
                        OutlinedButton(
                            onClick = { onAddEdge(customFrom, customTo) },
                            modifier = Modifier.testTag("add_causal_edge_button")
                        ) {
                            Text("Link")
                        }
                    }
                }
            }
        }

        // Sensitivity Analysis Curve
        if (est != null) {
            item {
                SectionHeader("Sensitivity Analysis (Hidden Confounding Γ)", "Lower-bound effect across unobserved bias strength", Icons.Outlined.WarningAmber)
                GlassCard {
                    LineSeriesChart(
                        values = est.sensitivityGamma.map { it.second },
                        labels = est.sensitivityGamma.map { "Γ=${it.first}" },
                        lineColor = sem.research
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    est.assumptions.forEach { a ->
                        Text("• $a", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                }
            }
            item {
                DecisionSupportBanner(est.warningNote)
            }
        }
    }
}
