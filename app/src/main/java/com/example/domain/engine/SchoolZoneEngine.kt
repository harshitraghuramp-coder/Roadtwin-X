package com.example.domain.engine

import com.example.data.model.Intersection
import com.example.data.model.RiskSeverity
import com.example.data.model.SchoolZoneAssessment

/**
 * Generates facility-level infrastructure safety scorecards for schools near rural highways.
 * Explicitly avoids collecting or displaying any student personal identities or tracking data.
 */
object SchoolZoneEngine {

    fun assess(intersections: List<Intersection>): List<SchoolZoneAssessment> {
        val schoolNodes = intersections.filter { it.nearSchool || it.zoneType.contains("Village", true) || it.zoneType.contains("Market", true) }
        val targets = if (schoolNodes.isNotEmpty()) schoolNodes else intersections.take(3)
        return targets.mapIndexed { idx, node ->
            val crossing = (node.crossingQuality * 100).toInt().coerceIn(15, 96)
            val footpath = ((node.crossingQuality * 0.65 + node.drainageScore * 0.35) * 95).toInt().coerceIn(15, 95)
            val lighting = (node.lightingScore * 100).toInt().coerceIn(15, 96)
            val access = ((node.crossingQuality * 0.5 + node.lightingScore * 0.3 + (1.0 - (node.avgObservedSpeedKmh / 110.0)).coerceIn(0.0, 1.0) * 0.2) * 100).toInt().coerceIn(18, 95)
            val composite = ((crossing + footpath + lighting + access) / 4.0).toInt()
            val sev = when {
                composite < 45 -> RiskSeverity.CRITICAL
                composite < 60 -> RiskSeverity.HIGH
                composite < 75 -> RiskSeverity.MODERATE
                else -> RiskSeverity.LOW
            }
            val defs = buildList {
                if (crossing < 55) add("Faded or missing raised pedestrian zebra crossing")
                if (footpath < 55) add("Discontinuous paved shoulder / footpath separation")
                if (lighting < 55) add("Insufficient dusk/dawn illumination near school gate")
                if (node.avgObservedSpeedKmh > node.postedSpeedKmh) add("Observed mean speed exceeds posted zone speed")
                if (isEmpty()) add("Minor signage refresh & sightline trimming advised")
            }
            val props = buildList {
                if (crossing < 65) add("Raised tabletop crossing + amber solar flashing beacons")
                if (footpath < 65) add("Continuous tactile footpath with protective guardrails")
                if (lighting < 65) add("Solar LED pole illumination across crossing apron")
                add("Standard school-zone speed transition signage (verify w/ state PWD)")
            }
            val cost = (2.2 + defs.size * 0.85).coerceAtMost(8.5)
            val label = if (node.nearSchool) "${node.name} School Zone" else "${node.name} Nearby Institution (Ref)"
            SchoolZoneAssessment(
                id = "SCH-${idx + 1}",
                schoolName = label,
                corridorNode = node.name,
                distanceFromHighwayM = 35 + (idx * 28),
                crossingScore = crossing,
                footpathScore = footpath,
                lightingScore = lighting,
                accessibilityScore = access,
                compositeScore = composite,
                severity = sev,
                deficiencies = defs,
                proposedUpgrades = props,
                illustrativeCostLakhs = cost
            )
        }.sortedBy { it.compositeScore }
    }
}
