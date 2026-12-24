package com.example.domain.engine

import com.example.data.model.DataProvenance
import com.example.data.model.GeoCoord
import com.example.data.model.GisInfraFeature
import com.example.data.model.GisInfraKind
import com.example.data.model.GisRoadSegment
import com.example.data.model.GisRouteCorridor
import com.example.data.model.GisWeatherObservation
import com.example.data.model.IndianHighwayPresets
import com.example.data.model.RiskSeverity
import com.example.data.model.WeatherCondition
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure deterministic geospatial analyzer converting real OSRM polylines, Overpass OSM
 * infrastructure features, and Open-Meteo live weather into segmented road safety intelligence.
 * Explicitly separates verified geometry/infrastructure from model-estimated risk indices.
 */
object GisCorridorAnalyzer {

    fun haversineMeters(a: GeoCoord, b: GeoCoord): Double {
        val r = 6_371_000.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLon = Math.toRadians(b.lon - a.lon)
        val s1 = sin(dLat / 2.0)
        val s2 = sin(dLon / 2.0)
        val h = s1 * s1 + cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * s2 * s2
        return 2.0 * r * asin(min(1.0, sqrt(h)))
    }

    fun polylineLengthMeters(coords: List<GeoCoord>): Double {
        if (coords.size < 2) return 0.0
        var sum = 0.0
        for (i in 0 until coords.lastIndex) {
            sum += haversineMeters(coords[i], coords[i + 1])
        }
        return sum
    }

    /**
     * Fallback straight interpolated geodesic line ONLY used when OSRM is temporarily unreachable,
     * and explicitly tagged with `isFallbackGeometry = true`.
     */
    fun buildGeodesicFallback(start: GeoCoord, end: GeoCoord, steps: Int = 24): List<GeoCoord> {
        return (0..steps).map { i ->
            val t = i.toDouble() / steps.toDouble()
            GeoCoord(
                lat = start.lat + (end.lat - start.lat) * t,
                lon = start.lon + (end.lon - start.lon) * t
            )
        }
    }

