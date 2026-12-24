package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.color
import com.example.ui.RoadTwinUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityChip
import com.example.ui.components.SyntheticDataBadge
import com.example.ui.theme.RoadTwinColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MultiAgentScreen(
    state: RoadTwinUiState,
    onSelectAgent: (String) -> Unit,
    onRerun: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    val agents = state.agentFindings
    val selected = agents.firstOrNull { it.agentId == state.selectedAgentId } ?: agents.lastOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SyntheticDataBadge()
                OutlinedButton(onClick = onRerun) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Re-Evaluate")
                }
            }
        }

        // Hub-and-Spoke Agent Communication Diagram
        item {
            SectionHeader("Agent Communication Topology", "8 specialist agents synthesize into Decision Orchestrator", Icons.Outlined.Hub)
            GlassCard {
                val primaryColor = MaterialTheme.colorScheme.primary
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(sem.mapBackground)
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension * 0.37f
                    val specialists = agents.take(8)

                    specialists.forEachIndexed { idx, ag ->
                        val angle = -Math.PI / 2 + idx * 2 * Math.PI / specialists.size.coerceAtLeast(1)
                        val px = cx + (cos(angle) * radius).toFloat()
                        val py = cy + (sin(angle) * radius).toFloat()
                        val col = ag.status.color(sem.positive, sem.warning, Color(0xFFF97316), sem.critical)
                        val isSel = ag.agentId == state.selectedAgentId
                        drawLine(
                            color = if (isSel) primaryColor else col.copy(alpha = 0.45f),
                            start = Offset(px, py),
                            end = Offset(cx, cy),
                            strokeWidth = if (isSel) 4.5f else 2f
                        )
                        drawCircle(col.copy(alpha = 0.25f), radius = if (isSel) 20f else 15f, center = Offset(px, py))
                        drawCircle(col, radius = if (isSel) 11f else 8f, center = Offset(px, py))
                    }
                    // Center Orchestrator node
                    drawCircle(Color(0xFF22D3EE).copy(alpha = 0.28f), radius = 26f, center = Offset(cx, cy))
                    drawCircle(Color(0xFF22D3EE), radius = 15f, center = Offset(cx, cy))
                    drawCircle(Color.White, radius = 4.5f, center = Offset(cx, cy))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Center: AG-09 Decision Orchestrator • Tap any agent card below to inspect findings & conflicts.",
                    style = MaterialTheme.typography.labelSmall,
                    color = sem.textMuted
                )
            }
        }

        // Selected Agent Detailed Inspector
        if (selected != null) {
            item {
                val accent = selected.status.color(sem.positive, sem.warning, Color(0xFFF97316), sem.critical)
                GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${selected.agentId} • ${selected.agentName}", style = MaterialTheme.typography.titleMedium)
                                Text(selected.role, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                            }
                            Text("${"%.1f".format(selected.objectiveScore)}", style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.Bold)
                        }
                        Text("Findings", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        selected.findings.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }

                        Text("Evidence", style = MaterialTheme.typography.labelSmall, color = sem.info)
                        selected.evidence.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = sem.textMuted) }

                        Text("Recommendations", style = MaterialTheme.typography.labelSmall, color = sem.positive)
                        selected.recommendations.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }

                        Text("Conflicts & Trade-offs", style = MaterialTheme.typography.labelSmall, color = sem.warning)
                        selected.conflictsWith.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = sem.warning) }

                        Text("Assumptions: ${selected.assumptions}  |  Uncertainty: ±${"%.1f".format(selected.uncertaintyPct)}%", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    }
                }
            }
        }

        // All 9 Agent Cards
        item { SectionHeader("All 9 Computational Agents", "Rule-based & simulation-grounded evaluation") }
        items(agents.size) { idx ->
            val ag = agents[idx]
            val isSel = ag.agentId == state.selectedAgentId
            GlassCard(
                modifier = Modifier.clickable { onSelectAgent(ag.agentId) },
                accentBorder = if (isSel) MaterialTheme.colorScheme.primary else null
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${ag.agentId} • ${ag.agentName}", style = MaterialTheme.typography.titleSmall)
                        Text(ag.role, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${"%.1f".format(ag.objectiveScore)}/100", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        SeverityChip(ag.status, labelOverride = "±${"%.1f".format(ag.uncertaintyPct)}%")
                    }
                }
            }
        }
    }
}
