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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.GeneratedReportEntity
import com.example.ui.RoadTwinUiState
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportsScreen(
    state: RoadTwinUiState,
    reportsHistory: List<GeneratedReportEntity>,
    onExportPdf: (android.content.Context, Boolean) -> Unit,
    onExportCsv: (android.content.Context, Boolean) -> Unit,
    onShareReport: (android.content.Context, GeneratedReportEntity) -> Unit
) {
    val context = LocalContext.current
    val sem = RoadTwinColors.semantic
    val fmt = SimpleDateFormat("MMM dd, HH:mm", Locale.US)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Automated Research Reports", "Export reproducible PDF dossiers & CSV datasets")
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Includes: Executive summary, digital twin config (seed=${state.globalSeed}), intersection risk table, paired counterfactual comparison, 9-agent synthesis, ₹${"%.1f".format(state.budgetLakhs)}L optimal portfolio, bootstrap uncertainty, and limitations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.textMuted
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onExportPdf(context, true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_pdf_button")
                        ) {
                            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PDF Report")
                        }
                        OutlinedButton(
                            onClick = { onExportCsv(context, true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_csv_button")
                        ) {
                            Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("CSV Export")
                        }
                    }
                    OutlinedButton(
                        onClick = { onExportPdf(context, false) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save PDF Snapshot to Local History Only")
                    }
                }
            }
        }

        item { SectionHeader("Generated Report History", "${reportsHistory.size} saved locally via Room") }
        if (reportsHistory.isEmpty()) {
            item {
                DecisionSupportBanner("No reports exported yet. Tap 'PDF Report' or 'CSV Export' to create a shareable dossier.")
            }
        } else {
            items(reportsHistory, key = { it.id }) { rep ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rep.title, style = MaterialTheme.typography.titleSmall)
                            Text("${rep.format} • ${rep.sizeBytes / 1024} KB • ${fmt.format(Date(rep.timestampMs))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(rep.summary, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        }
                        IconButton(onClick = { onShareReport(context, rep) }) {
                            Icon(Icons.Outlined.Share, contentDescription = "Share report", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
