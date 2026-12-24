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
import androidx.compose.material.icons.outlined.CellTower
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.V2xConfig
import com.example.data.model.V2xSimulationResult
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun VirtualV2xScreen(
    config: V2xConfig,
    result: V2xSimulationResult?,
    onConfigChange: (V2xConfig) -> Unit
) {
    val sem = RoadTwinColors.semantic
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Virtual V2X Communication Lab", "Simulated V2V & V2I cooperative safety alerts", Icons.Outlined.CellTower)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Enable Cooperative V2X", style = MaterialTheme.typography.titleSmall)
                        Switch(checked = config.enabled, onCheckedChange = { onConfigChange(config.copy(enabled = it)) })
                    }
                    Text("Connected Vehicles: ${config.connectedVehiclePct.toInt()}%", style = MaterialTheme.typography.labelSmall)
                    Slider(value = config.connectedVehiclePct.toFloat(), onValueChange = { onConfigChange(config.copy(connectedVehiclePct = it.toDouble())) }, valueRange = 10f..100f)
                    Text("Packet Latency: ${config.packetLatencyMs} ms", style = MaterialTheme.typography.labelSmall)
                    Slider(value = config.packetLatencyMs.toFloat(), onValueChange = { onConfigChange(config.copy(packetLatencyMs = it.toInt())) }, valueRange = 20f..280f)
                    Text("Link Reliability: ${config.reliabilityPct.toInt()}%", style = MaterialTheme.typography.labelSmall)
                    Slider(value = config.reliabilityPct.toFloat(), onValueChange = { onConfigChange(config.copy(reliabilityPct = it.toDouble())) }, valueRange = 60f..99f)
                }
            }
        }
        if (result != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile("Risk (No V2X → V2X)", "${"%.1f".format(result.v2xRisk)}", "vs ${"%.1f".format(result.baselineRisk)} base", sem.positive, modifier = Modifier.weight(1f))
                    KpiTile("Conflicts Δ", "${result.v2xConflicts}", "vs ${result.baselineConflicts} base", MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile("RSUs Deployed", "${result.rsuCount}", "${config.rsuSpacingMeters}m spacing", sem.info, modifier = Modifier.weight(1f))
                    KpiTile("Delivery Rate", "${"%.0f".format(result.messageDeliveryRatePct)}%", "Lead ${"%.1f".format(result.effectiveWarningLeadSec)}s", sem.warning, modifier = Modifier.weight(1f))
                }
            }
            items(result.sampleNotifications, key = { it.id }) { n ->
                GlassCard(accentBorder = if (n.delivered) sem.positive.copy(alpha = 0.4f) else sem.critical.copy(alpha = 0.4f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${n.type} • ${n.locationLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(n.message, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            if (n.delivered) "${n.latencyMs}ms" else "DROP",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (n.delivered) sem.positive else sem.critical,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        item { DecisionSupportBanner("SIMULATED V2X ONLY: This virtual environment does NOT transmit radio signals to or control real vehicles or roadside units.") }
    }
}
