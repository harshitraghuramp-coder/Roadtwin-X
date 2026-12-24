package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.RoadTwinUiState
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.RadarCriteriaChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SyntheticDataBadge
import com.example.ui.theme.RoadTwinColors

@Composable
fun PolicyImpactScreen(
    state: RoadTwinUiState,
    onAddPolicy: (String, String, String, Double, Int, Double, Double, Double, String) -> Unit
) {
    val sem = RoadTwinColors.semantic
    var showBuilder by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var scope by remember { mutableStateOf("Kothur–Jadcherla (NH-44 Rural)") }
    var budget by remember { mutableFloatStateOf(5.5f) }
    var safety by remember { mutableFloatStateOf(82f) }
    var efficiency by remember { mutableFloatStateOf(72f) }
    var pedestrian by remember { mutableFloatStateOf(86f) }

    val topA = state.policies.firstOrNull()
    val topB = state.policies.getOrNull(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SyntheticDataBadge()
                OutlinedButton(
                    onClick = { showBuilder = !showBuilder },
                    modifier = Modifier.testTag("toggle_policy_builder_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (showBuilder) "Hide Form" else "New Policy")
                }
            }
        }

        if (showBuilder) {
            item {
                GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Define Policy Scenario", style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Policy Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = scope,
                            onValueChange = { scope = it },
                            label = { Text("Geographical Scope") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Text("Illustrative Budget: ₹${"%.1f".format(budget)}L", style = MaterialTheme.typography.labelSmall)
                        Slider(value = budget, onValueChange = { budget = it }, valueRange = 1f..15f)
                        Text("Safety Score: ${safety.toInt()}  |  Efficiency: ${efficiency.toInt()}  |  Pedestrian: ${pedestrian.toInt()}", style = MaterialTheme.typography.labelSmall)
                        Slider(value = safety, onValueChange = { safety = it }, valueRange = 40f..98f)
                        Slider(value = efficiency, onValueChange = { efficiency = it }, valueRange = 40f..98f)
                        Slider(value = pedestrian, onValueChange = { pedestrian = it }, valueRange = 40f..98f)
                        Button(
                            onClick = {
                                onAddPolicy(
                                    name.ifBlank { "Custom Safe Corridor Plan" },
                                    "Multi-Modal",
                                    scope,
                                    budget.toDouble(),
                                    8,
                                    safety.toDouble(),
                                    efficiency.toDouble(),
                                    pedestrian.toDouble(),
                                    "Evaluated via multi-criteria decision matrix."
                                )
                                name = ""
                                showBuilder = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_policy_button")
                        ) {
                            Text("Evaluate & Save Policy")
                        }
                    }
                }
            }
        }

        // Radar Multi-Criteria Comparison
        if (topA != null) {
            item {
                SectionHeader("Multi-Criteria Policy Comparison", "Top 2 policies overlaid across 6 criteria", Icons.Outlined.Policy)
                GlassCard {
                    val labels = listOf("Safety", "Efficiency", "Pedestrian", "Env", "Economic", "Equity")
                    RadarCriteriaChart(
                        labels = labels,
                        seriesA = listOf(topA.safetyScore, topA.efficiencyScore, topA.pedestrianScore, topA.environmentScore, topA.economicScore, topA.equityScore),
                        seriesAColor = MaterialTheme.colorScheme.primary,
                        seriesB = topB?.let { listOf(it.safetyScore, it.efficiencyScore, it.pedestrianScore, it.environmentScore, it.economicScore, it.equityScore) },
                        seriesBColor = sem.warning
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Cyan: ${topA.name}" + (if (topB != null) "   •   Amber: ${topB.name}" else ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.textMuted
                    )
                }
            }
        }

        // Evaluation Matrix Cards
        item { SectionHeader("Policy Evaluation Matrix", "No statutory/legal citations invented") }
        items(state.policies.size) { idx ->
            val p = state.policies[idx]
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.titleSmall)
                            Text("${p.category} • ${p.scope} • ₹${"%.1f".format(p.budgetLakhs)}L • ${p.durationWeeks}w", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        }
                        Text("${"%.1f".format(p.compositeScore)}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        "Safety ${p.safetyScore.toInt()} | Eff ${p.efficiencyScore.toInt()} | Ped ${p.pedestrianScore.toInt()} | Env ${p.environmentScore.toInt()} | Econ ${p.economicScore.toInt()} | Eq ${p.equityScore.toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.positive
                    )
                    Text(p.notes, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    Text("Evidence: ${p.evidenceRef}  (±${"%.1f".format(p.uncertaintyPct)}%)", style = MaterialTheme.typography.labelSmall, color = sem.warning)
                }
            }
        }

        item {
            DecisionSupportBanner("Policy scores reflect structured decision-support criteria only — not legal compliance certifications.")
        }
    }
}
