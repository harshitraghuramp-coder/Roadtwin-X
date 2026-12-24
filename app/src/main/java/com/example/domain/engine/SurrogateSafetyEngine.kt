package com.example.domain.engine

import com.example.data.model.ConflictEvent
import com.example.data.model.Intersection
import com.example.data.model.RiskSeverity
import com.example.data.model.RoadSegment
import com.example.data.model.WeatherCondition
import kotlin.math.abs
import kotlin.random.Random

data class SurrogateSafetySummary(
    val conflicts: List<ConflictEvent>,
    val avgTtcSec: Double,
    val avgPetSec: Double,
    val avgDracMs2: Double,
    val avgSpeedDiffKmh: Double,
    val criticalCount: Int,
    val highCount: Int,
    val moderateCount: Int,
    val lowCount: Int,
    val byHour: List<Pair<Int, Int>>,
    val byWeather: List<Pair<WeatherCondition, Int>>,
    val byType: List<Pair<String, Int>>,
    val heatmapGrid: Array<FloatArray>
)

/**
 * Computes speed-related surrogate safety metrics (TTC, PET, DRAC, ΔV speed differential)
 * across heterogeneous Indian rural highway traffic without requiring crash records.
 */
object SurrogateSafetyEngine {

    fun computeTtc(gapMeters: Double, closingSpeedMs: Double): Double {
        if (closingSpeedMs <= 0.15) return 9.9
        return (gapMeters / closingSpeedMs).coerceIn(0.2, 9.9)
    }

    fun computePet(leadExitTimeSec: Double, followEntryTimeSec: Double): Double {
        return abs(followEntryTimeSec - leadExitTimeSec).coerceIn(0.15, 8.5)
    }

    fun computeDrac(gapMeters: Double, closingSpeedMs: Double): Double {
        if (gapMeters <= 0.3) return 12.0
        return ((closingSpeedMs * closingSpeedMs) / (2.0 * gapMeters)).coerceIn(0.0, 14.0)
    }

