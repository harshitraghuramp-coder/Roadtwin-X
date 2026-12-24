package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AnimalCrossingReportEntity
import com.example.data.model.AnimalCrossingCluster
import com.example.data.model.RiskSeverity
import com.example.domain.engine.EcosystemSeedEngine
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SeverityChip
import com.example.ui.theme.RoadTwinColors

@Composable
fun AnimalCrossingScreen(
    reports: List<AnimalCrossingReportEntity>,
    defaultLat: Double,
    defaultLon: Double,
    canVerify: Boolean,
    onSubmitReport: (String, RiskSeverity, String, String, Double, Double, String?) -> Unit,
    onToggleVerified: (AnimalCrossingReportEntity) -> Unit
) {
    val sem = RoadTwinColors.semantic
    val speciesOptions = listOf("Cattle / Livestock", "Nilgai / Deer", "Stray Dogs", "Wild Boar", "Monkey Troop")
    var species by remember { mutableStateOf(speciesOptions.first()) }
    var severity by remember { mutableStateOf(RiskSeverity.MODERATE) }
    var seasonNote by remember { mutableStateOf("Dusk / dawn crossing") }
    var description by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        photoUri = uri?.toString()
    }
    val clusters: List<AnimalCrossingCluster> = remember(reports) {
        EcosystemSeedEngine.clusterAnimalReports(reports)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Animal Crossing Safety Intel", "Historical & citizen wildlife observation clustering", Icons.Outlined.Pets)
            DecisionSupportBanner("Observations are clearly marked Verified vs Unverified. Does NOT claim real-time animal tracking; used solely for signage & ecological crossing planning.")
        }

        // Log sighting
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Log Animal Crossing Observation", style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        speciesOptions.forEach { sp ->
                            FilterChip(selected = species == sp, onClick = { species = sp }, label = { Text(sp, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(RiskSeverity.LOW, RiskSeverity.MODERATE, RiskSeverity.HIGH).forEach { sev ->
                            FilterChip(selected = severity == sev, onClick = { severity = sev }, label = { Text(sev.label) })
                        }
                    }
                    OutlinedTextField(
                        value = seasonNote,
                        onValueChange = { seasonNote = it },
                        label = { Text("Seasonal / Time Context") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Location / Sighting Notes") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("wildlife_desc_input")
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (photoUri != null) "Photo Attached" else "Add Photo")
                        }
                        Button(
                            onClick = {
                                if (description.isNotBlank()) {
                                    onSubmitReport(species, severity, seasonNote, description.trim(), defaultLat, defaultLon, photoUri)
                                    description = ""
                                    photoUri = null
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("wildlife_submit_button")
                        ) {
                            Text("Submit Report")
                        }
                    }
                }
            }
        }

        // Spatial Clusters
        if (clusters.isNotEmpty()) {
            item { SectionHeader("Clustered Crossing Zones", "${clusters.size} spatial clusters (2 km radius)") }
            items(clusters, key = { it.clusterId }) { cl ->
                GlassCard(accentBorder = sem.warning.copy(alpha = 0.45f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${cl.clusterId} • ${cl.speciesSummary}", style = MaterialTheme.typography.titleSmall)
                            SeverityChip(cl.riskSeverity, labelOverride = "${cl.reportCount} OBS")
                        }
                        Text("Verified: ${cl.verifiedCount}/${cl.reportCount} • ${"%.4f".format(cl.centerLat)}, ${"%.4f".format(cl.centerLon)}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        Text("Context: ${cl.seasonalContext}", style = MaterialTheme.typography.bodySmall)
                        Text("Proposal: ${cl.proposal}", style = MaterialTheme.typography.bodySmall, color = sem.positive)
                    }
                }
            }
        }

        // Individual Observations
        item { SectionHeader("Observation Log", "${reports.size} records") }
        items(reports, key = { it.id }) { r ->
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${r.id} • ${r.species}", style = MaterialTheme.typography.titleSmall)
                            Text(r.seasonNote, style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (r.verified) sem.positiveContainer else sem.warningContainer,
                            border = BorderStroke(1.dp, (if (r.verified) sem.positive else sem.warning).copy(alpha = 0.5f))
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (r.verified) {
                                    Icon(Icons.Outlined.Verified, contentDescription = null, tint = sem.positive, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                }
                                Text(
                                    if (r.verified) "VERIFIED" else "UNVERIFIED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (r.verified) sem.positive else sem.warning
                                )
                            }
                        }
                    }
                    Text(r.description, style = MaterialTheme.typography.bodySmall)
                    if (canVerify) {
                        OutlinedButton(onClick = { onToggleVerified(r) }) {
                            Text(if (r.verified) "Mark Unverified" else "Verify Observation", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
