package com.example.domain.engine

import com.example.data.model.Intersection
import com.example.data.model.RestCoverageReport
import com.example.data.model.RestFacility

/**
 * Evaluates highway rest areas, truck lay-bys, fuel stations, food plazas, and public toilets
 * for corridor coverage and spacing gaps. Strictly infrastructure planning (no driver fatigue diagnosis).
 */
object RestFacilitiesEngine {

    fun analyze(corridorLengthKm: Double, intersections: List<Intersection>): RestCoverageReport {
        val len = corridorLengthKm.coerceAtLeast(8.0)
        val anchorLat = intersections.firstOrNull()?.lat ?: 17.13
        val anchorLon = intersections.firstOrNull()?.lon ?: 78.28

        val facilities = listOf(
            RestFacility("RF-01", "Highway Wayside Amenity (Ref)", "Rest Area", (len * 0.14), anchorLat + 0.01, anchorLon + 0.01, hasParking = true, hasToilets = true, hasWaterFood = true, hasFuel = false, hasLighting = true, sourceLabel = "Reference Planning Dataset"),
            RestFacility("RF-02", "Kothur Fuel & Washroom Stop (Ref)", "Fuel Station", (len * 0.36), anchorLat - 0.03, anchorLon - 0.02, hasParking = true, hasToilets = true, hasWaterFood = false, hasFuel = true, hasLighting = true, sourceLabel = "Reference Planning Dataset"),
            RestFacility("RF-03", "Mid-Corridor Truck Lay-By (Ref)", "Truck Parking", (len * 0.78), anchorLat - 0.11, anchorLon - 0.08, hasParking = true, hasToilets = false, hasWaterFood = true, hasFuel = false, hasLighting = false, sourceLabel = "Reference Planning Dataset")
        ).sortedBy { it.kmMarker }

        val markers = listOf(0.0) + facilities.map { it.kmMarker } + listOf(len)
        val gaps = markers.zipWithNext { a, b -> (b - a).coerceAtLeast(0.0) }
        val maxGap = gaps.maxOrNull() ?: len
        val avgGap = if (gaps.isNotEmpty()) gaps.average() else len

        val gapZones = buildList {
            for (i in 0 until markers.lastIndex) {
                val g = markers[i + 1] - markers[i]
                if (g >= 6.5) {
                    add("KM ${"%.1f".format(markers[i])} – ${"%.1f".format(markers[i + 1])} (${"%.1f".format(g)} km without full wayside stop)")
                }
            }
        }

        val recs = buildList {
            if (gapZones.isNotEmpty()) {
                add("Add lit truck lay-by with drinking water & toilets inside the largest unserved spacing gap.")
            }
            if (facilities.any { !it.hasLighting }) {
                add("Upgrade solar LED dusk-to-dawn lighting at existing lay-bys to deter unsafe shoulder parking.")
            }
            if (facilities.any { !it.hasToilets }) {
                add("Co-locate accessible public toilets and shaded seating with truck parking zones.")
            }
            add("Coordinate wayside amenity spacing with state PWD / NHAI corridor master plan.")
        }

        return RestCoverageReport(
            corridorLengthKm = len,
            facilities = facilities,
            maxGapKm = maxGap,
            avgGapKm = avgGap,
            gapZones = gapZones,
            planningRecommendations = recs
        )
    }
}
