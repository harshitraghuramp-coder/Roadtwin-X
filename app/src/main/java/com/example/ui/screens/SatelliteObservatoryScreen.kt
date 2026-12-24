package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SatelliteAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.SatelliteChangeReport
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalBarList
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun SatelliteObservatoryScreen(
    report: SatelliteChangeReport?,
    onAnalyzeBitmap: (String, android.graphics.Bitmap) -> Unit
) {
    val context = LocalContext.current
    val sem = RoadTwinColors.semantic

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.let { bmp ->
                        onAnalyzeBitmap("Uploaded_Satellite_Tile.png", bmp)
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Satellite Infrastructure Observatory", "Sentinel-2 compatible resolution & pixel change proxy", Icons.Outlined.SatelliteAlt)
            Button(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload Satellite / Aerial Image (ExG Analysis)")
            }
        }
        if (report != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile("Resolution", "${"%.0f".format(report.resolutionMeters)}m / px", if (report.analyzedCustomImage) "Uploaded image" else "Sentinel-2 ref", sem.info, modifier = Modifier.weight(1f))
                    KpiTile("Change Index", "${"%.1f".format(report.changeIndex)}", "Built-up ${"%.1f".format(report.builtUpDeltaPct)}%", sem.warning, modifier = Modifier.weight(1f))
                }
            }
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(report.areaName, style = MaterialTheme.typography.titleSmall)
                        Text(report.sourceLabel, style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        HorizontalBarList(
                            items = listOf(
                                (if (report.analyzedCustomImage) "Built-Up Surface Share" else "Built-Up Expansion Delta") to report.builtUpDeltaPct.coerceIn(0.0, 100.0),
                                (if (report.analyzedCustomImage) "Vegetation (ExG Proxy)" else "Vegetation Retention") to kotlin.math.abs(report.vegetationDeltaPct).coerceIn(0.0, 100.0)
                            ),
                            barColor = MaterialTheme.colorScheme.primary,
                            suffix = "%"
                        )
                    }
                }
            }
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Flagged Assessment Areas", style = MaterialTheme.typography.titleSmall)
                        report.zonesFlagged.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = sem.textMuted) }
                    }
                }
            }
            item { DecisionSupportBanner(report.limitationNote) }
        }
    }
}
