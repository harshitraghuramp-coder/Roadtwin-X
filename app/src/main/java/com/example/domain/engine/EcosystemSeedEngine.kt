package com.example.domain.engine

import com.example.data.local.AdvisoryBoardEntity
import com.example.data.local.AnimalCrossingReportEntity
import com.example.data.local.AppNotificationEntity
import com.example.data.local.GovernmentProjectEntity
import com.example.data.local.InfraPassportEntity
import com.example.data.local.SavedTripEntity
import com.example.data.model.AdvisoryBoardStatus
import com.example.data.model.AdvisoryBoardType
import com.example.data.model.AnimalCrossingCluster
import com.example.data.model.GeoCoord
import com.example.data.model.Intersection
import com.example.data.model.ProjectStatus
import com.example.data.model.RiskSeverity
import com.example.data.model.RoadSegment

/**
 * Seeds realistic, clearly labeled synthetic/reference ecosystem records and clusters
 * animal crossing observations across the corridor.
 */
object EcosystemSeedEngine {

    fun defaultBoards(intersections: List<Intersection>): List<AdvisoryBoardEntity> {
        val n1 = intersections.getOrNull(0)
        val n2 = intersections.getOrNull(1) ?: n1
        val n3 = intersections.getOrNull(2) ?: n1
        return listOf(
            AdvisoryBoardEntity(
                id = "VMS-01",
                name = "Kothur Village Approach Board",
                corridorSegment = n1?.name ?: "Kothur Approach",
                lat = n1?.lat ?: 17.15,
                lon = n1?.lon ?: 78.29,
                boardType = AdvisoryBoardType.SPEED_ADVISORY.label,
                languageCode = "te",
                message = "VILLAGE & SCHOOL ZONE AHEAD — Slow down safely / గ్రామ పాఠశాల ప్రాంతం",
                scheduleLabel = "Daily 07:00–20:00 (Virtual)",
                status = AdvisoryBoardStatus.ACTIVE.label
            ),
            AdvisoryBoardEntity(
                id = "VMS-02",
                name = "Shadnagar Junction Weather Board",
                corridorSegment = n2?.name ?: "Shadnagar Junction",
                lat = n2?.lat ?: 17.07,
                lon = n2?.lon ?: 78.21,
                boardType = AdvisoryBoardType.WEATHER.label,
                languageCode = "en",
                message = "MONSOON ADVISORY: Reduced visibility & wet surface — increase headway",
                scheduleLabel = "Triggered on rain > 2 mm/h (Virtual)",
                status = AdvisoryBoardStatus.SCHEDULED.label
            ),
            AdvisoryBoardEntity(
                id = "VMS-03",
                name = "Balanagar Culvert Maintenance Board",
                corridorSegment = n3?.name ?: "Balanagar Stretch",
                lat = n3?.lat ?: 16.95,
                lon = n3?.lon ?: 78.16,
                boardType = AdvisoryBoardType.MAINTENANCE.label,
                languageCode = "hi",
                message = "SHOULDER REPAIR WORK / आगे सड़क मरम्मत कार्य — बायाँ किनारा सीमित",
                scheduleLabel = "09:00–17:00 (Virtual)",
                status = AdvisoryBoardStatus.DRAFT.label
            )
        )
    }

    fun defaultAnimalReports(intersections: List<Intersection>): List<AnimalCrossingReportEntity> {
        val baseLat = intersections.firstOrNull()?.lat ?: 17.13
        val baseLon = intersections.firstOrNull()?.lon ?: 78.28
        return listOf(
            AnimalCrossingReportEntity("WL-01", "Cattle / Livestock", RiskSeverity.HIGH.label, true, "Dusk & dawn grazing movement", baseLat + 0.015, baseLon + 0.010, "Verified PWD observation: cattle crossing unpaved agricultural cut.", null),
            AnimalCrossingReportEntity("WL-02", "Cattle / Livestock", RiskSeverity.MODERATE.label, false, "Evening return hours", baseLat + 0.017, baseLon + 0.012, "Unverified citizen report near village water trough.", null),
            AnimalCrossingReportEntity("WL-03", "Nilgai / Deer", RiskSeverity.HIGH.label, false, "Winter fog & night hours", baseLat - 0.082, baseLon - 0.055, "Unverified historical sighting along scrub forest edge.", null)
        )
    }

    fun clusterAnimalReports(reports: List<AnimalCrossingReportEntity>): List<AnimalCrossingCluster> {
        if (reports.isEmpty()) return emptyList()
        val groups = mutableListOf<MutableList<AnimalCrossingReportEntity>>()
        for (r in reports) {
            val match = groups.firstOrNull { g ->
                GisCorridorAnalyzer.haversineMeters(GeoCoord(r.lat, r.lon), GeoCoord(g.first().lat, g.first().lon)) <= 2000.0
            }
            if (match != null) match.add(r) else groups.add(mutableListOf(r))
        }
        return groups.mapIndexed { idx, list ->
            val verified = list.count { it.verified }
            val species = list.groupingBy { it.species }.eachCount().maxByOrNull { it.value }?.key ?: "Mixed Wildlife"
            val sev = when {
                list.size >= 3 || verified >= 2 -> RiskSeverity.CRITICAL
                list.size >= 2 || verified >= 1 -> RiskSeverity.HIGH
                else -> RiskSeverity.MODERATE
            }
            AnimalCrossingCluster(
                clusterId = "WCL-${idx + 1}",
                speciesSummary = species,
                reportCount = list.size,
                verifiedCount = verified,
                centerLat = list.map { it.lat }.average(),
                centerLon = list.map { it.lon }.average(),
                seasonalContext = list.first().seasonNote,
                riskSeverity = sev,
                proposal = if (species.contains("Cattle", true)) {
                    "Advisory animal-crossing signage, reflective cattle collars pilot & solar warning beacons."
                } else {
                    "Reflective wildlife signage, low-glare verge clearing & ecological corridor review."
                }
            )
        }.sortedByDescending { it.reportCount }
    }

