package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeviceHub
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.RoadTwinUiState
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalBarList
import com.example.ui.components.SectionHeader
import com.example.ui.components.SyntheticDataBadge
import com.example.ui.theme.RoadTwinColors

@Composable
fun GraphRiskScreen(
    state: RoadTwinUiState,
    onSelectNode: (String) -> Unit,
    onSetColorMode: (String) -> Unit
) {
    val sem = RoadTwinColors.semantic
    val analysis = state.graphAnalysis
    val selected = analysis.firstOrNull { it.nodeId == state.selectedGraphNodeId } ?: analysis.firstOrNull()
    val modes = listOf("GNN Baseline", "Heuristic", "Betweenness", "Community")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SyntheticDataBadge()
                Text("5 Nodes • 20 Directed Edges", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
            }
        }

        // Mode Switcher
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                modes.forEach { m ->
                    FilterChip(
                        selected = state.graphColorMode == m,
                        onClick = { onSetColorMode(m) },
                        label = { Text(m, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        // Interactive Graph Topology Canvas
        item {
            SectionHeader("Spatiotemporal Risk Graph", "Colored by ${state.graphColorMode}", Icons.Outlined.DeviceHub)
            GlassCard {
                val intMap = state.intersections.associateBy { it.id }
                val gMap = analysis.associateBy { it.nodeId }
                val primaryColor = MaterialTheme.colorScheme.primary
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(225.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(sem.mapBackground)
                ) {
                    state.segments.forEach { seg ->
                        val a = intMap[seg.fromId] ?: return@forEach
                        val b = intMap[seg.toId] ?: return@forEach
                        val riskNorm = (seg.riskScore / 100.0).toFloat()
                        drawLine(
                            color = Color(0xFF38BDF8).copy(alpha = 0.25f + riskNorm * 0.45f),
                            start = Offset(a.x * size.width, a.y * size.height),
                            end = Offset(b.x * size.width, b.y * size.height),
                            strokeWidth = 2f + riskNorm * 4f
                        )
                    }
                    state.intersections.forEach { inter ->
                        val ga = gMap[inter.id] ?: return@forEach
                        val c = Offset(inter.x * size.width, inter.y * size.height)
                        val nodeColor = when (state.graphColorMode) {
                            "Community" -> if (ga.communityId == 0) sem.critical else sem.positive
                            "Betweenness" -> if (ga.betweennessCentrality > 0.6) sem.warning else primaryColor
                            "Heuristic" -> if (ga.heuristicRisk >= 70) sem.critical else if (ga.heuristicRisk >= 55) sem.warning else sem.positive
                            else -> if (ga.messagePassingGnnBaselineRisk >= 70) sem.critical else if (ga.messagePassingGnnBaselineRisk >= 60) sem.warning else sem.positive
                        }
                        val isSel = inter.id == state.selectedGraphNodeId
                        if (isSel) {
                            drawCircle(primaryColor.copy(alpha = 0.35f), radius = 30f, center = c)
                        }
                        drawCircle(nodeColor, radius = 14f + (ga.pageRankRisk.toFloat() * 0.1f), center = c)
                        drawCircle(Color.White, radius = 3.5f, center = c)
                    }
                }
            }
        }

        // Selected Node Detail
        if (selected != null) {
            item {
                GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${selected.nodeId} • ${selected.label}", style = MaterialTheme.typography.titleMedium)
                        Text("Cluster: Community ${selected.communityId + 1}  •  Emergency Access: ${"%.1f".format(selected.emergencyAccessScore)}/100", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        HorizontalBarList(
                            items = listOf(
                                "2-Layer Msg-Passing Baseline" to selected.messagePassingGnnBaselineRisk,
                                "Raw Heuristic Node Risk" to selected.heuristicRisk,
                                "PageRank Propagated Risk" to selected.pageRankRisk,
                                "Betweenness Centrality (×100)" to selected.betweennessCentrality * 100.0,
                                "Degree Centrality (×100)" to selected.degreeCentrality * 100.0
                            ),
                            barColor = MaterialTheme.colorScheme.primary,
                            suffix = "",
                            maxValue = 100.0
                        )
                    }
                }
            }
        }

        // Node Table
        item { SectionHeader("All Nodes Ranked by Propagated Risk", "Tap a node to inspect centrality metrics") }
        items(analysis.size) { idx ->
            val g = analysis[idx]
            GlassCard(
                modifier = Modifier.clickable { onSelectNode(g.nodeId) },
                accentBorder = if (g.nodeId == state.selectedGraphNodeId) MaterialTheme.colorScheme.primary else null
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${g.nodeId} • ${g.label}", style = MaterialTheme.typography.titleSmall)
                        Text("Deg ${"%.2f".format(g.degreeCentrality)} • Betw ${"%.2f".format(g.betweennessCentrality)} • Comm #${g.communityId + 1}", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${"%.1f".format(g.messagePassingGnnBaselineRisk)}", style = MaterialTheme.typography.titleMedium, color = sem.critical)
                        Text("Heur ${"%.1f".format(g.heuristicRisk)}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    }
                }
            }
        }

        item {
            DecisionSupportBanner("Graph Risk executes Brandes betweenness, risk-weighted PageRank, and 2-layer message-passing aggregation (baseline heuristic — NOT a trained PyTorch Geometric GNN checkpoint).")
        }
    }
}
