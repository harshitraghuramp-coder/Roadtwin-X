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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.ui.RoadTwinUiState
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.data.model.ComplianceClassification
import com.example.ui.components.SeverityChip
import com.example.ui.theme.RoadTwinColors

@Composable
fun InfrastructureAuditScreen(
    state: RoadTwinUiState,
    onRunSampleAudit: () -> Unit,
    onAuditUri: (android.content.Context, android.net.Uri) -> Unit,
    onRunGeminiDeepAudit: () -> Unit
) {
    val context = LocalContext.current
    val sem = RoadTwinColors.semantic
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onAuditUri(context, uri)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("AI Infrastructure Document Audit", "Upload TXT, CSV, JSON, or searchable PDF notes", Icons.Outlined.Description)
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { picker.launch(arrayOf("text/*", "application/pdf", "application/json", "*/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_audit_doc_button")
                        ) {
                            Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload Doc")
                        }
                        OutlinedButton(
                            onClick = onRunSampleAudit,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sample_audit_button")
                        ) {
                            Text("Load Sample")
                        }
                    }
                    OutlinedButton(
                        onClick = onRunGeminiDeepAudit,
                        enabled = !state.isAuditingDoc,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gemini_deep_audit_button")
                    ) {
                        if (state.isAuditingDoc) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing with Gemini...")
                        } else {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Run Gemini AI Deep Audit")
                        }
                    }
                }
            }
        }

        if (state.auditError != null) {
            item {
                GlassCard(accentBorder = sem.critical) {
                    Text("Audit Error: ${state.auditError}", style = MaterialTheme.typography.bodySmall, color = sem.critical)
                }
            }
        }

        val res = state.auditResult
        if (res != null) {
            item {
                GlassCard(accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(res.fileName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Text(if (res.usedGeminiAi) "GEMINI AI" else "GROUNDED LOCAL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(res.summary, style = MaterialTheme.typography.bodySmall)
                        if (res.evidenceWarning != null) {
                            Text("⚠ ${res.evidenceWarning}", style = MaterialTheme.typography.bodySmall, color = sem.warning)
                        }
                    }
                }
            }

            if (res.safetyConcerns.isNotEmpty()) {
                item { SectionHeader("Evidence-Linked Findings", "${res.safetyConcerns.size} topics matched") }
                items(res.safetyConcerns.size) { idx ->
                    val f = res.safetyConcerns[idx]
                    GlassCard {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(f.topic, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                SeverityChip(f.severity)
                            }
                            val clsColor = when (f.complianceStatus) {
                                ComplianceClassification.SUPPORTS_COMPLIANCE -> sem.positive
                                ComplianceClassification.POTENTIAL_ISSUE -> sem.warning
                                ComplianceClassification.INSUFFICIENT_EVIDENCE -> sem.textMuted
                                ComplianceClassification.NOT_APPLICABLE -> MaterialTheme.colorScheme.secondary
                            }
                            Text(
                                "Classification: ${f.complianceStatus.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = clsColor
                            )
                            Text(f.finding, style = MaterialTheme.typography.bodySmall)
                            Text("Reference: ${f.pageRef}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Missing Information Areas", style = MaterialTheme.typography.titleSmall, color = sem.warning)
                        if (res.missingInformation.isEmpty()) {
                            Text("All core audit domains referenced.", style = MaterialTheme.typography.bodySmall, color = sem.positive)
                        } else {
                            res.missingInformation.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = sem.textMuted) }
                        }
                        Text("Recommended Follow-Ups", style = MaterialTheme.typography.titleSmall, color = sem.positive)
                        res.followUpActions.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        } else {
            item {
                DecisionSupportBanner("No document audited yet. Tap 'Load Sample' to inspect a synthetic NH-44 rural highway speed audit report, or upload any local text/PDF/CSV file.")
            }
        }
    }
}
