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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.OptimizationWeights
import com.example.ui.RoadTwinUiState
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.ParetoScatterChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SyntheticDataBadge
import com.example.ui.theme.RoadTwinColors

@Composable
fun BudgetOptimizationScreen(
    state: RoadTwinUiState,
    onBudgetChange: (Double) -> Unit,
    onWeightsChange: ((OptimizationWeights) -> OptimizationWeights) -> Unit,
    onApplyToCounterfactual: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    val opt = state.optimizationResult ?: return
    val rec = opt.recommended

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SyntheticDataBadge()
                Text("Solved in ${opt.executionTimeMs}ms", style = MaterialTheme.typography.labelSmall, color = sem.positive)
            }
        }

        // Budget & Weight Controls
        item {
            SectionHeader("Budget Constraint & MCDA Weights", "Exact 0/1 Knapsack Dynamic Programming", Icons.Outlined.AccountBalanceWallet)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Available Budget (Illustrative INR)", style = MaterialTheme.typography.titleSmall)
                        Text("₹${"%.1f".format(state.budgetLakhs)}L", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = state.budgetLakhs.toFloat(),
                        onValueChange = { onBudgetChange(it.toDouble()) },
                        valueRange = 2f..25f
                    )
                    Text("Safety Weight: ${(state.optWeights.safety * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    Slider(
                        value = state.optWeights.safety.toFloat(),
                        onValueChange = { v -> onWeightsChange { it.copy(safety = v.toDouble()) } },
                        valueRange = 0.1f..0.7f
                    )
                    Text("Accessibility Weight: ${(state.optWeights.accessibility * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    Slider(
                        value = state.optWeights.accessibility.toFloat(),
                        onValueChange = { v -> onWeightsChange { it.copy(accessibility = v.toDouble()) } },
                        valueRange = 0.05f..0.5f
                    )
                }
            }
        }

        // Summary KPIs
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile("Allocated", "₹${"%.1f".format(rec.totalCostLakhs)}L", "Remaining ₹${"%.1f".format(rec.remainingBudgetLakhs)}L", MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                KpiTile("Sim Risk Red", "-${"%.1f".format(rec.expectedRiskReductionPct)}%", "${rec.selectedInterventions.size} selected works", sem.positive, modifier = Modifier.weight(1f))
            }
        }

        // Pareto Frontier Chart
        item {
            SectionHeader("Pareto Frontier (Cost vs Benefit)", "Optimal portfolio highlighted in cyan", Icons.Outlined.AutoGraph)
            GlassCard {
                ParetoScatterChart(points = opt.paretoFrontier)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Cyan Halo: Recommended Knapsack  •  Green: Non-dominated Frontier  •  Gray: Dominated Portfolios",
                    style = MaterialTheme.typography.labelSmall,
                    color = sem.textMuted
                )
            }
        }

        // Recommended Portfolio List
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionHeader("Recommended Portfolio", "${rec.method}")
            }
            Button(
                onClick = onApplyToCounterfactual,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_portfolio_button")
            ) {
                Icon(Icons.Outlined.CompareArrows, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Simulate Optimal Portfolio in Counterfactual")
            }
        }
        items(rec.selectedInterventions.size) { idx ->
            val iv = rec.selectedInterventions[idx]
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${iv.id} • ${iv.title}", style = MaterialTheme.typography.titleSmall)
                        Text("${iv.targetName} • ${iv.durationWeeks}w • ${iv.usersAffectedDaily} users/day", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("₹${"%.1f".format(iv.costLakhs)}L", style = MaterialTheme.typography.titleSmall, color = sem.warning)
                        Text("-${iv.safetyRiskReductionPct}% sim", style = MaterialTheme.typography.labelSmall, color = sem.positive)
                    }
                }
            }
        }

        // Alternative Feasible Portfolios
        item { SectionHeader("Alternative Feasible Portfolios", "Heuristic baselines for comparison") }
        items(opt.alternatives.size) { idx ->
            val alt = opt.alternatives[idx]
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(alt.name, style = MaterialTheme.typography.titleSmall)
                        Text("${alt.method} • ${alt.selectedInterventions.size} items", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("₹${"%.1f".format(alt.totalCostLakhs)}L", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text("-${"%.1f".format(alt.expectedRiskReductionPct)}% sim", style = MaterialTheme.typography.labelSmall, color = sem.positive)
                    }
                }
            }
        }

        item {
            DecisionSupportBanner("All intervention costs in INR lakhs (₹) are illustrative demonstration estimates for portfolio optimization benchmarking.")
        }
    }
}
