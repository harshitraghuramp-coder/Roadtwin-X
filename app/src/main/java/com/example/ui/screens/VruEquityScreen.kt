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
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.VruEquityReport
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalBarList
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun VruEquityScreen(report: VruEquityReport?) {
    val sem = RoadTwinColors.semantic
    if (report == null) return
    val delta = report.compositeWithInterventions - report.compositeBaseline

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile("Baseline Equity", "${"%.1f".format(report.compositeBaseline)}", "7 VRU groups", sem.warning, modifier = Modifier.weight(1f))
                KpiTile("With Interventions", "${"%.1f".format(report.compositeWithInterventions)}", "${if (delta >= 0) "+" else ""}${"%.1f".format(delta)} pts gain", sem.positive, modifier = Modifier.weight(1f))
            }
        }
        item {
            SectionHeader("Road-User Accessibility Comparison", "Post-intervention equity scorecards (0–100)", Icons.Outlined.AccessibilityNew)
            GlassCard {
                HorizontalBarList(
                    items = report.groupScorecards.map { it.groupName to it.withInterventionsScore },
                    barColor = sem.positive,
                    suffix = ""
                )
            }
        }
        items(report.groupScorecards, key = { it.groupName }) { g ->
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(g.groupName, style = MaterialTheme.typography.titleSmall)
                        Text(g.keyNeed, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        Text("Est. crossing wait: ${"%.0f".format(g.waitTimeSec)}s", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${"%.1f".format(g.withInterventionsScore)}/100", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = sem.positive)
                        Text("${if (g.delta >= 0) "+" else ""}${"%.1f".format(g.delta)}", style = MaterialTheme.typography.labelSmall, color = sem.positive)
                    }
                }
            }
        }
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Policy Trade-offs & Recommendations", style = MaterialTheme.typography.titleSmall)
                    report.policyTradeoffs.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = sem.warning) }
                    report.recommendations.forEach { Text("✓ $it", style = MaterialTheme.typography.bodySmall, color = sem.textMuted) }
                }
            }
        }
        item { DecisionSupportBanner("Zero personal demographic attributes are inferred from imagery or tracking data. Weights are transparent and documented.") }
    }
}
