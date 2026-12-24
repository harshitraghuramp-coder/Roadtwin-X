package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Signpost
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AdvisoryBoardEntity
import com.example.data.model.AdvisoryBoardStatus
import com.example.data.model.AdvisoryBoardType
import com.example.data.model.CitizenLanguage
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoadTwinColors

@Composable
fun AdvisoryBoardsScreen(
    boards: List<AdvisoryBoardEntity>,
    canManage: Boolean,
    onCreateBoard: (String, String, AdvisoryBoardType, CitizenLanguage, String, String) -> Unit,
    onCycleStatus: (AdvisoryBoardEntity) -> Unit
) {
    val sem = RoadTwinColors.semantic
    var boardName by remember { mutableStateOf("") }
    var segment by remember { mutableStateOf("Kothur Approach") }
    var type by remember { mutableStateOf(AdvisoryBoardType.SPEED_ADVISORY) }
    var lang by remember { mutableStateOf(CitizenLanguage.ENGLISH) }
    var message by remember { mutableStateOf("CAUTION: Slow rural merging ahead — keep safe following distance") }
    var schedule by remember { mutableStateOf("Daily 06:00–21:00 (Virtual)") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Smart Highway Advisory Boards", "Simulated digital roadside messaging & scheduling", Icons.Outlined.Signpost)
            DecisionSupportBanner("Virtual simulation only — does NOT connect to or control real highway VMS signage. Multilingual preview supports EN / HI / TE / OR.")
        }

        // Virtual LED Sign Preview
        item {
            GlassCard(accentBorder = sem.warning.copy(alpha = 0.6f)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("LIVE VIRTUAL SIGN PREVIEW", style = MaterialTheme.typography.labelSmall, color = sem.warning)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0A0F14))
                            .border(2.dp, Color(0xFF334155), RoundedCornerShape(6.dp))
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "[ ${type.label.uppercase()} • ${lang.code.uppercase()} ]",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFBBF24)
                            )
                            Text(
                                text = message.ifBlank { "ENTER ADVISORY MESSAGE" },
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFDE68A)
                            )
                        }
                    }
                }
            }
        }

        // Create New Virtual Board
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (canManage) "Schedule Virtual Advisory Board" else "Switch to Gov Authority / Engineer role to create boards",
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (canManage) {
                        OutlinedTextField(
                            value = boardName,
                            onValueChange = { boardName = it },
                            label = { Text("Board Identifier / Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("board_name_input")
                        )
                        OutlinedTextField(
                            value = segment,
                            onValueChange = { segment = it },
                            label = { Text("Corridor Segment") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AdvisoryBoardType.entries.forEach { t ->
                                FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.label, style = MaterialTheme.typography.labelSmall) })
                            }
                        }
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CitizenLanguage.entries.forEach { l ->
                                FilterChip(selected = lang == l, onClick = { lang = l }, label = { Text(l.label, style = MaterialTheme.typography.labelSmall) })
                            }
                        }
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = { Text("Advisory Message") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("board_message_input")
                        )
                        OutlinedTextField(
                            value = schedule,
                            onValueChange = { schedule = it },
                            label = { Text("Display Schedule") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val nm = boardName.ifBlank { "$segment ${type.label}" }
                                onCreateBoard(nm, segment, type, lang, message, schedule)
                                boardName = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("create_board_button")
                        ) {
                            Text("Add Virtual Board")
                        }
                    }
                }
            }
        }

        // Deployed Virtual Boards & History
        item { SectionHeader("Board Registry & Status", "${boards.size} virtual signage records") }
        items(boards, key = { it.id }) { b ->
            val stColor = when {
                b.status.contains("Active", true) -> sem.positive
                b.status.contains("Scheduled", true) -> sem.info
                b.status.contains("Archived", true) -> sem.textMuted
                else -> sem.warning
            }
            GlassCard(accentBorder = stColor.copy(alpha = 0.45f)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${b.id} • ${b.name}", style = MaterialTheme.typography.titleSmall)
                            Text("${b.corridorSegment} • ${b.boardType} • ${b.languageCode.uppercase()}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = stColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, stColor.copy(alpha = 0.5f))
                        ) {
                            Text(b.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = stColor, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    Text(b.message, style = MaterialTheme.typography.bodySmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(b.scheduleLabel, style = MaterialTheme.typography.labelSmall, color = sem.textMuted, modifier = Modifier.weight(1f))
                        if (canManage) {
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(onClick = { onCycleStatus(b) }) {
                                Text("Advance State", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