    fun buildCorridorAnalysis(
        highwayCode: String,
        startName: String,
        endName: String,
        start: GeoCoord,
        end: GeoCoord,
        polyline: List<GeoCoord>,
        totalDistanceMeters: Double,
        durationSeconds: Double,
        stepRoadNames: List<String>,
        infraFeatures: List<GisInfraFeature>,
        weather: GisWeatherObservation?,
        routeSource: String,
        infraSource: String,
        isFallbackGeometry: Boolean,
        isFallbackInfra: Boolean,
        defaultPostedKmh: Int = 80,
        alternativeRoutes: List<com.example.data.model.GisAlternativeRoute> = emptyList(),
        selectedRouteIndex: Int = 0
    ): GisRouteCorridor {
        val safePoly = if (polyline.size >= 2) polyline else buildGeodesicFallback(start, end)
        val computedDistM = if (totalDistanceMeters > 10.0) totalDistanceMeters else polylineLengthMeters(safePoly)
        val distKm = computedDistM / 1000.0
        val durMin = if (durationSeconds > 1.0) durationSeconds / 60.0 else (distKm / 55.0 * 60.0)

        // Segment into 10..20 real analytical slices along the true polyline
        val targetSegments = (distKm / 2.2).toInt().coerceIn(8, 20)
        val slices = splitPolyline(safePoly, targetSegments)

        // Keep infra features reasonably close to the corridor (within 1.5 km) so map stays readable
        val nearbyAll = infraFeatures.filter { feat ->
            val fc = GeoCoord(feat.lat, feat.lon)
            safePoly.steppedMinDistance(fc) <= 1500.0
        }.take(140)

        val curveMarkers = mutableListOf<GisInfraFeature>()
        val weatherMult = weather?.mappedWeather?.conflictMultiplier ?: 1.0
        val weatherLabel = weather?.conditionLabel ?: "No live weather"

        val segments = slices.mapIndexed { idx, coords ->
            val segLenM = polylineLengthMeters(coords).coerceAtLeast(50.0)
            val center = coords[coords.size / 2]
            val chordM = haversineMeters(coords.first(), coords.last()).coerceAtLeast(1.0)
            val sinuosity = (segLenM / chordM).coerceIn(1.0, 2.5)

            if (sinuosity >= 1.12 && curveMarkers.size < 16) {
                curveMarkers.add(
                    GisInfraFeature(
                        id = "CURVE-${idx + 1}",
                        kind = GisInfraKind.CURVE,
                        name = "Curved Segment ${idx + 1} (S=${"%.2f".format(sinuosity)})",
                        lat = center.lat,
                        lon = center.lon,
                        tagsSummary = "Geometry-derived curvature (sinuosity ${"%.2f".format(sinuosity)})",
                        provenance = DataProvenance.REAL_OSM_INFRA
                    )
                )
            }

            val near = nearbyAll.filter {
                haversineMeters(center, GeoCoord(it.lat, it.lon)) <= max(900.0, segLenM * 0.72)
            }
            val hasSchoolOrHosp = near.any { it.kind == GisInfraKind.SCHOOL || it.kind == GisInfraKind.HOSPITAL }
            val hasVillage = near.any { it.kind == GisInfraKind.VILLAGE }
            val hasCrossing = near.any { it.kind == GisInfraKind.CROSSING || it.kind == GisInfraKind.BUS_STOP }
            val hasBridgeOrJunc = near.any { it.kind == GisInfraKind.BRIDGE || it.kind == GisInfraKind.JUNCTION }
            val speedSignLimit = near.firstOrNull { it.kind == GisInfraKind.SPEED_SIGN }
                ?.name?.let { Regex("\\d+").find(it)?.value?.toIntOrNull() }

            val postedKmh = speedSignLimit ?: when {
                hasSchoolOrHosp -> min(defaultPostedKmh, 40)
                hasVillage -> min(defaultPostedKmh, 50)
                highwayCode.startsWith("SH") -> min(defaultPostedKmh, 60)
                else -> defaultPostedKmh
            }
            val hwClass = when {
                highwayCode.startsWith("NH") -> "National Highway ($highwayCode)"
                highwayCode.startsWith("SH") -> "State Highway ($highwayCode)"
                else -> "Rural Corridor"
            }

            val roadName = stepRoadNames.getOrNull(
                ((idx.toDouble() / targetSegments) * stepRoadNames.size).toInt()
                    .coerceIn(0, (stepRoadNames.size - 1).coerceAtLeast(0))
            ) ?: "$highwayCode Seg-${idx + 1}"

            // Compute transparent, model-estimated relative risk score (0..100)
            val baseRisk = 28.0
            val speedRiskTerm = ((postedKmh - 35).coerceAtLeast(0) / 50.0) * 20.0
            val curveTerm = ((sinuosity - 1.0) / 0.35).coerceIn(0.0, 1.0) * 24.0
            val vruTerm = (if (hasSchoolOrHosp) 16.0 else 0.0) +
                (if (hasVillage) 11.0 else 0.0) +
                (if (hasCrossing) 9.0 else 0.0)
            val structTerm = if (hasBridgeOrJunc) 7.5 else 0.0
            val wxTerm = ((weatherMult - 1.0) * 26.0).coerceIn(0.0, 18.0)

            val rawRisk = (baseRisk + speedRiskTerm + curveTerm + vruTerm + structTerm + wxTerm).coerceIn(22.0, 96.0)
            val speedRiskIdx = (speedRiskTerm * 1.45 + curveTerm * 1.15 + wxTerm * 1.1 +
                (if (hasVillage || hasSchoolOrHosp) 18.0 else 6.0)).coerceIn(20.0, 97.0)

            val severity = when {
                rawRisk >= 74 -> RiskSeverity.CRITICAL
                rawRisk >= 56 -> RiskSeverity.HIGH
                rawRisk >= 38 -> RiskSeverity.MODERATE
                else -> RiskSeverity.LOW
            }

            val factors = buildList {
                if (sinuosity >= 1.10) add("Curved road geometry (sinuosity ${"%.2f".format(sinuosity)})")
                if (hasSchoolOrHosp) add("Adjacent school/hospital vulnerable-user zone")
                if (hasVillage) add("Village / settlement ribbon approach")
                if (hasCrossing) add("Bus stop / pedestrian crossing conflict zone")
                if (hasBridgeOrJunc) add("Bridge taper / junction merge zone")
                if (weatherMult > 1.05) add("Current weather risk factor: $weatherLabel")
                if (postedKmh >= 70 && (hasVillage || hasCrossing)) add("High posted speed near mixed rural access")
                if (isEmpty()) add("Standard highway cruising exposure (mixed rural traffic)")
            }

            val defs = buildList {
                if (hasVillage && !hasCrossing) add("No tagged pedestrian crossing near settlement")
                if (sinuosity >= 1.12) add("Verify curve chevrons & advance speed warning signs")
                if (hasSchoolOrHosp && speedSignLimit == null) add("Missing mapped school-zone speed limit tag in OSM")
                if (hasBridgeOrJunc) add("Inspect approach shoulder width & night reflectors")
                if (isFallbackInfra) add("Overpass infra query unavailable — manual field audit needed")
            }

            val recs = buildList {
                if (hasVillage) add("Village gateway optical speed bars & transition signage")
                if (hasSchoolOrHosp || hasCrossing) add("Raised zebra platform with amber flashing beacons")
                if (sinuosity >= 1.10) add("Radar speed feedback display & curve chevrons")
                if (hasBridgeOrJunc) add("Solar LED approach lighting & bridge hazard markers")
                if (weather?.mappedWeather == WeatherCondition.FOG || weather?.mappedWeather == WeatherCondition.HEAVY_RAIN) {
                    add("Fog delineators / wet-friction anti-skid review")
                }
                if (isEmpty()) add("High-visibility posted speed signage & routine maintenance")
            }

            val uncertainty = (5.5 + (if (isFallbackGeometry) 10.0 else 0.0) +
                (if (isFallbackInfra) 8.0 else 0.0) +
                (if (weather == null) 4.0 else 0.0)).coerceAtMost(28.0)

            GisRoadSegment(
                id = "GIS-${idx + 1}",
                index = idx,
                roadName = roadName,
                highwayClass = hwClass,
                coordinates = coords,
                center = center,
                lengthMeters = segLenM,
                postedSpeedKmh = postedKmh,
                surface = if (highwayCode.startsWith("NH")) "Asphalt (OSM NH)" else "Mixed Rural Surface",
                curveSinuosity = sinuosity,
                nearbyInfraCount = near.size,
                nearbySchoolOrHospital = hasSchoolOrHosp,
                nearbyVillage = hasVillage,
                nearbyCrossing = hasCrossing,
                hasBridgeOrJunction = hasBridgeOrJunc,
                relativeRiskScore = rawRisk,
                speedRiskIndex = speedRiskIdx,
                severity = severity,
                contributingFactors = factors,
                deficiencies = defs,
                recommendedInterventions = recs,
                uncertaintyPct = uncertainty,
                geometrySource = routeSource,
                riskProvenance = DataProvenance.AI_ESTIMATED_RISK,
                documentedSpeedLimitKmh = speedSignLimit
            )
        }

        // Relevant published MoRTH / state aggregate references near corridor
        val refs = IndianHighwayPresets.referenceHotspots.filter { ref ->
            ref.highwayRef.equals(highwayCode, ignoreCase = true) ||
                safePoly.steppedMinDistance(GeoCoord(ref.lat, ref.lon)) <= 45_000.0
        }

        return GisRouteCorridor(
            id = "CORR-${highwayCode.replace(" ", "")}-${System.currentTimeMillis() % 10000}",
            highwayCode = highwayCode,
            corridorTitle = "$startName → $endName",
            startName = startName,
            endName = endName,
            start = start,
            end = end,
            polyline = safePoly,
            totalDistanceKm = distKm,
            estimatedDurationMin = durMin,
            segments = segments,
            infraFeatures = nearbyAll + curveMarkers,
            referenceHotspots = refs,
            weather = weather,
            routeSource = routeSource,
            infraSource = infraSource,
            generatedAtMs = System.currentTimeMillis(),
            isFallbackGeometry = isFallbackGeometry,
            isFallbackInfra = isFallbackInfra,
            alternativeRoutes = alternativeRoutes,
            selectedRouteIndex = selectedRouteIndex
        )
    }

