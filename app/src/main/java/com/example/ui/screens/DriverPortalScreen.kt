package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Signpost
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AdvisoryBoardEntity
import com.example.data.local.SavedTripEntity
import com.example.data.model.CitizenLanguage
import com.example.data.model.GoldenHourReport
import com.example.data.model.RestCoverageReport
import com.example.data.model.WeatherIntelligenceReport
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.KpiTile
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun DriverPortalScreen(
    corridorLabel: String,
    corridorLengthKm: Double,
    weather: WeatherIntelligenceReport?,
    advisoryBoards: List<AdvisoryBoardEntity>,
    restReport: RestCoverageReport?,
    goldenHour: GoldenHourReport?,
    savedTrips: List<SavedTripEntity>,
    onSaveTrip: (String, String) -> Unit,
    onDeleteTrip: (String) -> Unit,
    onOpenGisMap: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    var lang by remember { mutableStateOf(CitizenLanguage.ENGLISH) }
    var origin by remember { mutableStateOf("Kothur") }
    var destination by remember { mutableStateOf("Shadnagar") }

    val activeBoards = advisoryBoards.filter { it.status.contains("Active", true) || it.status.contains("Scheduled", true) }

    val heading = when (lang) {
        CitizenLanguage.ENGLISH -> "Pre-Trip Safety Companion"
        CitizenLanguage.HINDI -> "यात्रा पूर्व सुरक्षा सहायक"
        CitizenLanguage.TELUGU -> "ప్రయాణానికి ముందు భద్రతా సహాయకుడు"
        CitizenLanguage.ODIA -> "ଯାତ୍ରା ପୂର୍ବ ସୁରକ୍ଷା ସହାୟକ"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(heading, "Passenger-safe & pre-trip view • $corridorLabel", Icons.Outlined.DirectionsCar)
            DecisionSupportBanner("Pre-trip & passenger-safe summary only. Never interact with this screen while driving. Always follow posted legal road signs.")
        }

        // Multilingual Selector
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CitizenLanguage.entries.forEach { l ->
                    FilterChip(
                        selected = lang == l,
                        onClick = { lang = l },
                        label = { Text(l.label) }
                    )
                }
            }
        }

        // Large Readable Summary Cards
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    label = "Weather Risk",
                    value = weather?.current?.let { "${"%.0f".format(it.temperatureC)}°C" } ?: "Clear",
                    unitOrDelta = weather?.current?.conditionLabel ?: "Scenario baseline",
                    accent = sem.info,
                    icon = Icons.Outlined.WbCloudy,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Active Notices",
                    value = "${activeBoards.size}",
                    unitOrDelta = "Virtual corridor boards",
                    accent = sem.warning,
                    icon = Icons.Outlined.Signpost,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    label = "Rest Areas",
                    value = "${restReport?.facilities?.size ?: 0}",
                    unitOrDelta = "Max gap ${"%.1f".format(restReport?.maxGapKm ?: 0.0)} km",
                    accent = sem.positive,
                    icon = Icons.Outlined.LocalGasStation,
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    label = "Medical Care",
                    value = "${goldenHour?.facilities?.size ?: 0}",
                    unitOrDelta = "Est ~${"%.0f".format(goldenHour?.avgEstimatedMinutes ?: 0.0)} min avg",
                    accent = MaterialTheme.colorScheme.secondary,
                    icon = Icons.Outlined.LocalHospital,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Open Live Map CTA
        item {
            OutlinedButton(
                onClick = onOpenGisMap,
                modifier = Modifier.fillMaxWidth().testTag("driver_open_map_button")
            ) {
                Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Corridor Advisories & Stops on Map")
            }
        }

        // Active Advisories
        item { SectionHeader("Corridor Advisories", "Virtual highway advisory notices") }
        items(activeBoards, key = { it.id }) { b ->
            GlassCard(accentBorder = sem.warning.copy(alpha = 0.5f)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "${b.boardType.uppercase()} • ${b.corridorSegment}",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.warning,
                        fontWeight = FontWeight.Bold
                    )
                    Text(b.message, style = MaterialTheme.typography.bodyLarge)
                    Text("${b.scheduleLabel} • Virtual advisory only", style = MaterialTheme.typography.labelSmall, color = sem.textMuted)
                }
            }
        }

        // Nearby Rest Stops & Medical Facilities
        item { SectionHeader("Wayside Rest & Medical Stops", "Plan breaks before entering rural highway stretches") }
        items(restReport?.facilities.orEmpty(), key = { it.id }) { rf ->
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rf.name, style = MaterialTheme.typography.titleSmall)
                        val amenities = buildList {
                            if (rf.hasParking) add("Parking")
                            if (rf.hasToilets) add("Toilets")
                            if (rf.hasWaterFood) add("Water/Food")
                            if (rf.hasFuel) add("Fuel")
                        }.joinToString(" • ")
                        Text(amenities, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                    Text("KM ${"%.1f".format(rf.kmMarker)}", style = MaterialTheme.typography.labelMedium, color = sem.positive)
                }
            }
        }

        // Save Pre-Trip Summary
        item {
            SectionHeader("Save Pre-Trip Summary", "Stored locally on device (${"%.1f".format(corridorLengthKm)} km corridor)")
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = origin,
                            onValueChange = { origin = it },
                            label = { Text("Origin") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = destination,
                            onValueChange = { destination = it },
                            label = { Text("Destination") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = { if (origin.isNotBlank() && destination.isNotBlank()) onSaveTrip(origin, destination) },
                        modifier = Modifier.fillMaxWidth().testTag("driver_save_trip_button")
                    ) {
                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Trip Brief")
                    }
                }
            }
        }

        items(savedTrips, key = { it.id }) { trip ->
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${trip.origin} → ${trip.destination}", style = MaterialTheme.typography.titleSmall)
                        Text("${trip.corridorName} • ${"%.1f".format(trip.distanceKm)} km", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(trip.advisorySummary, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                    }
                    IconButton(onClick = { onDeleteTrip(trip.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete saved trip", tint = sem.textMuted)
                    }
                }
            }
        }
    }
}
