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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AutonomousDiscoveryResult
import com.example.data.model.DiscoveredPortfolio
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.LineSeriesChart
import com.example.ui.components.ParetoScatterChart
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun AutonomousDiscoveryScreen(
    result: AutonomousDiscoveryResult?,
    budgetLakhs: Double,
    onRunDiscovery: (Double) -> Unit,
    onApplyPortfolioToCounterfactual: (DiscoveredPortfolio) -> Unit
) {
    val sem = RoadTwinColors.semantic
    var budgetSlider by remember(budgetLakhs) { mutableFloatStateOf(budgetLakhs.toFloat().coerceIn(3f, 25f)) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                "Autonomous Intervention Discovery",
                "Multi-objective Genetic Algorithm + Pareto frontier search",
                Icons.Outlined.AutoAwesome
            )
            GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Budget Cap", style = MaterialTheme.typography.labelMedium)
                        Text("₹${"%.1f".format(budgetSlider)} Lakhs", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = budgetSlider,
                        onValueChange = { budgetSlider = it },
                        valueRange = 3f..25f
                    )
                    Button(
                        onClick = { onRunDiscovery(budgetSlider.toDouble()) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_auto_discovery_button")
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Discover Optimal Portfolios (GA)")
                    }
                }
            }
        }

        if (result != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile("Evaluations", "${result.evaluationsCount}", "${result.generationsRun} gen • ${result.executionTimeMs}ms", MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                    KpiTile("Pareto Optimal", "${result.paretoPoints.count { it.isOptimal }}", "of ${result.paretoPoints.size} unique", sem.positive, modifier = Modifier.weight(1f))
                }
            }
            if (result.generationBestFitness.isNotEmpty()) {
                item {
                    SectionHeader("Evolutionary Convergence", "Best multi-objective fitness across generations")
                    GlassCard {
                        LineSeriesChart(
                            values = result.generationBestFitness,
                            labels = result.generationBestFitness.indices.map { "G${it + 1}" },
                            lineColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            if (result.paretoPoints.isNotEmpty()) {
                item {
                    SectionHeader("Pareto Frontier (Cost vs Safety Benefit)", "Cyan points are non-dominated portfolios")
                    GlassCard {
                        ParetoScatterChart(points = result.paretoPoints)
                    }
                }
            }
            items(result.topPortfolios, key = { it.rank }) { pf ->
                GlassCard(accentBorder = if (pf.rank == 1) sem.positive.copy(alpha = 0.65f) else null) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("#${pf.rank} ${pf.name}", style = MaterialTheme.typography.titleSmall)
                            Text("₹${"%.1f".format(pf.totalCostLakhs)}L", style = MaterialTheme.typography.labelMedium, color = sem.warning, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "Safety +${"%.1f".format(pf.safetyGainPct)}% • Access +${"%.0f".format(pf.accessibilityGain)} • Delay ${if (pf.delayDeltaSec >= 0) "+" else ""}${"%.1f".format(pf.delayDeltaSec)}s • Unc ±${"%.1f".format(pf.uncertaintyPct)}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(pf.rationale, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        Text("Items: ${pf.interventionIds.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        Spacer(modifier = Modifier.height(2.dp))
                        OutlinedButton(onClick = { onApplyPortfolioToCounterfactual(pf) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Test in Paired Counterfactual Sim")
                        }
                    }
                }
            }
            item { DecisionSupportBanner(result.advisoryDisclaimer) }
        }
    }
}
