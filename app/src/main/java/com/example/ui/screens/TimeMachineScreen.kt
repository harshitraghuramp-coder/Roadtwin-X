package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.History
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TwinSnapshotEntity
import com.example.domain.engine.TimeMachineEngine
import com.example.ui.components.GlassCard
import com.example.ui.components.LineSeriesChart
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun TimeMachineScreen(
    snapshots: List<TwinSnapshotEntity>,
    onCaptureSnapshot: (String, String) -> Unit,
    onRestoreSnapshot: (TwinSnapshotEntity) -> Unit
) {
    val sem = RoadTwinColors.semantic
    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var timelineIdx by remember(snapshots.size) { mutableFloatStateOf(0f) }

    val ordered = snapshots.reversed()
    val focused = ordered.getOrNull(timelineIdx.toInt().coerceIn(0, (ordered.size - 1).coerceAtLeast(0)))
    val latest = snapshots.firstOrNull()
    val comparison = if (focused != null && latest != null && focused.id != latest.id) {
        TimeMachineEngine.compare(focused, latest)
    } else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Digital Twin Time Machine", "Save reproducible seeds, configs & compare history", Icons.Outlined.History)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Snapshot Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Notes / Bookmark Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onCaptureSnapshot(name, note)
                            name = ""; note = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Current Twin Snapshot")
                    }
                }
            }
        }

        if (ordered.size >= 2) {
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Interactive Timeline Replay (${ordered.size} saved)", style = MaterialTheme.typography.titleSmall)
                        Slider(
                            value = timelineIdx,
                            onValueChange = { timelineIdx = it },
                            valueRange = 0f..(ordered.lastIndex.toFloat().coerceAtLeast(1f))
                        )
                        focused?.let {
                            Text("Selected: ${it.name} • Seed ${it.seed} • Risk ${"%.1f".format(it.relativeRisk)} • Conflicts ${it.simulatedConflicts}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        LineSeriesChart(
                            values = ordered.map { it.relativeRisk },
                            labels = ordered.mapIndexed { i, _ -> "S${i + 1}" },
                            lineColor = MaterialTheme.colorScheme.primary,
                            secondaryValues = ordered.map { it.equityIndex },
                            secondaryColor = sem.positive
                        )
                    }
                }
            }
        }

        if (comparison != null) {
            item {
                GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Side-by-Side Comparison", style = MaterialTheme.typography.titleSmall)
                        Text("${comparison.snapshotAName} vs ${comparison.snapshotBName}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        Text("Risk Δ: ${"%.1f".format(comparison.riskDelta)} • Speed Risk Δ: ${"%.1f".format(comparison.speedRiskDelta)} • Conflicts Δ: ${comparison.conflictsDelta} • Equity Δ: ${"%.1f".format(comparison.equityDelta)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(comparison.notes, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                }
            }
        }

        items(snapshots, key = { it.id }) { s ->
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.name, style = MaterialTheme.typography.titleSmall)
                        Text("${s.corridorLabel} • ${s.weatherName} • Seed ${s.seed}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        Text("Risk ${"%.1f".format(s.relativeRisk)} | Speed ${"%.1f".format(s.speedRiskIndex)} | Equity ${"%.1f".format(s.equityIndex)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    OutlinedButton(onClick = { onRestoreSnapshot(s) }) {
                        Text("Restore")
                    }
                }
            }
        }
    }
}
