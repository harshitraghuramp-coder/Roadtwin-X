package com.example.domain.engine

import com.example.data.model.ContextSpeedAssessment
import com.example.data.model.Intersection
import com.example.data.model.RiskSeverity
import com.example.data.model.WeatherCondition

/**
 * Evaluates context-aware relative speed-related risk across Indian rural highway nodes
 * using weather, visibility, road geometry, infrastructure condition, speed variance,
 * and heterogeneous traffic exposure.
 * Strictly advisory: distinguishes legally permitted posted speed limits from
 * context-dependent safety considerations without issuing unvalidated driving commands.
 */
object SpeedIntelligenceEngine {

    fun assessNodes(
        intersections: List<Intersection>,
        weather: WeatherCondition
    ): List<ContextSpeedAssessment> {
        return intersections.map { node ->
            val varianceTerm = (node.speedStdDevKmh / 24.0).coerceIn(0.1, 1.2) * 28.0
            val weatherTerm = (weather.conflictMultiplier - 0.85).coerceAtLeast(0.1) * 24.0
            val infraDefTerm = ((1.0 - node.lightingScore) * 0.4 + (1.0 - node.crossingQuality) * 0.4 + (1.0 - node.drainageScore) * 0.2) * 32.0
            val pedMixTerm = (node.pedestrianVolumePerHr / 1000.0).coerceIn(0.1, 1.3) * 20.0
            val postedGapTerm = ((node.avgObservedSpeedKmh - node.postedSpeedKmh).coerceAtLeast(0.0) / 18.0) * 18.0

            val rawIndex = (varianceTerm + weatherTerm + infraDefTerm + pedMixTerm + postedGapTerm).coerceIn(18.0, 96.0)
            val severity = when {
                rawIndex >= 74 -> RiskSeverity.CRITICAL
                rawIndex >= 56 -> RiskSeverity.HIGH
                rawIndex >= 38 -> RiskSeverity.MODERATE
                else -> RiskSeverity.LOW
            }

            val total = (varianceTerm + weatherTerm + infraDefTerm + pedMixTerm + postedGapTerm).coerceAtLeast(1.0)
            val factors = listOf(
                "Speed Variance (SD ${"%.1f".format(node.speedStdDevKmh)} km/h)" to (varianceTerm / total * 100.0),
                "Weather & Visibility (${weather.label})" to (weatherTerm / total * 100.0),
                "Infrastructure Gaps" to (infraDefTerm / total * 100.0),
                "VRU / Pedestrian Mix" to (pedMixTerm / total * 100.0)
            ).sortedByDescending { it.second }

            val advisory = when {
                severity == RiskSeverity.CRITICAL ->
                    "High context-dependent speed mismatch near ${node.zoneType.lowercase()}; evaluate village gateway calming, signage, and pedestrian crossing separation for engineering review."
                severity == RiskSeverity.HIGH ->
                    "Elevated dispersion between heavy/agri vehicles and through traffic under ${weather.label}; assess radar feedback signage and lighting improvements."
                else ->
                    "Relatively moderate context risk; maintain signage visibility, shoulder clearance, and periodic speed dispersion monitoring."
            }

            ContextSpeedAssessment(
                locationId = node.id,
                locationName = node.name,
                zoneType = node.zoneType,
                postedSpeedLimitKmh = node.postedSpeedKmh,
                observedMeanSpeedKmh = node.avgObservedSpeedKmh,
                speedDispersionKmh = node.speedStdDevKmh,
                relativeSpeedRiskIndex = rawIndex,
                severity = severity,
                contextFactors = factors,
                advisoryConsideration = advisory,
                uncertaintyStdPct = 4.2 + (weather.conflictMultiplier - 1.0) * 5.0,
                legalVsSafetyNote = "Legally posted limit: ${node.postedSpeedKmh} km/h. Context risk index reflects infrastructure & ${weather.label.lowercase()} conditions only — advisory analysis, NOT a replacement for statutory limits or driving directives."
            )
        }.sortedByDescending { it.relativeSpeedRiskIndex }
    }
}