    fun defaultPassports(segments: List<RoadSegment>, intersections: List<Intersection>): List<InfraPassportEntity> {
        return segments.take(8).mapIndexed { idx, seg ->
            val src = intersections.find { it.id == seg.fromId }
            val lat = src?.lat ?: 17.10
            val lon = src?.lon ?: 78.25
            val cond = ((seg.surfaceQuality * 0.4 + seg.lightingScore * 0.3 + seg.drainageScore * 0.3) * 100.0)
            InfraPassportEntity(
                segmentId = "PAS-${seg.id}",
                name = seg.name,
                roadClass = seg.category.label,
                coordsText = "${"%.4f".format(lat)}, ${"%.4f".format(lon)}",
                conditionScore = cond,
                lastInspectionDate = "2026-10-${(10 + idx).coerceAtMost(28)}",
                defectsCsv = buildList {
                    if (seg.lightingScore < 0.55) add("Low lux lighting")
                    if (seg.drainageScore < 0.55) add("Culvert ponding")
                    if (seg.surfaceQuality < 0.60) add("Shoulder raveling")
                    if (isEmpty()) add("Routine marking refresh")
                }.joinToString(", "),
                interventionsCsv = if (idx % 2 == 0) "SP-01 Village Gateway (Simulated)" else "SP-04 Solar LED (Proposed)",
                notes = "Persistent digital record combining geometry, inspections, defects & simulation runs (synthetic demo baseline)."
            )
        }
    }

    fun defaultProjects(): List<GovernmentProjectEntity> = listOf(
        GovernmentProjectEntity("PRJ-101", "Kothur Village Gateway Calming", "Highway Engineering", "High", ProjectStatus.APPROVED.name, 3.8, "2027-03-15", "Field audit note + speed transition plot", "District Highway Authority (Demo)", "SP-01"),
        GovernmentProjectEntity("PRJ-102", "Shadnagar Solar Speed Feedback", "Traffic Operations", "High", ProjectStatus.BUDGET_ALLOCATED.name, 2.4, "2027-02-28", "Paired-seed counterfactual run", "District Highway Authority (Demo)", "SP-02"),
        GovernmentProjectEntity("PRJ-103", "Balanagar Agri-Access Solar LED", "Electrical & Lighting", "Critical", ProjectStatus.IMPLEMENTATION.name, 3.1, "2027-01-31", "Nighttime luminance checklist", "District Highway Authority (Demo)", "SP-04"),
        GovernmentProjectEntity("PRJ-104", "School Zone Raised Crossing", "VRU Safety Cell", "Critical", ProjectStatus.TECHNICAL_REVIEW.name, 2.9, "2027-04-20", "School scorecard deficiency report", null, "SP-03"),
        GovernmentProjectEntity("PRJ-105", "Wayside Rest Lay-By Upgrade", "Corridor Amenities", "Moderate", ProjectStatus.PROPOSED.name, 4.5, "2027-06-30", "Rest-gap coverage report", null, null),
        GovernmentProjectEntity("PRJ-106", "Culvert Monsoon Drain Rehab", "Drainage & Civil", "High", ProjectStatus.INSPECTION_PENDING.name, 2.1, "2027-01-18", "Pre-monsoon silt inspection photo", "District Highway Authority (Demo)", null),
        GovernmentProjectEntity("PRJ-107", "Reflective Animal Crossing Signs", "Safety Signage", "Moderate", ProjectStatus.COMPLETED.name, 0.9, "2026-12-01", "Completion verification checklist", "District Highway Authority (Demo)", null)
    )

    fun defaultTrips(): List<SavedTripEntity> = listOf(
        SavedTripEntity("TRP-01", "Kothur", "Shadnagar", "NH-44 Rural Stretch", 18.6, "2 school zones • 1 active advisory • 2 medical facilities nearby"),
        SavedTripEntity("TRP-02", "Shadnagar", "Balanagar", "NH-44 South Corridor", 14.2, "Wayside fuel stop at km 6.7 • agricultural tractor merging zone")
    )

    fun defaultNotifications(): List<AppNotificationEntity> = listOf(
        AppNotificationEntity("N-01", "Advisory Board Active", "Virtual board VMS-01 is displaying Kothur school zone notice.", "BOARD", false),
        AppNotificationEntity("N-02", "Golden Hour Review", "Balanagar segment exceeds nominal 40-min estimated hospital travel window.", "HEALTH", false),
        AppNotificationEntity("N-03", "Project Awaiting Inspection", "PRJ-106 Culvert Monsoon Drain Rehab is in Inspection Pending stage.", "PROJECT", true)
    )
}
