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
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AuditLogEntity
import com.example.ui.RoadTwinUiState
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    state: RoadTwinUiState,
    auditLogs: List<AuditLogEntity>,
    onToggleTheme: () -> Unit,
    onSeedChange: (Long) -> Unit,
    onReplicationsChange: (Int) -> Unit,
    onToggleCloudAi: (Boolean) -> Unit,
    onClearHistory: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    val fmt = SimpleDateFormat("HH:mm:ss", Locale.US)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("System Configuration", "Reproducibility, appearance & AI routing", Icons.Outlined.Settings)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Command Center Dark Theme", style = MaterialTheme.typography.titleSmall)
                            Text("Switch between Dark Navy and Daylight Light modes", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        }
                        Switch(checked = state.isDarkTheme, onCheckedChange = { onToggleTheme() }, modifier = Modifier.testTag("theme_switch"))
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Gemini Cloud AI (Firebase AI Logic)", style = MaterialTheme.typography.titleSmall)
                            Text("No API key required; App Check attested", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        }
                        Switch(checked = state.useGeminiCloudAi, onCheckedChange = onToggleCloudAi)
                    }

                    Text("Global Random Seed (Reproducibility)", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(42L, 108L, 2026L, 777L).forEach { seed ->
                            FilterChip(
                                selected = state.globalSeed == seed,
                                onClick = { onSeedChange(seed) },
                                label = { Text("$seed", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Text("Counterfactual Paired Replications: ${state.replications} seeds", style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = state.replications.toFloat(),
                        onValueChange = { onReplicationsChange(it.toInt()) },
                        valueRange = 3f..10f
                    )

                    OutlinedButton(onClick = onClearHistory, modifier = Modifier.fillMaxWidth()) {
                        Text("Clear Local Audit & Simulation History")
                    }
                }
            }
        }

        item {
            DecisionSupportBanner("Responsible AI: RoadTwin-X is strictly a decision-support research environment. It never interfaces with live traffic controllers or public infrastructure.")
        }

        item { SectionHeader("System Audit Log", "${auditLogs.size} recent recorded events", Icons.Outlined.History) }
        items(auditLogs.take(15), key = { it.id }) { log ->
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.action, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(log.details, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                    Text(fmt.format(Date(log.timestampMs)), style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                }
            }
        }
    }
}
