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
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FederatedRoundResult
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.LineSeriesChart
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun FederatedLearningScreen(
    rounds: List<FederatedRoundResult>,
    onRunSimulation: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    val latest = rounds.lastOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Federated Highway Learning (FedAvg)", "4 simulated organizations — weights averaged, raw data stays local", Icons.Outlined.Hub)
            Button(onClick = onRunSimulation, modifier = Modifier.fillMaxWidth()) {
                Text("Run 6 Federated Learning Rounds")
            }
        }
        if (latest != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile("Global Accuracy", "${"%.1f".format(latest.globalAuc * 100)}%", "vs local ${"%.1f".format(latest.meanLocalAuc * 100)}%", sem.positive, modifier = Modifier.weight(1f))
                    KpiTile("Global Log-Loss", "${"%.3f".format(latest.globalLoss)}", "${"%.2f".format(latest.communicationMb)} MB total", MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                }
            }
            item {
                SectionHeader("Global (Cyan) vs Local-Only (Amber) Accuracy", "Across ${rounds.size} FedAvg communication rounds")
                GlassCard {
                    LineSeriesChart(
                        values = rounds.map { it.globalAuc * 100.0 },
                        labels = rounds.map { "R${it.roundNumber}" },
                        lineColor = MaterialTheme.colorScheme.primary,
                        secondaryValues = rounds.map { it.meanLocalAuc * 100.0 },
                        secondaryColor = sem.warning
                    )
                }
            }
            items(latest.nodeStatuses, key = { it.nodeId }) { n ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(n.organizationName, style = MaterialTheme.typography.titleSmall)
                            Text("${n.region} • ${n.sampleCount} local rows (never uploaded)", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Glob ${"%.1f".format(n.globalAuc * 100)}%", style = MaterialTheme.typography.labelMedium, color = sem.positive, fontWeight = FontWeight.Bold)
                            Text("Loc ${"%.1f".format(n.localAuc * 100)}%", style = MaterialTheme.typography.labelSmall, color = sem.warning)
                        }
                    }
                }
            }
        }
        item {
            DecisionSupportBanner("Simulated research demonstration using synthetic non-IID datasets. Does NOT claim production differential-privacy certification.")
        }
    }
}
