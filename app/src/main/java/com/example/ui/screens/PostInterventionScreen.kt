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
import androidx.compose.material.icons.outlined.ModelTraining
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PostInterventionRecordEntity
import com.example.data.model.PostInterventionSummary
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.LineSeriesChart
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun PostInterventionScreen(
    records: List<PostInterventionRecordEntity>,
    summary: PostInterventionSummary?,
    onToggleApproval: (PostInterventionRecordEntity) -> Unit
) {
    val sem = RoadTwinColors.semantic
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (summary != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile("Pred vs Obs Bias", "${"%.1f".format(summary.biasPct)} pts", "RMSE ${"%.1f".format(summary.rmsePct)}%", if (summary.recalibrationNeeded) sem.warning else sem.positive, modifier = Modifier.weight(1f))
                    KpiTile("Drift Status", summary.driftStatus, "Model ${summary.modelVersion}", MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                }
            }
            if (records.isNotEmpty()) {
                item {
                    SectionHeader("Predicted (Cyan) vs Observed (Amber) Reduction %", "Human approval required before model recalibration", Icons.Outlined.ModelTraining)
                    GlassCard {
                        LineSeriesChart(
                            values = records.map { it.predictedReductionPct },
                            labels = records.map { it.id },
                            lineColor = MaterialTheme.colorScheme.primary,
                            secondaryValues = records.map { it.observedReductionPct },
                            secondaryColor = sem.warning
                        )
                    }
                }
            }
            item {
                GlassCard(accentBorder = if (summary.recalibrationNeeded) sem.warning.copy(alpha = 0.55f) else sem.positive.copy(alpha = 0.5f)) {
                    Text(summary.recommendation, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        items(records, key = { it.id }) { rec ->
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rec.interventionTitle, style = MaterialTheme.typography.titleSmall)
                        Text("${rec.corridorName} • ${rec.sampleDays}d • ${rec.dataQualityLabel}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        Text("Pred ${"%.1f".format(rec.predictedReductionPct)}% vs Obs ${"%.1f".format(rec.observedReductionPct)}%", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                    OutlinedButton(onClick = { onToggleApproval(rec) }) {
                        Text(if (rec.approvedForRecalibration) "Approved ✓" else "Approve")
                    }
                }
            }
        }
        item {
            DecisionSupportBanner("Uses synthetic before/after observations when real post-deployment logs are unavailable. Model updates always require human approval.")
        }
    }
}
