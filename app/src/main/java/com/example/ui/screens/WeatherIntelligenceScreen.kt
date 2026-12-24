package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.WeatherIntelligenceReport
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalBarList
import com.example.ui.components.KpiTile
import com.example.ui.components.LineSeriesChart
import com.example.ui.components.SectionHeader
import com.example.ui.theme.RoadTwinColors

@Composable
fun WeatherIntelligenceScreen(
    report: WeatherIntelligenceReport?,
    isLoading: Boolean,
    onRefreshWeather: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Predictive Weather Risk Intelligence", report?.corridorLabel ?: "Open-Meteo live observations & 24h forecast", Icons.Outlined.WbCloudy)
            Button(onClick = onRefreshWeather, enabled = !isLoading, modifier = Modifier.fillMaxWidth()) {
                Text(if (isLoading) "Fetching Open-Meteo…" else "Refresh Live Weather & 24h Forecast")
            }
        }
        if (report != null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(
                        label = if (report.current?.isLive == true) "LIVE Temp" else "Scenario",
                        value = report.current?.let { "${"%.1f".format(it.temperatureC)}°C" } ?: "—",
                        unitOrDelta = report.current?.conditionLabel ?: "No live fix",
                        accent = sem.info,
                        modifier = Modifier.weight(1f)
                    )
                    KpiTile(
                        label = "Peak Forecast Risk",
                        value = "${"%.1f".format(report.peakRiskValue)}",
                        unitOrDelta = "Hour ${report.peakRiskHour} (±${"%.1f".format(report.uncertaintyPct)}%)",
                        accent = sem.warning,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (report.hourlyForecast.isNotEmpty()) {
                item {
                    SectionHeader("24h Relative Speed-Weather Risk Forecast", "Open-Meteo forecast (distinct from observed current weather)")
                    GlassCard {
                        LineSeriesChart(
                            values = report.hourlyForecast.map { it.relativeRiskIndex },
                            labels = report.hourlyForecast.map { it.hourLabel },
                            lineColor = sem.info
                        )
                    }
                }
            }
            item {
                SectionHeader("Alternative Weather Scenario Comparison", "Simulated environmental modifiers")
                GlassCard {
                    HorizontalBarList(
                        items = report.scenarioComparison,
                        barColor = sem.warning,
                        suffix = ""
                    )
                }
            }
            item {
                DecisionSupportBanner("Freshness: ${report.freshnessLabel}. ${report.sourceNote}")
            }
        }
    }
}