    fun generateConflictAnalysis(
        seed: Long,
        intersections: List<Intersection>,
        segments: List<RoadSegment>,
        weatherFilter: WeatherCondition? = null,
        count: Int = 180
    ): SurrogateSafetySummary {
        val rng = Random(seed + 101)
        val weathers = WeatherCondition.entries
        val conflictTypes = listOf(
            "Speed-Diff Rear-End",
            "Village Crossing VRU",
            "Tractor / Agri Merge",
            "Bus Bay Overtaking"
        )
        val conflicts = ArrayList<ConflictEvent>(count)

        val totalWeight = intersections.sumOf { it.baselineRisk }
        val grid = Array(10) { FloatArray(10) }

        for (i in 0 until count) {
            var pick = rng.nextDouble() * totalWeight
            var selected = intersections.first()
            for (inter in intersections) {
                pick -= inter.baselineRisk
                if (pick <= 0.0) {
                    selected = inter
                    break
                }
            }

            val seg = segments.filter { it.fromId == selected.id || it.toId == selected.id }
                .randomOrNull(rng) ?: segments.first()

            val weather = weatherFilter ?: weathers[
                when (rng.nextInt(100)) {
                    in 0..38 -> 0
                    in 39..54 -> 1
                    in 55..69 -> 2
                    in 70..79 -> 3
                    in 80..89 -> 4
                    else -> 5
                }
            ]

            val hour = when (rng.nextInt(100)) {
                in 0..28 -> rng.nextInt(7, 11) // morning school/agri peak
                in 29..62 -> rng.nextInt(17, 21) // dusk/evening return peak
                in 63..82 -> rng.nextInt(11, 17)
                else -> rng.nextInt(0, 7) // dark highway / fog
            }

            val riskScale = (selected.baselineRisk / 78.0) * weather.conflictMultiplier
            val gapMeters = (rng.nextDouble(6.0, 28.0) / riskScale.coerceAtLeast(0.7)).coerceIn(2.6, 30.0)
            val speedDiffKmh = (14.0 + selected.speedStdDevKmh * rng.nextDouble(0.7, 1.85)).coerceIn(10.0, 62.0)
            val closingSpeedMs = speedDiffKmh / 3.6
            val ttc = computeTtc(gapMeters, closingSpeedMs)
            val pet = computePet(0.0, rng.nextDouble(0.4, 3.8) / riskScale.coerceAtLeast(0.8))
            val drac = computeDrac(gapMeters, closingSpeedMs)

            val severity = when {
                ttc < 1.5 || pet < 1.0 || drac > 4.5 -> RiskSeverity.CRITICAL
                ttc < 2.2 || pet < 1.6 || drac > 3.2 -> RiskSeverity.HIGH
                ttc < 3.2 || pet < 2.4 -> RiskSeverity.MODERATE
                else -> RiskSeverity.LOW
            }

            val type = when {
                selected.zoneType == "Agri Access" && rng.nextDouble() < 0.52 -> "Tractor / Agri Merge"
                selected.zoneType == "Bus Stop" && rng.nextDouble() < 0.48 -> "Bus Bay Overtaking"
                selected.pedestrianVolumePerHr > 650 && rng.nextDouble() < 0.45 -> "Village Crossing VRU"
                else -> conflictTypes[rng.nextInt(conflictTypes.size)]
            }

            val cx = (selected.x + (rng.nextFloat() - 0.5f) * 0.14f).coerceIn(0.04f, 0.96f)
            val cy = (selected.y + (rng.nextFloat() - 0.5f) * 0.14f).coerceIn(0.04f, 0.96f)

            val gx = (cx * 9.99f).toInt().coerceIn(0, 9)
            val gy = (cy * 9.99f).toInt().coerceIn(0, 9)
            val heatWeight = when (severity) {
                RiskSeverity.CRITICAL -> 1.8f
                RiskSeverity.HIGH -> 1.3f
                RiskSeverity.MODERATE -> 0.85f
                RiskSeverity.LOW -> 0.45f
            }
            grid[gy][gx] += heatWeight

            conflicts.add(
                ConflictEvent(
                    id = "SPC-${i + 1}",
                    intersectionId = selected.id,
                    segmentId = seg.id,
                    x = cx,
                    y = cy,
                    ttcSec = ttc,
                    petSec = pet,
                    dracMs2 = drac,
                    speedDiffKmh = speedDiffKmh,
                    conflictType = type,
                    weather = weather,
                    hourOfDay = hour,
                    severity = severity
                )
            )
        }

        val maxCell = grid.flatMap { it.toList() }.maxOrNull()?.coerceAtLeast(1f) ?: 1f
        for (r in 0..9) for (c in 0..9) grid[r][c] = (grid[r][c] / maxCell).coerceIn(0f, 1f)

        val byHour = (0..23 step 2).map { h -> h to conflicts.count { it.hourOfDay in h..(h + 1) } }
        val byWeather = WeatherCondition.entries.map { w -> w to conflicts.count { it.weather == w } }.filter { it.second > 0 }
        val byType = conflictTypes.map { t -> t to conflicts.count { it.conflictType == t } }

        return SurrogateSafetySummary(
            conflicts = conflicts,
            avgTtcSec = conflicts.map { it.ttcSec }.average(),
            avgPetSec = conflicts.map { it.petSec }.average(),
            avgDracMs2 = conflicts.map { it.dracMs2 }.average(),
            avgSpeedDiffKmh = conflicts.map { it.speedDiffKmh }.average(),
            criticalCount = conflicts.count { it.severity == RiskSeverity.CRITICAL },
            highCount = conflicts.count { it.severity == RiskSeverity.HIGH },
            moderateCount = conflicts.count { it.severity == RiskSeverity.MODERATE },
            lowCount = conflicts.count { it.severity == RiskSeverity.LOW },
            byHour = byHour,
            byWeather = byWeather,
            byType = byType,
            heatmapGrid = grid
        )
    }
}
