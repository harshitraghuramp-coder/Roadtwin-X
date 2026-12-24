package com.example.domain.engine

import com.example.data.model.GeoCoord
import com.example.data.model.GisRouteCorridor
import com.example.data.model.GoldenHourFacility
import com.example.data.model.GoldenHourReport
import com.example.data.model.GoldenHourSegmentGap
import com.example.data.model.Intersection
import com.example.data.model.RiskSeverity

/**
 * Computes illustrative rural highway emergency healthcare ("Golden Hour") coverage
 * and estimated travel-time gaps using OpenStreetMap facilities when available or
 * representative synthetic reference facilities otherwise.
 * Estimates are NOT actual ambulance dispatch or response times.
 */
object GoldenHourEngine {

    fun analyze(
        corridorLabel: String,
        intersections: List<Intersection>,
        corridor: GisRouteCorridor?
    ): GoldenHourReport {
        val osmFacilities = corridor?.infraFeatures
            ?.filter { f ->
                val k = f.kind.label
                k.contains("hospital", true) || k.contains("clinic", true) || k.contains("health", true) || f.tagsSummary.contains("hospital", true)
            }
            ?.mapIndexed { idx, f ->
                val fCoord = GeoCoord(f.lat, f.lon)
                GoldenHourFacility(
                    id = "GH-OSM-${idx + 1}",
                    name = f.name.ifBlank { "Medical Facility ${idx + 1}" },
                    facilityType = if (f.kind.label.contains("hospital", true) || f.tagsSummary.contains("hospital", true)) "Hospital" else "PHC / Clinic",
                    lat = f.lat,
                    lon = f.lon,
                    nearestSegmentName = corridor.segments.minByOrNull { seg ->
                        GisCorridorAnalyzer.haversineMeters(fCoord, seg.center)
                    }?.roadName ?: corridorLabel,
                    distanceKm = 0.0,
                    estimatedTravelMin = 0,
                    hasEmergencyCare = f.kind.label.contains("hospital", true) || f.tagsSummary.contains("hospital", true),
                    sourceLabel = "OpenStreetMap / Overpass"
                )
            }.orEmpty()

        val baseFacilities = if (osmFacilities.size >= 2) {
            osmFacilities
        } else {
            val anchorLat = intersections.firstOrNull()?.lat ?: 17.13
            val anchorLon = intersections.firstOrNull()?.lon ?: 78.28
            listOf(
                GoldenHourFacility("GH-01", "Shadnagar Area Hospital (Ref)", "District Hospital", anchorLat - 0.04, anchorLon - 0.03, "Shadnagar Zone", 0.0, 0, true, "Synthetic Reference"),
                GoldenHourFacility("GH-02", "Kothur Primary Health Centre (Ref)", "PHC", anchorLat + 0.02, anchorLon + 0.01, "Kothur Approach", 0.0, 0, false, "Synthetic Reference"),
                GoldenHourFacility("GH-03", "Balanagar Trauma Aid Post (Ref)", "Trauma Care", anchorLat - 0.14, anchorLon - 0.09, "Balanagar Stretch", 0.0, 0, true, "Synthetic Reference"),
                GoldenHourFacility("GH-04", "NH-44 Ambulance Standby Point (Ref)", "Ambulance Base", anchorLat - 0.07, anchorLon - 0.05, "Rural Midpoint", 0.0, 0, true, "Synthetic Reference")
            )
        }

        // Heuristic rural road distance & travel time (assumed 38 km/h average rural emergency transit w/ 1.28x road winding factor)
        val gaps = intersections.map { node ->
            val nodeCoord = GeoCoord(node.lat, node.lon)
            val nearest = baseFacilities.minByOrNull {
                GisCorridorAnalyzer.haversineMeters(nodeCoord, GeoCoord(it.lat, it.lon))
            } ?: baseFacilities.first()
            val straightKm = GisCorridorAnalyzer.haversineMeters(nodeCoord, GeoCoord(nearest.lat, nearest.lon)) / 1000.0
            val roadKm = (straightKm * 1.28).coerceAtLeast(0.8)
            val estMin = ((roadKm / 38.0) * 60.0 + 4.0).toInt().coerceIn(5, 95)
            val sev = when {
                estMin > 60 -> RiskSeverity.CRITICAL
                estMin > 40 -> RiskSeverity.HIGH
                estMin > 25 -> RiskSeverity.MODERATE
                else -> RiskSeverity.LOW
            }
            val rec = when {
                estMin > 60 -> "High Golden Hour gap (>60 min est.): evaluate ambulance standby bay and trauma referral signage."
                estMin > 40 -> "Moderate-high gap: prioritize speed calming and clear emergency access shoulders."
                else -> "Within nominal 40 min estimated travel window (subject to live traffic verification)."
            }
            GoldenHourSegmentGap(
                segmentId = node.id,
                segmentName = node.name,
                nearestFacilityName = nearest.name,
                estimatedMin = estMin,
                withinGoldenHour = estMin <= 60,
                severity = sev,
                recommendation = rec
            )
        }

        val enrichedFacilities = baseFacilities.map { fac ->
            val nearNode = intersections.minByOrNull {
                GisCorridorAnalyzer.haversineMeters(GeoCoord(fac.lat, fac.lon), GeoCoord(it.lat, it.lon))
            }
            val roadKm = if (nearNode != null) {
                (GisCorridorAnalyzer.haversineMeters(GeoCoord(fac.lat, fac.lon), GeoCoord(nearNode.lat, nearNode.lon)) / 1000.0 * 1.28).coerceAtLeast(0.6)
            } else 3.2
            val min = ((roadKm / 38.0) * 60.0 + 4.0).toInt().coerceIn(5, 90)
            fac.copy(
                nearestSegmentName = nearNode?.name ?: fac.nearestSegmentName,
                distanceKm = roadKm,
                estimatedTravelMin = min
            )
        }

        val avgMin = if (gaps.isNotEmpty()) gaps.map { it.estimatedMin }.average() else 0.0
        val maxMin = gaps.maxOfOrNull { it.estimatedMin } ?: 0
        val within30 = if (gaps.isNotEmpty()) gaps.count { it.estimatedMin <= 30 } * 100.0 / gaps.size else 0.0
        val within60 = if (gaps.isNotEmpty()) gaps.count { it.estimatedMin <= 60 } * 100.0 / gaps.size else 0.0

        return GoldenHourReport(
            corridorLabel = corridorLabel,
            facilities = enrichedFacilities,
            segmentGaps = gaps.sortedByDescending { it.estimatedMin },
            avgEstimatedMinutes = avgMin,
            maxEstimatedMinutes = maxMin,
            pctWithin30Min = within30,
            pctWithin60Min = within60,
            disclaimer = "Estimated road-travel times use a heuristic 38 km/h rural transit speed + 1.28x winding factor. Not actual ambulance dispatch or real-time emergency response times."
        )
    }
}
