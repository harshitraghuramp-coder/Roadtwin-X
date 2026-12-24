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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.EvidenceChainReport
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun EvidenceExplorerScreen(report: EvidenceChainReport?) {
    val sem = RoadTwinColors.semantic
    if (report == null) return
    var selectedNodeId by remember(report) { mutableStateOf(report.nodes.lastOrNull()?.id ?: "EV-REC") }
    val selected = report.nodes.firstOrNull { it.id == selectedNodeId }
    val primaryColor = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile("Completeness", "${"%.0f".format(report.completenessPct)}%", report.qualityGrade, sem.positive, modifier = Modifier.weight(1f))
                KpiTile("Evidence Links", "${report.links.size}", "${report.nodes.size} traceable nodes", primaryColor, modifier = Modifier.weight(1f))
            }
        }
        item {
            SectionHeader("Explainable Evidence Knowledge Graph", "Data → Model → Causal → Sim → Agent → Recommendation", Icons.Outlined.AccountTree)
            GlassCard {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(sem.mapBackground)
                ) {
                    val map = report.nodes.associateBy { it.id }
                    report.links.forEach { link ->
                        val a = map[link.fromId] ?: return@forEach
                        val b = map[link.toId] ?: return@forEach
                        drawLine(
                            color = primaryColor.copy(alpha = 0.55f),
                            start = Offset(a.x * size.width, a.y * size.height),
                            end = Offset(b.x * size.width, b.y * size.height),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                    }
                    report.nodes.forEach { n ->
                        val isSel = n.id == selectedNodeId
                        val col = when (n.layer) {
                            "DATA" -> Color(0xFF10B981)
                            "CAUSAL" -> Color(0xFFA78BFA)
                            "SIM" -> Color(0xFFF59E0B)
                            "RECOMMENDATION" -> Color(0xFF22D3EE)
                            else -> primaryColor
                        }
                        drawCircle(
                            color = col.copy(alpha = if (isSel) 1f else 0.78f),
                            radius = if (isSel) 18f else 13f,
                            center = Offset(n.x * size.width, n.y * size.height)
                        )
                        if (isSel) {
                            drawCircle(Color.White, radius = 6f, center = Offset(n.x * size.width, n.y * size.height))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    report.nodes.forEach { n ->
                        FilterChip(
                            selected = n.id == selectedNodeId,
                            onClick = { selectedNodeId = n.id },
                            label = { Text(n.label.replace("\n", " "), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }
        selected?.let { node ->
            item {
                GlassCard(accentBorder = primaryColor.copy(alpha = 0.6f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(node.label.replace("\n", " "), style = MaterialTheme.typography.titleSmall)
                        Text("${node.layer} • ${node.provenance.shortLabel} • ${node.versionOrDate}", style = MaterialTheme.typography.labelSmall, color = primaryColor, fontWeight = FontWeight.Bold)
                        Text(node.detail, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Tracked Assumptions & Audit Rules", style = MaterialTheme.typography.titleSmall)
                    report.assumptionsSummary.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = sem.textMuted) }
                }
            }
        }
        item { DecisionSupportBanner("Every recommendation traces back to explicit inputs, model versions, and assumptions — zero fabricated citations.") }
    }
}
