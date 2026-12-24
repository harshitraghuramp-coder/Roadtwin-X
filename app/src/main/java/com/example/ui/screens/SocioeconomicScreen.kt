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
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SocioeconomicInputs
import com.example.data.model.SocioeconomicResult
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalBarList
import com.example.ui.components.KpiTile
import com.example.ui.components.LineSeriesChart
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun SocioeconomicScreen(
    result: SocioeconomicResult,
    onInputsChange: (SocioeconomicInputs) -> Unit
) {
    val sem = RoadTwinColors.semantic
    val inp = result.inputs

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Socioeconomic Impact Calculator", "Transparent CBA, NPV, BCR & sensitivity analysis", Icons.Outlined.Calculate)
            DecisionSupportBanner(result.disclaimer)
        }

        // Core Output KPIs
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    label = "Net Present Value",
                    value = "₹${"%.1f".format(result.npvLakhs)}L",
                    unitOrDelta = "PV Benefits ₹${"%.1f".format(result.pvBenefitsLakhs)}L",
                    accent = if (result.npvLakhs >= 0) sem.positive else sem.critical,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Benefit-Cost Ratio",
                    value = "${"%.2f".format(result.benefitCostRatio)}×",
                    unitOrDelta = result.paybackYears?.let { "Payback ~${"%.1f".format(it)} yrs" } ?: "No payback in horizon",
                    accent = if (result.benefitCostRatio >= 1.0) MaterialTheme.colorScheme.primary else sem.warning,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Editable Assumptions
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Editable Planning Assumptions", style = MaterialTheme.typography.titleSmall)
                    AssumptionSlider("Capital Cost (₹ Lakhs)", inp.capitalCostLakhs, 2f..40f) {
                        onInputsChange(inp.copy(capitalCostLakhs = it.toDouble()))
                    }
                    AssumptionSlider("Annual Maintenance (₹ Lakhs/yr)", inp.annualMaintenanceLakhs, 0.2f..6f) {
                        onInputsChange(inp.copy(annualMaintenanceLakhs = it.toDouble()))
                    }
                    AssumptionSlider("Discount Rate (%)", inp.discountRatePct, 2f..15f) {
                        onInputsChange(inp.copy(discountRatePct = it.toDouble()))
                    }
                    AssumptionSlider("Analysis Horizon (Years)", inp.horizonYears.toDouble(), 5f..25f) {
                        onInputsChange(inp.copy(horizonYears = it.toInt()))
                    }
                    AssumptionSlider("Annual Safety Value Proxy (₹ Lakhs/yr)", inp.annualSafetyValueProxyLakhs, 0.5f..12f) {
                        onInputsChange(inp.copy(annualSafetyValueProxyLakhs = it.toDouble()))
                    }
                    AssumptionSlider("Annual Medical/Access Benefit (₹ Lakhs/yr)", inp.annualAccessMedicalBenefitLakhs, 0f..8f) {
                        onInputsChange(inp.copy(annualAccessMedicalBenefitLakhs = it.toDouble()))
                    }
                }
            }
        }

        // Cumulative Cash Flow Chart
        item {
            SectionHeader("Cumulative Net Cash Flow (Undiscounted)", "Illustrative trajectory over ${inp.horizonYears} years")
            GlassCard {
                LineSeriesChart(
                    values = result.annualNetCashFlows.map { it.second },
                    labels = result.annualNetCashFlows.map { it.first },
                    lineColor = if (result.npvLakhs >= 0) sem.positive else sem.warning
                )
            }
        }

        // Sensitivity Analysis
        item {
            SectionHeader("Sensitivity Analysis", "Benefit & cost stress-test scenarios")
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalBarList(
                        items = result.sensitivityScenarios.map { it.label to it.bcr },
                        barColor = MaterialTheme.colorScheme.secondary,
                        suffix = "× BCR",
                        maxValue = (result.sensitivityScenarios.maxOfOrNull { it.bcr } ?: 2.0).coerceAtLeast(2.0)
                    )
                }
            }
        }

        items(result.sensitivityScenarios, key = { it.label }) { sc ->
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sc.label, style = MaterialTheme.typography.titleSmall)
                        Text("Benefits ${sc.benefitMultiplier}× • Costs ${sc.costMultiplier}×", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("NPV ₹${"%.1f".format(sc.npvLakhs)}L", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (sc.npvLakhs >= 0) sem.positive else sem.critical)
                        Text("BCR ${"%.2f".format(sc.bcr)}×", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun AssumptionSlider(label: String, value: Double, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("${"%.1f".format(value)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value.toFloat(), onValueChange = onChange, valueRange = range)
    }
}