    /**
     * Splits a polyline into [count] contiguous sub-polylines preserving all real road vertices.
     */
    fun splitPolyline(polyline: List<GeoCoord>, count: Int): List<List<GeoCoord>> {
        if (polyline.size < 2 || count <= 1) return listOf(polyline)
        val total = polylineLengthMeters(polyline).coerceAtLeast(1.0)
        val segTarget = total / count
        val out = mutableListOf<List<GeoCoord>>()
        var current = mutableListOf(polyline.first())
        var acc = 0.0
        var targetIdx = 1

        for (i in 0 until polyline.lastIndex) {
            val a = polyline[i]
            val b = polyline[i + 1]
            val step = haversineMeters(a, b)
            current.add(b)
            acc += step
            while (targetIdx < count && acc >= segTarget * targetIdx && i < polyline.lastIndex - 1) {
                out.add(current.toList())
                current = mutableListOf(b)
                targetIdx++
            }
        }
        if (current.size >= 2) out.add(current.toList())
        return out.ifEmpty { listOf(polyline) }
    }

    private fun List<GeoCoord>.steppedMinDistance(point: GeoCoord): Double {
        if (isEmpty()) return Double.MAX_VALUE
        val stride = max(1, size / 60)
        var best = Double.MAX_VALUE
        var i = 0
        while (i < size) {
            best = min(best, haversineMeters(this[i], point))
            i += stride
        }
        best = min(best, haversineMeters(last(), point))
        return best
    }
}
