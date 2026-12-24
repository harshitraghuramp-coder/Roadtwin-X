package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.GovernmentProjectEntity
import com.example.data.model.ProjectStatus
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalBarList
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun ActionTrackingScreen(
    projects: List<GovernmentProjectEntity>,
    canApprove: Boolean,
    approverLabel: String,
    onCreateProposal: (String, String, Double, String) -> Unit,
    onAdvanceStage: (GovernmentProjectEntity) -> Unit
) {
    val sem = RoadTwinColors.semantic
    var title by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("Highway Engineering") }
    var budgetText by remember { mutableStateOf("2.5") }
    var targetDate by remember { mutableStateOf("2027-05-30") }

    val totalBudget = projects.sumOf { it.budgetLakhs }
    val completedCount = projects.count {
        it.statusName == ProjectStatus.COMPLETED.name || it.statusName == ProjectStatus.POST_EVALUATION.name
    }
    val deptTotals = remember(projects) {
        projects.groupBy { it.department }
            .map { (dept, list) -> dept to list.sumOf { it.budgetLakhs } }
            .sortedByDescending { it.second }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Government Action Tracking", "8-stage proposal-to-evaluation Kanban workflow", Icons.Outlined.AssignmentTurnedIn)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    label = "Active Proposals",
                    value = "${projects.size}",
                    unitOrDelta = "$completedCount completed/eval",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Planned Budget",
                    value = "₹${"%.1f".format(totalBudget)}L",
                    unitOrDelta = "Illustrative allocation",
                    accent = sem.positive,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Create New Proposal
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Create Implementation Proposal", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Proposal Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("proposal_title_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = department,
                            onValueChange = { department = it },
                            label = { Text("Department") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                        OutlinedTextField(
                            value = budgetText,
                            onValueChange = { budgetText = it },
                            label = { Text("₹ Lakhs") },
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                    OutlinedTextField(
                        value = targetDate,
                        onValueChange = { targetDate = it },
                        label = { Text("Target Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                val b = budgetText.toDoubleOrNull()?.coerceIn(0.2, 500.0) ?: 2.5
                                onCreateProposal(title.trim(), department.trim().ifBlank { "Highway Engineering" }, b, targetDate)
                                title = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("create_proposal_button")
                    ) {
                        Text("Submit Proposal")
                    }
                }
            }
        }

        // 8-Step Horizontal Kanban Board
        item {
            SectionHeader("8-Step Workflow Board", "Swipe horizontally • Approvals require Authority/Admin role")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProjectStatus.entries.forEach { stage ->
                    val itemsInStage = projects.filter { it.statusName == stage.name }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.width(238.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${stage.stepNumber}. ${stage.label.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("${itemsInStage.size}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                            }
                            LinearProgressIndicator(
                                progress = { stage.stepNumber / 8f },
                                modifier = Modifier.fillMaxWidth().height(3.dp)
                            )
                            if (itemsInStage.isEmpty()) {
                                Text("No items in stage", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                            } else {
                                itemsInStage.forEach { p ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(p.id, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                            Text(p.title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                            Text("${p.department} • ₹${"%.1f".format(p.budgetLakhs)}L", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                                            Text("Target: ${p.targetDate}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                                            if (p.approvedBy != null) {
                                                Text("Approved: ${p.approvedBy}", style = MaterialTheme.typography.labelSmall, color = sem.positive, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            if (stage != ProjectStatus.POST_EVALUATION) {
                                                val needsApproval = stage == ProjectStatus.TECHNICAL_REVIEW && !canApprove
                                                OutlinedButton(
                                                    onClick = { onAdvanceStage(p) },
                                                    enabled = !needsApproval,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        if (needsApproval) "Authority Required" else if (stage == ProjectStatus.COMPLETED) "Link Post-Eval" else "Advance Stage",
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Department Budget Chart
        if (deptTotals.isNotEmpty()) {
            item {
                SectionHeader("Department Budget Summary", "Illustrative INR Lakhs by department")
                GlassCard {
                    HorizontalBarList(
                        items = deptTotals,
                        barColor = MaterialTheme.colorScheme.secondary,
                        suffix = "L"
                    )
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Current approval identity: $approverLabel", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
        }
    }
}
