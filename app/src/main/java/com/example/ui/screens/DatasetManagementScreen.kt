package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.Dataset
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ImportedDatasetEntity
import com.example.data.synthetic.HyderabadDatasetGenerator
import com.example.ui.RoadTwinUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SyntheticDataBadge
import com.example.ui.theme.RoadTwinColors

@Composable
fun DatasetManagementScreen(
    state: RoadTwinUiState,
    importedDatasets: List<ImportedDatasetEntity>,
    onImportUri: (android.content.Context, android.net.Uri) -> Unit,
    onExportCsv: (android.content.Context, Boolean) -> Unit
) {
    val context = LocalContext.current
    val sem = RoadTwinColors.semantic
    val summaries = HyderabadDatasetGenerator.defaultDatasetSummaries(
        importedCount = importedDatasets.sumOf { it.recordCount },
        conflictCount = state.surrogateSummary?.conflicts?.size ?: 0
    )
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportUri(context, uri)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SyntheticDataBadge()
            SectionHeader("Multimodal Data Ingestion", "CSV, JSON & GeoJSON schema validation + provenance", Icons.Outlined.Dataset)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { picker.launch(arrayOf("text/*", "application/json", "*/*")) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("import_dataset_button")
                ) {
                    Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Import CSV/JSON")
                }
                OutlinedButton(
                    onClick = { onExportCsv(context, true) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download CSV")
                }
            }
        }

        items(summaries.size) { idx ->
            val ds = summaries[idx]
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ds.name, style = MaterialTheme.typography.titleSmall)
                        Text("${ds.type} • ${ds.provenance}", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${ds.recordCount} rows", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text("${"%.1f".format(ds.completenessPct)}% valid", style = MaterialTheme.typography.labelSmall, color = if (ds.completenessPct > 90) sem.positive else sem.warning)
                    }
                }
            }
        }

        if (importedDatasets.isNotEmpty()) {
            item { SectionHeader("Imported Local Datasets", "Validated & persisted in Room DB") }
            items(importedDatasets, key = { it.id }) { imp ->
                GlassCard(accentBorder = sem.positive.copy(alpha = 0.45f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(imp.name, style = MaterialTheme.typography.titleSmall)
                            Text("${imp.format} • ${imp.provenance}", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${imp.validRows}/${imp.recordCount} valid", style = MaterialTheme.typography.labelSmall, color = sem.positive)
                            Text("${imp.missingValuesCount} empty cells", style = MaterialTheme.typography.labelSmall, color = sem.warning)
                        }
                    }
                }
            }
        }
    }
}
