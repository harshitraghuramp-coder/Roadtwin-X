package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.RoadTwinUiState
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalBarList
import com.example.ui.components.KpiTile
import com.example.ui.components.LineSeriesChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SyntheticDataBadge
import com.example.ui.theme.RoadTwinColors

@Composable
fun UncertaintyScreen(
    state: RoadTwinUiState,
    onRecompute: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    val rep = state.uncertaintyReport ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SyntheticDataBadge()
                OutlinedButton(onClick = onRecompute) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Resample")
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile("Bootstrap Mean", "${"%.1f".format(rep.bootstrapMeanRisk)}", "95% CI [${"%.1f".format(rep.bootstrapCiLow)}, ${"%.1f".format(rep.bootstrapCiHigh)}]", MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                KpiTile("Completeness", "${"%.1f".format(rep.dataCompletenessPct)}%", "SD ±${"%.2f".format(rep.bootstrapStdDev)}", sem.positive, modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile("Baseline F1", "${"%.2f".format(rep.baselineModelF1)}", "ROC-AUC ${"%.2f".format(rep.baselineModelRocAuc)}", sem.info, modifier = Modifier.weight(1f))
                KpiTile("Shift Status", "${"%.1f".format(rep.distributionShiftScore)}%", rep.shiftStatus, if (rep.distributionShiftScore >= 25) sem.critical else sem.warning, modifier = Modifier.weight(1f))
            }
        }

        item {
            SectionHeader("Bootstrap Risk Distribution (200 Resamples)", "Sorted empirical cumulative distribution", Icons.Outlined.Assessment)
            GlassCard {
                LineSeriesChart(
                    values = rep.bootstrapSamples,
                    labels = listOf("2.5%", "25%", "50%", "75%", "97.5%"),
                    lineColor = sem.research
                )
            }
        }

        item {
            SectionHeader("Holdout Validation (L2 Logistic Baseline)", "Measured on 70/30 split of synthetic trajectory labels", Icons.Outlined.VerifiedUser)
            GlassCard {
                HorizontalBarList(
                    items = listOf(
                        "Precision" to rep.baselineModelPrecision * 100.0,
                        "Recall" to rep.baselineModelRecall * 100.0,
                        "F1-Score" to rep.baselineModelF1 * 100.0,
                        "ROC-AUC" to rep.baselineModelRocAuc * 100.0,
                        "Calibration (1 − Brier)" to (1.0 - rep.brierCalibrationScore).coerceIn(0.0, 1.0) * 100.0
                    ),
                    barColor = sem.positive,
                    suffix = "%",
                    maxValue = 100.0
                )
            }
        }

        item {
            SectionHeader("Missing Data & Anonymization Audit", "Explicitly flags intentionally dropped PII fields")
            GlassCard {
                HorizontalBarList(
                    items = rep.missingFieldsSummary,
                    barColor = sem.warning,
                    suffix = "% missing",
                    maxValue = 100.0
                )
            }
        }

        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Known Model Limitations", style = MaterialTheme.typography.titleSmall)
                    rep.limitations.forEach { l ->
                        Text("• $l", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                }
            }
        }

        item {
            DecisionSupportBanner(rep.validationNote)
        }
    }
}
