package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.InfraPassportEntity
import com.example.data.model.RiskSeverity
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityChip
import com.example.ui.theme.RoadTwinColors

@Composable
fun InfraPassportScreen(passports: List<InfraPassportEntity>) {
    val context = LocalContext.current
    val sem = RoadTwinColors.semantic
    var selectedId by remember(passports) { mutableStateOf(passports.firstOrNull()?.segmentId) }
    val selected = passports.firstOrNull { it.segmentId == selectedId } ?: passports.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Road Infrastructure Health Passport", "Persistent digital record per corridor segment", Icons.Outlined.Badge)
            DecisionSupportBanner("Each passport consolidates geometry, inspection dates, defects, interventions, and a deterministic segment QR identifier. Synthetic baseline clearly labeled.")
        }

        if (selected != null) {
            item {
                GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DeterministicQrMatrix(
                                seedText = selected.segmentId,
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(selected.segmentId, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text(selected.name, style = MaterialTheme.typography.titleMedium)
                                Text("${selected.roadClass} • ${selected.coordsText}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                                val sev = when {
                                    selected.conditionScore < 45 -> RiskSeverity.CRITICAL
                                    selected.conditionScore < 60 -> RiskSeverity.HIGH
                                    selected.conditionScore < 75 -> RiskSeverity.MODERATE
                                    else -> RiskSeverity.LOW
                                }
                                SeverityChip(sev, labelOverride = "HEALTH ${"%.0f".format(selected.conditionScore)}/100")
                            }
                        }
                        Text("Last Inspection: ${selected.lastInspectionDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text("Recorded Defects: ${selected.defectsCsv}", style = MaterialTheme.typography.bodySmall)
                        Text("Linked Interventions: ${selected.interventionsCsv}", style = MaterialTheme.typography.bodySmall, color = sem.positive)
                        Text(selected.notes, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                        Button(
                            onClick = {
                                val text = buildString {
                                    appendLine("RoadTwin-X Infrastructure Health Passport")
                                    appendLine("ID: ${selected.segmentId}")
                                    appendLine("Segment: ${selected.name} (${selected.roadClass})")
                                    appendLine("Coords: ${selected.coordsText}")
                                    appendLine("Condition Score: ${"%.1f".format(selected.conditionScore)}/100")
                                    appendLine("Last Inspection: ${selected.lastInspectionDate}")
                                    appendLine("Defects: ${selected.defectsCsv}")
                                    appendLine("Interventions: ${selected.interventionsCsv}")
                                    appendLine("Note: ${selected.notes}")
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "RoadTwin-X Passport ${selected.segmentId}")
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Passport"))
                            },
                            modifier = Modifier.fillMaxWidth().testTag("passport_share_button")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export / Share Health Passport")
                        }
                    }
                }
            }
        }

        item { SectionHeader("All Corridor Passports", "${passports.size} indexed segments", Icons.Outlined.QrCode2) }
        items(passports, key = { it.segmentId }) { p ->
            val isSel = p.segmentId == selected?.segmentId
            GlassCard(
                accentBorder = if (isSel) MaterialTheme.colorScheme.primary else null,
                modifier = Modifier.clickable { selectedId = p.segmentId }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${p.segmentId} • ${p.name}", style = MaterialTheme.typography.titleSmall)
                        Text("${p.roadClass} • Inspected ${p.lastInspectionDate}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${"%.0f".format(p.conditionScore)}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

/**
 * Deterministic visual QR-style identifier matrix generated from the segment ID hash
 * for offline visual segment identification.
 */
@Composable
private fun DeterministicQrMatrix(seedText: String, modifier: Modifier = Modifier) {
    val grid = 11
    Canvas(modifier = modifier) {
        val pad = size.minDimension * 0.1f
        val cell = (size.minDimension - pad * 2) / grid
        var hash = seedText.hashCode().toLong() and 0xFFFFFFFFL
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val isCorner = (r < 3 && c < 3) || (r < 3 && c >= grid - 3) || (r >= grid - 3 && c < 3)
                val isBorder = r == 0 || r == 2 || c == 0 || c == 2 ||
                    r == grid - 1 || r == grid - 3 || c == grid - 1 || c == grid - 3
                val filled = if (isCorner) {
                    isBorder || ((r == 1 || r == grid - 2) && (c == 1 || c == grid - 2))
                } else {
                    hash = (hash * 1103515245L + 12345L + r * 31 + c * 17) and 0x7FFFFFFFL
                    (hash % 10L) < 5L
                }
                if (filled) {
                    drawRect(
                        color = Color(0xFF080F1C),
                        topLeft = Offset(pad + c * cell, pad + r * cell),
                        size = Size(cell * 0.96f, cell * 0.96f)
                    )
                }
            }
        }
    }
}
