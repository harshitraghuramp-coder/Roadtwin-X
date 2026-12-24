package com.example.domain.engine

import com.example.data.model.DataProvenance
import com.example.data.model.GisRouteCorridor
import com.example.data.model.Intersection
import com.example.data.model.RiskSeverity
import com.example.data.model.SpeedTransitionZone
import com.example.data.model.WeatherCondition

/**
 * Identifies speed transition zones between high-speed highways, rural settlements,
 * schools/hospitals, bus stops, and curved bridge approaches.
 * Advisory only — never issues unvalidated driving commands or replaces legal speed limits.
 */
object SpeedTransitionEngine {

    fun analyzeTransitions(
        intersections: List<Intersection>,
        corridor: GisRouteCorridor?,
        weather: WeatherCondition
    ): List<SpeedTransitionZone> {
        if (corridor != null && corridor.segments.size >= 2) {
            val zones = mutableListOf<SpeedTransitionZone>()
            val segs = corridor.segments
            for (i in 1 until segs.size) {
                val prev = segs[i - 1]
                val curr = segs[i]
                val isContextShift = (curr.nearbyVillage && !prev.nearbyVillage) ||
                    (curr.nearbySchoolOrHospital && !prev.nearbySchoolOrHospital) ||
                    (curr.nearbyCrossing && !prev.nearbyCrossing) ||
                    (prev.postedSpeedKmh - curr.postedSpeedKmh >= 10) ||
                    (curr.curveSinuosity >= 1.12 && prev.curveSinuosity < 1.12)

                if (!isContextShift && i % 4 != 0) continue

                val fromCtx = when {
                    prev.nearbyVillage -> "Village Segment"
                    prev.curveSinuosity >= 1.12 -> "Curved Highway"
                    else -> "Open ${corridor.highwayCode} Highway"
                }
                val toCtx = when {
                    curr.nearbySchoolOrHospital -> "School / Hospital Zone"
                    curr.nearbyVillage -> "Rural Settlement Approach"
                    curr.nearbyCrossing -> "Bus Stop / Crossing"
                    curr.curveSinuosity >= 1.12 -> "Sharp Highway Curve"
                    else -> "Mixed Rural Taper"
                }
                val deltaSpd = (prev.postedSpeedKmh - curr.postedSpeedKmh).coerceAtLeast(10)
                val risk = (curr.speedRiskIndex * 0.65 + (deltaSpd / 45.0) * 28.0 +
                    (weather.conflictMultiplier - 1.0) * 22.0).coerceIn(22.0, 96.0)
                val sev = when {
                    risk >= 74 -> RiskSeverity.CRITICAL
                    risk >= 56 -> RiskSeverity.HIGH
                    risk >= 38 -> RiskSeverity.MODERATE
                    else -> RiskSeverity.LOW
                }

                zones.add(
                    SpeedTransitionZone(
                        id = "TR-${zones.size + 1}",
                        title = "${curr.roadName.take(22)} Transition",
                        fromContext = fromCtx,
                        toContext = toCtx,
                        fromSpeedKmh = maxOf(prev.postedSpeedKmh, curr.postedSpeedKmh + 10),
                        toAdvisorySpeedKmh = curr.postedSpeedKmh,
                        lat = curr.center.lat,
                        lon = curr.center.lon,
                        relativeRiskIndex = risk,
                        severity = sev,
                        factors = buildList {
                            add("Speed transition delta: ${deltaSpd} km/h step-down")
                            if (curr.nearbySchoolOrHospital) add("Vulnerable user land use (school/hospital in OSM)")
                            if (curr.nearbyVillage) add("Rural settlement ribbon approach")
                            if (curr.curveSinuosity >= 1.12) add("Geometry sinuosity ${"%.2f".format(curr.curveSinuosity)}")
                            if (weather != WeatherCondition.CLEAR) add("Weather modifier: ${weather.label}")
                        },
                        recommendedCategories = curr.recommendedInterventions.take(3),
                        dataLimitations = if (corridor.isFallbackInfra) {
                            "Overpass OSM infrastructure unavailable; transition inferred from route geometry & heuristics."
                        } else {
                            "OSM land-use tags may be incomplete on rural segments; verify physically with a transportation engineer."
                        },
                        provenance = DataProvenance.REAL_OSM_INFRA
                    )
                )
            }
            if (zones.isNotEmpty()) return zones.sortedByDescending { it.relativeRiskIndex }
        }

        // Fallback to active Digital Twin nodes when no GIS corridor loaded yet
        return intersections.mapIndexed { idx, node ->
            val fromSpd = (node.postedSpeedKmh + 20).coerceAtMost(80)
            val risk = (node.baselineRisk * 0.72 + (node.speedStdDevKmh / 24.0) * 20.0 +
                (weather.conflictMultiplier - 1.0) * 18.0).coerceIn(22.0, 96.0)
            val sev = when {
                risk >= 74 -> RiskSeverity.CRITICAL
                risk >= 56 -> RiskSeverity.HIGH
                risk >= 38 -> RiskSeverity.MODERATE
                else -> RiskSeverity.LOW
            }
            SpeedTransitionZone(
                id = "TR-${idx + 1}",
                title = "${node.name} (${node.zoneType})",
                fromContext = "Open NH-44 Highway",
                toContext = node.zoneType,
                fromSpeedKmh = fromSpd,
                toAdvisorySpeedKmh = node.postedSpeedKmh,
                lat = node.lat,
                lon = node.lon,
                relativeRiskIndex = risk,
                severity = sev,
                factors = listOf(
                    "Observed SD: ${"%.1f".format(node.speedStdDevKmh)} km/h",
                    "Pedestrian flow: ${node.pedestrianVolumePerHr}/hr",
                    "Weather: ${weather.label}"
                ),
                recommendedCategories = listOf(
                    "Village gateway optical speed bars",
                    "Retro-reflective speed transition signage",
                    "Radar speed feedback signs"
                ),
                dataLimitations = "Derived from synthetic corridor baseline; load a live OSM corridor from GIS Map for real coordinates.",
                provenance = DataProvenance.AI_ESTIMATED_RISK
            )
        }.sortedByDescending { it.relativeRiskIndex }
    }
}
