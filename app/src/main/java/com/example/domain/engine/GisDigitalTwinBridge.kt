package com.example.domain.engine

import com.example.data.model.GisInfraKind
import com.example.data.model.GisRouteCorridor
import com.example.data.model.Intersection
import com.example.data.model.RoadCategory
import com.example.data.model.RoadSegment
import kotlin.math.max
import kotlin.math.min

/**
 * Bridges a real-world OSM/OSRM/Overpass/Open-Meteo corridor directly into the existing
 * RoadTwin-X simulation, causal AI, near-miss, counterfactual, multi-agent, graph,
 * and budget optimization engines.
 */
object GisDigitalTwinBridge {

    data class DigitalTwinNetwork(
        val intersections: List<Intersection>,
        val segments: List<RoadSegment>,
        val corridorLabel: String,
        val highwayCode: String,
        val totalDistanceKm: Double
    )

    fun toDigitalTwinNetwork(corridor: GisRouteCorridor): DigitalTwinNetwork {
        val srcSegs = corridor.segments
        val nodeCount = 5
        val sampledCoords = if (srcSegs.size >= nodeCount) {
            (0 until nodeCount).map { i ->
                val idx = ((i.toDouble() / (nodeCount - 1)) * (srcSegs.size - 1)).toInt()
                srcSegs[idx]
            }
        } else {
            val pts = corridor.polyline
            (0 until nodeCount).mapNotNull { i ->
                srcSegs.getOrNull(i.coerceAtMost(srcSegs.lastIndex))
            }.ifEmpty {
                error("Corridor has no segments")
            }
        }

        // Normalize real lat/lon into [0.12..0.88] canvas space while keeping true lat/lon
        val lats = corridor.polyline.map { it.lat }
        val lons = corridor.polyline.map { it.lon }
        val minLat = lats.minOrNull() ?: corridor.start.lat
        val maxLat = lats.maxOrNull() ?: corridor.end.lat
        val minLon = lons.minOrNull() ?: corridor.start.lon
        val maxLon = lons.maxOrNull() ?: corridor.end.lon
        val spanLat = max(0.01, maxLat - minLat)
        val spanLon = max(0.01, maxLon - minLon)

        fun normX(lon: Double): Float = (0.12 + ((lon - minLon) / spanLon) * 0.76).toFloat().coerceIn(0.08f, 0.92f)
        fun normY(lat: Double): Float = (0.88 - ((lat - minLat) / spanLat) * 0.76).toFloat().coerceIn(0.08f, 0.92f)

        val nodes = sampledCoords.mapIndexed { idx, seg ->
            val zoneType = when {
                seg.nearbySchoolOrHospital -> "School / Hospital Zone"
                seg.nearbyVillage -> "Village Approach"
                seg.nearbyCrossing -> "Bus Stop / Crossing"
                seg.hasBridgeOrJunction -> "Bridge / Rural Junction"
                else -> "Highway Segment"
            }
            val id = "GW-${idx + 1}"
            val nearSchool = corridor.infraFeatures.any {
                it.kind == GisInfraKind.SCHOOL &&
                    GisCorridorAnalyzer.haversineMeters(
                        seg.center,
                        com.example.data.model.GeoCoord(it.lat, it.lon)
                    ) <= 1800.0
            }
            val nearHosp = corridor.infraFeatures.any {
                it.kind == GisInfraKind.HOSPITAL &&
                    GisCorridorAnalyzer.haversineMeters(
                        seg.center,
                        com.example.data.model.GeoCoord(it.lat, it.lon)
                    ) <= 1800.0
            }
            val weather = corridor.weather?.mappedWeather
            val lightScore = when (weather) {
                com.example.data.model.WeatherCondition.FOG -> 0.42
                com.example.data.model.WeatherCondition.HEAVY_RAIN -> 0.46
                else -> if (seg.nearbyVillage) 0.56 else 0.62
            }
            val crossScore = if (seg.nearbyCrossing) 0.60 else 0.34
            val drainScore = when (weather) {
                com.example.data.model.WeatherCondition.HEAVY_RAIN -> 0.42
                com.example.data.model.WeatherCondition.RAIN -> 0.54
                else -> 0.66
            }
            val sd = (11.5 + (seg.curveSinuosity - 1.0) * 18.0 + (if (seg.nearbyVillage) 4.5 else 0.0) +
                (if (seg.nearbySchoolOrHospital) 3.2 else 0.0)).coerceIn(9.0, 26.0)
            val obsSpeed = (seg.postedSpeedKmh * (0.94 + if (seg.nearbyVillage) 0.14 else 0.03))
                .coerceIn(30.0, 96.0)

            Intersection(
                id = id,
                name = seg.roadName.take(28),
                district = corridor.highwayCode,
                state = "India (Live OSM)",
                zoneType = zoneType,
                lat = seg.center.lat,
                lon = seg.center.lon,
                x = normX(seg.center.lon),
                y = normY(seg.center.lat),
                signalCycleSec = 90 + (idx % 3) * 15,
                greenPhaseNS = 48,
                greenPhaseEW = 34,
                postedSpeedKmh = seg.postedSpeedKmh,
                avgObservedSpeedKmh = obsSpeed,
                speedStdDevKmh = sd,
                crossingQuality = crossScore,
                lightingScore = lightScore,
                drainageScore = drainScore,
                pedestrianVolumePerHr = if (seg.nearbyVillage || seg.nearbySchoolOrHospital) 560 + idx * 45 else 180 + idx * 30,
                vehicleVolumePerHr = if (corridor.highwayCode.startsWith("NH")) 1450 + idx * 70 else 920 + idx * 50,
                nearSchool = nearSchool,
                nearHospital = nearHosp,
                baselineRisk = seg.relativeRiskScore.coerceIn(22.0, 95.0),
                infrastructureDeficiencies = seg.deficiencies.ifEmpty {
                    listOf("OSM attribute verification pending (field audit advised)")
                }
            )
        }

        // Build bidirectional + shortcut network segments (up to 20) from the real corridor slices
        val segments = mutableListOf<RoadSegment>()
        var segCounter = 1
        for (i in 0 until nodes.lastIndex) {
            val a = nodes[i]
            val b = nodes[i + 1]
            val src = srcSegs.getOrNull(((i.toDouble() / 4.0) * (srcSegs.size - 1)).toInt())
                ?: srcSegs.first()
            val realLenM = (corridor.totalDistanceKm * 1000.0 / 4.0).coerceAtLeast(450.0)
            val cat = when {
                src.nearbyVillage -> RoadCategory.COLLECTOR
                corridor.highwayCode.startsWith("SH") -> RoadCategory.COLLECTOR
                else -> RoadCategory.ARTERIAL
            }
            listOf(a to b, b to a).forEachIndexed { dir, (from, to) ->
                val sd = from.speedStdDevKmh + dir * 0.8
                segments.add(
                    RoadSegment(
                        id = "GS-${segCounter.toString().padStart(2, '0')}",
                        name = "${from.name.take(12)} → ${to.name.take(12)}",
                        fromId = from.id,
                        toId = to.id,
                        category = cat,
                        lengthMeters = realLenM,
                        lanes = if (corridor.highwayCode.startsWith("NH")) 4 else 2,
                        speedLimitKmh = src.postedSpeedKmh,
                        avgSpeedKmh = from.avgObservedSpeedKmh,
                        speedStdDevKmh = sd,
                        surfaceQuality = if (src.curveSinuosity > 1.15) 0.56 else 0.70,
                        lightingScore = from.lightingScore,
                        drainageScore = from.drainageScore,
                        pedestrianExposure = if (src.nearbyVillage || src.nearbySchoolOrHospital) 0.78 else 0.42,
                        baseTrafficFlow = from.vehicleVolumePerHr,
                        hasFootpath = src.nearbyCrossing,
                        hasCycleLane = false,
                        riskScore = src.relativeRiskScore.coerceIn(22.0, 96.0),
                        deficienciesCount = min(4, max(1, src.deficiencies.size))
                    )
                )
                segCounter++
            }
        }
        // Add 2 cross-corridor analytical connectivity links so GraphRiskEngine has rich topology
        for (pair in listOf(0 to 2, 1 to 3, 2 to 4)) {
            val a = nodes[pair.first]
            val b = nodes[pair.second]
            val lenM = GisCorridorAnalyzer.haversineMeters(
                com.example.data.model.GeoCoord(a.lat, a.lon),
                com.example.data.model.GeoCoord(b.lat, b.lon)
            ).coerceAtLeast(800.0)
            segments.add(
                RoadSegment(
                    id = "GS-${segCounter.toString().padStart(2, '0')}",
                    name = "${corridor.highwayCode} Link ${a.id}-${b.id}",
                    fromId = a.id,
                    toId = b.id,
                    category = RoadCategory.ARTERIAL,
                    lengthMeters = lenM,
                    lanes = if (corridor.highwayCode.startsWith("NH")) 4 else 2,
                    speedLimitKmh = a.postedSpeedKmh,
                    avgSpeedKmh = (a.avgObservedSpeedKmh + b.avgObservedSpeedKmh) / 2.0,
                    speedStdDevKmh = (a.speedStdDevKmh + b.speedStdDevKmh) / 2.0,
                    surfaceQuality = 0.64,
                    lightingScore = (a.lightingScore + b.lightingScore) / 2.0,
                    drainageScore = (a.drainageScore + b.drainageScore) / 2.0,
                    pedestrianExposure = 0.50,
                    baseTrafficFlow = (a.vehicleVolumePerHr + b.vehicleVolumePerHr) / 2,
                    hasFootpath = false,
                    hasCycleLane = false,
                    riskScore = ((a.baselineRisk + b.baselineRisk) / 2.0).coerceIn(24.0, 94.0),
                    deficienciesCount = 2
                )
            )
            segCounter++
        }

        return DigitalTwinNetwork(
            intersections = nodes,
            segments = segments,
            corridorLabel = corridor.corridorTitle,
            highwayCode = corridor.highwayCode,
            totalDistanceKm = corridor.totalDistanceKm
        )
    }
}
