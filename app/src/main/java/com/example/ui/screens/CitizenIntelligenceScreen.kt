package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CitizenReportEntity
import com.example.data.model.CitizenLanguage
import com.example.domain.engine.CitizenIntelligenceEngine
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun CitizenIntelligenceScreen(
    reports: List<CitizenReportEntity>,
    defaultLat: Double,
    defaultLon: Double,
    onSubmitReport: (CitizenLanguage, String, Double, Double, String?, Boolean) -> Unit,
    onAdvanceStatus: (CitizenReportEntity) -> Unit
) {
    val sem = RoadTwinColors.semantic
    var lang by remember { mutableStateOf(CitizenLanguage.ENGLISH) }
    var text by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var usedVoice by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> photoUri = uri?.toString() }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                text = if (text.isBlank()) spoken else "$text $spoken"
                usedVoice = true
            }
        }
    }

    val clusters = remember(reports) { CitizenIntelligenceEngine.buildClusters(reports) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile("Total Reports", "${reports.size}", "${clusters.size} spatial clusters", MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                KpiTile("Verified", "${reports.count { it.status == "Verified" || it.status == "Resolved" }}", "Zero PII stored", sem.positive, modifier = Modifier.weight(1f))
            }
        }
        item {
            SectionHeader("Multilingual Citizen Reporting", "English • हिन्दी • తెలుగు • ଓଡ଼ିଆ", Icons.Outlined.ReportProblem)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CitizenLanguage.entries.forEach { l ->
                            FilterChip(
                                selected = lang == l,
                                onClick = { lang = l },
                                label = { Text(l.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text(CitizenIntelligenceEngine.uiPrompt(lang), style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.PhotoCamera, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (photoUri != null) "Photo ✓" else "Photo")
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "${lang.code}-IN")
                                }
                                runCatching { voiceLauncher.launch(intent) }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Mic, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (usedVoice) "Voice ✓" else "Voice")
                        }
                    }
                    Text("Pinned coords (voluntary corridor center): ${"%.4f".format(defaultLat)}, ${"%.4f".format(defaultLon)}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    Button(
                        onClick = {
                            if (text.isNotBlank()) {
                                onSubmitReport(lang, text.trim(), defaultLat, defaultLon, photoUri, usedVoice)
                                text = ""; photoUri = null; usedVoice = false
                            }
                        },
                        enabled = text.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Submit Report")
                    }
                }
            }
        }
        items(reports, key = { it.id }) { r ->
            GlassCard(accentBorder = if (r.isDuplicate) sem.warning.copy(alpha = 0.5f) else null) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${r.category} • ${r.languageCode.uppercase()}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(r.status, style = MaterialTheme.typography.labelSmall, color = sem.positive, fontWeight = FontWeight.Bold)
                    }
                    Text(r.translatedEnglish, style = MaterialTheme.typography.bodySmall)
                    Text("Cluster ${r.clusterId} • ${if (r.isDuplicate) "Possible Duplicate" else "Unique"} • ${"%.4f".format(r.lat)}, ${"%.4f".format(r.lon)}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                    if (r.status != "Resolved") {
                        OutlinedButton(onClick = { onAdvanceStatus(r) }) {
                            Text("Advance Workflow (${CitizenIntelligenceEngine.nextStatus(r.status).label})")
                        }
                    }
                }
            }
        }
        item { DecisionSupportBanner("Uses zero-permission Android Photo Picker and optional voluntary voice/coordinates. No personal identifiers or location history stored.") }
    }
}
