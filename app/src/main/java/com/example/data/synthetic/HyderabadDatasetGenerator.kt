package com.example.data.synthetic

import com.example.data.model.AgentType
import com.example.data.model.CausalEdge
import com.example.data.model.CausalNode
import com.example.data.model.DatasetSummary
import com.example.data.model.Intersection
import com.example.data.model.Intervention
import com.example.data.model.PolicyEvaluation
import com.example.data.model.RiskContribution
import com.example.data.model.RoadCategory
import com.example.data.model.RoadSegment
import com.example.data.model.TrajectoryRecord
import com.example.data.model.WeatherCondition
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Reproducible synthetic dataset representing an 18.6 km Indian rural highway corridor
 * (NH-44 Rural Demonstration Stretch south of Hyderabad, Telangana):
 * village approaches, rural junctions, bus stops, agricultural access roads,
 * pedestrian crossings, and heterogeneous rural-highway traffic.
 */
object HyderabadDatasetGenerator {

    fun intersections(): List<Intersection> = listOf(
        Intersection(
            id = "RH-01",
            name = "Kothur Village Approach",
            district = "NH-44 Rural Stretch",
            state = "Telangana",
            zoneType = "Village Approach",
            lat = 17.1432,
            lon = 78.2889,
            x = 0.16f,
            y = 0.42f,
            signalCycleSec = 95,
            greenPhaseNS = 44,
            greenPhaseEW = 32,
            postedSpeedKmh = 50,
            avgObservedSpeedKmh = 63.4,
            speedStdDevKmh = 19.2,
            crossingQuality = 0.38,
            lightingScore = 0.49,
            drainageScore = 0.46,
            pedestrianVolumePerHr = 680,
            vehicleVolumePerHr = 2640,
            nearSchool = true,
            nearHospital = false,
            baselineRisk = 79.6,
            infrastructureDeficiencies = listOf(
                "Missing village gateway speed transition markings (80 → 50 km/h)",
                "Unprotected school-zone pedestrian crossing on highway mainlines",
                "No radar speed feedback board on northbound approach",
                "Dark shoulder apron near local tea-stall cluster"
            )
        ),
        Intersection(
            id = "RH-02",
            name = "Thimmapur Rural Junction",
            district = "NH-44 Rural Stretch",
            state = "Telangana",
            zoneType = "Rural Junction",
            lat = 17.1105,
            lon = 78.2572,
            x = 0.38f,
            y = 0.28f,
            signalCycleSec = 90,
            greenPhaseNS = 40,
            greenPhaseEW = 30,
            postedSpeedKmh = 60,
            avgObservedSpeedKmh = 68.2,
            speedStdDevKmh = 21.4,
            crossingQuality = 0.45,
            lightingScore = 0.54,
            drainageScore = 0.58,
            pedestrianVolumePerHr = 420,
            vehicleVolumePerHr = 2380,
            nearSchool = false,
            nearHospital = true,
            baselineRisk = 72.4,
            infrastructureDeficiencies = listOf(
                "High speed differential: slow tractors crossing 80 km/h through trucks",
                "Faded approach warning signage ahead of T-junction",
                "Insufficient acceleration taper on rural connector road"
            )
        ),
        Intersection(
            id = "RH-03",
            name = "Shadnagar Highway Bus Stop",
            district = "NH-44 Rural Stretch",
            state = "Telangana",
            zoneType = "Bus Stop",
            lat = 17.0718,
            lon = 78.2091,
            x = 0.58f,
            y = 0.56f,
            signalCycleSec = 100,
            greenPhaseNS = 42,
            greenPhaseEW = 36,
            postedSpeedKmh = 50,
            avgObservedSpeedKmh = 61.8,
            speedStdDevKmh = 18.6,
            crossingQuality = 0.34,
            lightingScore = 0.47,
            drainageScore = 0.44,
            pedestrianVolumePerHr = 910,
            vehicleVolumePerHr = 2810,
            nearSchool = true,
            nearHospital = true,
            baselineRisk = 84.2,
            infrastructureDeficiencies = listOf(
                "Unrecessed highway bus bay forcing commuters onto live fast lane",
                "Missing raised pedestrian crossing & refuge median",
                "Broken kerbside drainage causing monsoon spray & hydroplaning",
                "Insufficient nighttime solar LED mast coverage"
            )
        ),
        Intersection(
            id = "RH-04",
            name = "Balanagar Agri Access",
            district = "NH-44 Rural Stretch",
            state = "Telangana",
            zoneType = "Agri Access",
            lat = 17.0244,
            lon = 78.1806,
            x = 0.36f,
            y = 0.78f,
            signalCycleSec = 85,
            greenPhaseNS = 46,
            greenPhaseEW = 24,
            postedSpeedKmh = 60,
            avgObservedSpeedKmh = 65.5,
            speedStdDevKmh = 23.1,
            crossingQuality = 0.41,
            lightingScore = 0.36,
            drainageScore = 0.48,
            pedestrianVolumePerHr = 340,
            vehicleVolumePerHr = 1960,
            nearSchool = false,
            nearHospital = false,
            baselineRisk = 76.1,
            infrastructureDeficiencies = listOf(
                "Extreme speed variance (18 km/h tractors vs 85 km/h cars)",
                "Unlit agricultural access mouth with zero reflective chevrons",
                "Potholed unpaved shoulder forcing cyclists into main carriageway"
            )
        ),
        Intersection(
            id = "RH-05",
            name = "Jadcherla Market Approach",
            district = "NH-44 Rural Stretch",
            state = "Telangana",
            zoneType = "Market Crossing",
            lat = 16.7621,
            lon = 78.1414,
            x = 0.84f,
            y = 0.40f,
            signalCycleSec = 90,
            greenPhaseNS = 38,
            greenPhaseEW = 34,
            postedSpeedKmh = 50,
            avgObservedSpeedKmh = 54.6,
            speedStdDevKmh = 15.8,
            crossingQuality = 0.59,
            lightingScore = 0.62,
            drainageScore = 0.65,
            pedestrianVolumePerHr = 560,
            vehicleVolumePerHr = 2120,
            nearSchool = false,
            nearHospital = true,
            baselineRisk = 54.8,
            infrastructureDeficiencies = listOf(
                "Early-morning rural fog accumulation near gentle curve",
                "Aging LED luminaires on market exit apron"
            )
        )
    )

    fun roadSegments(intersections: List<Intersection> = intersections()): List<RoadSegment> {
        val byId = intersections.associateBy { it.id }
        fun seg(
            id: String, name: String, from: String, to: String,
            cat: RoadCategory, lenM: Double, lanes: Int, posted: Int, avgSpd: Double, sdSpd: Double,
            surf: Double, light: Double, drain: Double, pedExp: Double, flow: Int,
            footpath: Boolean, cycle: Boolean, defs: Int
        ): RoadSegment {
            val rawRisk = (1.0 - surf) * 24.0 + (1.0 - light) * 19.0 +
                (1.0 - drain) * 12.0 + pedExp * 20.0 + (sdSpd / 25.0) * 24.0 +
                ((avgSpd - posted).coerceAtLeast(0.0) / 20.0) * 14.0 +
                (if (!footpath) 8.0 else 0.0) + defs * 1.8
            return RoadSegment(
                id = id,
                name = name,
                fromId = from,
                toId = to,
                category = cat,
                lengthMeters = lenM,
                lanes = lanes,
                speedLimitKmh = posted,
                avgSpeedKmh = avgSpd,
                speedStdDevKmh = sdSpd,
                surfaceQuality = surf,
                lightingScore = light,
                drainageScore = drain,
                pedestrianExposure = pedExp,
                baseTrafficFlow = flow,
                hasFootpath = footpath,
                hasCycleLane = cycle,
                riskScore = rawRisk.coerceIn(22.0, 95.0),
                deficienciesCount = defs
            )
        }

        // 20 directed segments totaling ~18.6 km of Indian rural highway, village approaches & agri access roads
        return listOf(
            seg("RS-01", "Kothur → Thimmapur NH-44 (SB)", "RH-01", "RH-02", RoadCategory.ARTERIAL, 1180.0, 4, 80, 79.4, 21.2, 0.64, 0.52, 0.55, 0.54, 1520, false, false, 3),
            seg("RS-02", "Thimmapur → Kothur NH-44 (NB)", "RH-02", "RH-01", RoadCategory.ARTERIAL, 1180.0, 4, 80, 82.1, 22.4, 0.61, 0.49, 0.51, 0.62, 1610, false, false, 3),
            seg("RS-03", "Thimmapur → Shadnagar Bus Stop (SB)", "RH-02", "RH-03", RoadCategory.ARTERIAL, 1320.0, 4, 70, 74.6, 20.1, 0.58, 0.48, 0.49, 0.72, 1480, false, false, 4),
            seg("RS-04", "Shadnagar → Thimmapur (NB)", "RH-03", "RH-02", RoadCategory.ARTERIAL, 1320.0, 4, 70, 72.8, 19.5, 0.56, 0.46, 0.47, 0.76, 1540, false, false, 4),
            seg("RS-05", "Kothur Village Approach (W)", "RH-01", "RH-04", RoadCategory.COLLECTOR, 960.0, 2, 50, 58.2, 17.8, 0.48, 0.42, 0.44, 0.84, 1120, true, false, 4),
            seg("RS-06", "Balanagar → Kothur Link (N)", "RH-04", "RH-01", RoadCategory.COLLECTOR, 960.0, 2, 50, 56.9, 18.4, 0.46, 0.40, 0.43, 0.81, 1080, true, false, 4),
            seg("RS-07", "Thimmapur → Balanagar Agri Rd", "RH-02", "RH-04", RoadCategory.URBAN_LOCAL, 840.0, 2, 40, 39.4, 16.5, 0.41, 0.34, 0.42, 0.68, 640, false, false, 4),
            seg("RS-08", "Balanagar → Thimmapur Agri Rd", "RH-04", "RH-02", RoadCategory.URBAN_LOCAL, 840.0, 2, 40, 41.2, 17.2, 0.43, 0.36, 0.41, 0.65, 610, false, false, 3),
            seg("RS-09", "Shadnagar → Jadcherla Hwy (SB)", "RH-03", "RH-05", RoadCategory.ARTERIAL, 1240.0, 4, 80, 76.5, 16.8, 0.72, 0.59, 0.65, 0.49, 1390, false, true, 2),
            seg("RS-10", "Jadcherla → Shadnagar Hwy (NB)", "RH-05", "RH-03", RoadCategory.ARTERIAL, 1240.0, 4, 80, 78.1, 17.4, 0.70, 0.56, 0.62, 0.52, 1420, false, true, 2),
            seg("RS-11", "Balanagar → Shadnagar Bus Bay", "RH-04", "RH-03", RoadCategory.COLLECTOR, 780.0, 2, 50, 54.4, 19.6, 0.52, 0.45, 0.46, 0.82, 920, true, false, 3),
            seg("RS-12", "Shadnagar → Balanagar Return", "RH-03", "RH-04", RoadCategory.COLLECTOR, 780.0, 2, 50, 55.1, 19.2, 0.50, 0.44, 0.45, 0.85, 950, true, false, 3),
            seg("RS-13", "Thimmapur → Jadcherla Bypass (E)", "RH-02", "RH-05", RoadCategory.ARTERIAL, 1060.0, 4, 80, 81.2, 18.9, 0.67, 0.51, 0.58, 0.41, 1310, false, false, 2),
            seg("RS-14", "Jadcherla → Thimmapur Bypass (W)", "RH-05", "RH-02", RoadCategory.ARTERIAL, 1060.0, 4, 80, 80.5, 19.1, 0.65, 0.49, 0.55, 0.44, 1280, false, false, 3),
            seg("RS-15", "Kothur → Shadnagar Express Taper", "RH-01", "RH-03", RoadCategory.ARTERIAL, 980.0, 4, 80, 83.6, 22.8, 0.59, 0.47, 0.50, 0.58, 1590, false, false, 4),
            seg("RS-16", "Shadnagar → Kothur Express Taper", "RH-03", "RH-01", RoadCategory.ARTERIAL, 980.0, 4, 80, 82.9, 23.0, 0.57, 0.45, 0.48, 0.61, 1620, false, false, 4),
            seg("RS-17", "Balanagar → Jadcherla Farm Track", "RH-04", "RH-05", RoadCategory.URBAN_LOCAL, 520.0, 2, 35, 34.2, 14.8, 0.45, 0.35, 0.46, 0.72, 480, false, false, 3),
            seg("RS-18", "Jadcherla → Balanagar Farm Track", "RH-05", "RH-04", RoadCategory.URBAN_LOCAL, 520.0, 2, 35, 36.1, 15.2, 0.47, 0.37, 0.48, 0.69, 460, false, false, 3),
            seg("RS-19", "Kothur Market Loop (EB)", "RH-01", "RH-05", RoadCategory.COLLECTOR, 420.0, 2, 45, 48.5, 16.4, 0.54, 0.50, 0.52, 0.74, 790, true, false, 2),
            seg("RS-20", "Jadcherla Market Loop (WB)", "RH-05", "RH-01", RoadCategory.COLLECTOR, 420.0, 2, 45, 49.8, 16.0, 0.56, 0.52, 0.54, 0.71, 760, true, false, 2)
        )
    }

    /**
     * Generates 1,200 heterogeneous rural highway trajectories (cars, motorcycles, trucks,
     * buses, tractors, cyclists) and 320 pedestrian crossing trajectories deterministically.
     */
    fun generateTrajectories(
        seed: Long = 42L,
        segments: List<RoadSegment> = roadSegments(),
        intersections: List<Intersection> = intersections(),
        vehicleCount: Int = 1200,
        pedestrianCount: Int = 320
    ): List<TrajectoryRecord> {
        val rng = Random(seed)
        val intMap = intersections.associateBy { it.id }
        val result = ArrayList<TrajectoryRecord>(vehicleCount + pedestrianCount)

        for (i in 0 until vehicleCount) {
            val seg = segments[rng.nextInt(segments.size)]
            val from = intMap.getValue(seg.fromId)
            val to = intMap.getValue(seg.toId)
            val t = rng.nextDouble(0.05, 0.95).toFloat()
            val jitterX = (rng.nextFloat() - 0.5f) * 0.018f
            val jitterY = (rng.nextFloat() - 0.5f) * 0.018f
            val roll = rng.nextDouble()
            val type = when {
                roll < 0.28 -> AgentType.CAR
                roll < 0.56 -> AgentType.MOTORCYCLE
                roll < 0.72 -> AgentType.TRUCK
                roll < 0.82 -> AgentType.BUS
                roll < 0.92 -> AgentType.TRACTOR
                else -> AgentType.CYCLIST
            }
            val baseSpeed = (seg.speedLimitKmh / 3.6) * type.speedMultiplier * rng.nextDouble(0.75, 1.18)
            val accel = rng.nextDouble(-4.4, 2.2)
            val heading = Math.toDegrees(atan2((to.y - from.y).toDouble(), (to.x - from.x).toDouble()))
            result.add(
                TrajectoryRecord(
                    id = "RHW-${i + 1}",
                    agentType = type,
                    segmentId = seg.id,
                    intersectionId = if (t < 0.5f) from.id else to.id,
                    timestampSec = i * 3.0 + rng.nextDouble(0.0, 2.5),
                    x = (from.x + (to.x - from.x) * t + jitterX).coerceIn(0.04f, 0.96f),
                    y = (from.y + (to.y - from.y) * t + jitterY).coerceIn(0.04f, 0.96f),
                    speedMs = baseSpeed,
                    accelMs2 = accel,
                    headingDeg = heading
                )
            )
        }

        for (i in 0 until pedestrianCount) {
            val node = intersections[rng.nextInt(intersections.size)]
            val angle = rng.nextDouble(0.0, Math.PI * 2)
            val radius = rng.nextDouble(0.012, 0.065)
            result.add(
                TrajectoryRecord(
                    id = "PED-${i + 1}",
                    agentType = AgentType.PEDESTRIAN,
                    segmentId = "XWALK-${node.id}",
                    intersectionId = node.id,
                    timestampSec = i * 4.5 + rng.nextDouble(0.0, 3.0),
                    x = (node.x + cos(angle) * radius).toFloat().coerceIn(0.04f, 0.96f),
                    y = (node.y + sin(angle) * radius).toFloat().coerceIn(0.04f, 0.96f),
                    speedMs = rng.nextDouble(0.85, 1.55),
                    accelMs2 = rng.nextDouble(-0.8, 0.8),
                    headingDeg = Math.toDegrees(angle)
                )
            )
        }
        return result
    }

    /**
     * 20 rural highway speed-management & road-safety interventions with illustrative INR lakh estimates.
     */
    fun interventions(): List<Intervention> = listOf(
        Intervention("SP-01", "Kothur Village Gateway Treatment", "Village Gateway", "RH-01", "Kothur Village Approach", 2.2, 0.14, 5, 14500, 14.8, 1.6, 17.5, 22.5, speedVarianceReductionPct = 24.0, crossingBoost = 0.30, uncertaintyStdPct = 3.6, equityScore = 92.0, complexityScore = 40.0, description = "Chicanes, gateway portals, and optical speed bars stepping down highway traffic from 80 to 50 km/h."),
        Intervention("SP-02", "Radar Speed Feedback Signs (Corridor)", "Speed Feedback", "ALL", "NH-44 Rural Stretch", 1.9, 0.12, 3, 26000, 11.4, 0.4, 9.2, 16.8, speedVarianceReductionPct = 19.5, signalBoost = 0.10, uncertaintyStdPct = 3.3, equityScore = 82.0, complexityScore = 24.0, description = "Solar dynamic LED feedback displays warning approaching vehicles of excess speed ahead of village zones."),
        Intervention("SP-03", "Shadnagar Recessed Bus Bay & Refuge", "Pedestrian Infrastructure", "RH-03", "Shadnagar Bus Stop", 2.9, 0.16, 7, 19200, 13.6, -1.8, 21.0, 21.2, speedVarianceReductionPct = 15.0, transitBoost = 0.32, crossingBoost = 0.34, uncertaintyStdPct = 4.0, equityScore = 95.0, complexityScore = 52.0, description = "Off-highway recessed bus lay-by with raised tabletop crossing separating commuters from fast trucks."),
        Intervention("SP-04", "Balanagar Agri-Access Solar LED Lighting", "Lighting & Visibility", "RH-04", "Balanagar Agri Access", 1.5, 0.08, 3, 10800, 10.2, -0.3, 8.4, 15.6, speedVarianceReductionPct = 11.0, lightingBoost = 0.42, uncertaintyStdPct = 3.1, equityScore = 88.0, complexityScore = 21.0, description = "4000K solar LED high-mast lighting illuminating slow tractors and cyclists merging after dusk."),
        Intervention("SP-05", "Thimmapur Rumble Strips & Speed Calming", "Traffic Calming", "RH-02", "Thimmapur Rural Junction", 0.9, 0.05, 2, 13400, 7.8, 0.9, 7.5, 13.9, speedVarianceReductionPct = 17.5, surfaceBoost = 0.14, uncertaintyStdPct = 2.8, equityScore = 79.0, complexityScore = 18.0, description = "Transverse thermoplastic rumble strips before T-junction warning trucks and cars."),
        Intervention("SP-06", "High-Visibility Speed Limit Signage Suite", "Speed Signage", "ALL", "NH-44 Rural Stretch", 0.8, 0.04, 2, 24000, 6.9, 0.2, 6.0, 11.2, speedVarianceReductionPct = 13.0, lightingBoost = 0.12, uncertaintyStdPct = 3.0, equityScore = 80.0, complexityScore = 14.0, description = "Retro-reflective Type-XI posted speed transition boards and village entry icons."),
        Intervention("SP-07", "Pavement Shoulder & Pothole Maintenance", "Road Maintenance", "RS-07", "Thimmapur–Balanagar Rd", 2.1, 0.13, 6, 9400, 9.5, -1.6, 10.2, 14.4, speedVarianceReductionPct = 12.0, surfaceBoost = 0.38, uncertaintyStdPct = 3.8, equityScore = 87.0, complexityScore = 36.0, description = "Repair paved shoulders so cyclists and two-wheelers avoid swerving into fast truck lanes."),
        Intervention("SP-08", "Kothur School-Zone Raised Crossing", "Pedestrian Infrastructure", "RH-01", "Kothur Village Approach", 1.3, 0.07, 3, 11200, 8.6, 1.1, 16.2, 15.1, speedVarianceReductionPct = 18.0, crossingBoost = 0.28, uncertaintyStdPct = 2.9, equityScore = 94.0, complexityScore = 26.0, description = "Raised zebra platform with flashing amber school beacons during drop-off/pick-up."),
        Intervention("SP-09", "Agri-Tractor Acceleration Taper Lane", "Road Maintenance", "RH-04", "Balanagar Agri Access", 3.4, 0.18, 9, 12600, 10.8, -2.4, 5.5, 16.9, speedVarianceReductionPct = 22.0, surfaceBoost = 0.22, uncertaintyStdPct = 4.5, equityScore = 83.0, complexityScore = 58.0, description = "Dedicated 120m merge apron allowing slow tractors to build speed before entering fast lane."),
        Intervention("SP-10", "Shadnagar Highway Lighting Retrofit", "Lighting & Visibility", "RH-03", "Shadnagar Bus Stop", 1.6, 0.08, 4, 17800, 9.1, -0.4, 9.6, 14.2, speedVarianceReductionPct = 8.5, lightingBoost = 0.38, uncertaintyStdPct = 2.9, equityScore = 91.0, complexityScore = 23.0, description = "Eliminates dark boarding aprons for evening bus commuters."),
        Intervention("SP-11", "Jadcherla Fog Delineators & Beacons", "Lighting & Visibility", "RH-05", "Jadcherla Market", 0.7, 0.04, 2, 10200, 5.6, -0.2, 4.1, 9.4, speedVarianceReductionPct = 10.5, lightingBoost = 0.22, uncertaintyStdPct = 4.1, equityScore = 72.0, complexityScore = 16.0, description = "Amber solar road studs and curve chevron boards for low-visibility winter mornings."),
        Intervention("SP-12", "Drainage & Anti-Skid Treatment (RS-03)", "Road Maintenance", "RS-03", "Thimmapur → Shadnagar", 3.1, 0.17, 7, 15600, 10.4, -1.3, 4.8, 15.8, speedVarianceReductionPct = 9.0, surfaceBoost = 0.40, uncertaintyStdPct = 4.0, equityScore = 76.0, complexityScore = 50.0, description = "Restores wet-weather friction and eliminates monsoon standing-water splash."),
        Intervention("SP-13", "Adaptive Village Signal Coordination", "Traffic Calming", "RH-03", "Shadnagar Bus Stop", 2.0, 0.15, 5, 18400, 8.2, -3.5, 8.8, 12.1, speedVarianceReductionPct = 14.0, signalBoost = 0.30, uncertaintyStdPct = 3.7, equityScore = 81.0, complexityScore = 44.0, description = "Advisory corridor timing smoothing heavy freight deceleration waves."),
        Intervention("SP-14", "Dedicated Rural Cycle & Cart Track", "Pedestrian Infrastructure", "RS-05", "Kothur Village Approach", 2.6, 0.12, 7, 11400, 9.3, -0.9, 15.4, 14.7, speedVarianceReductionPct = 16.5, crossingBoost = 0.24, uncertaintyStdPct = 4.2, equityScore = 93.0, complexityScore = 48.0, description = "Grade-separated 1.8m lane protecting cyclists and slow carts from highway overtaking."),
        Intervention("SP-15", "Kothur Speed Table & Median Refuge", "Traffic Calming", "RH-01", "Kothur Village Approach", 1.4, 0.08, 4, 13200, 7.5, 1.2, 12.6, 13.0, speedVarianceReductionPct = 19.0, crossingBoost = 0.20, uncertaintyStdPct = 3.2, equityScore = 89.0, complexityScore = 30.0, description = "Two-stage crossing island narrowing highway lane width optically."),
        Intervention("SP-16", "Slow-Vehicle Night Reflector Program", "Speed Signage", "RH-04", "Balanagar Agri Access", 0.5, 0.02, 1, 7800, 4.8, 0.0, 5.2, 8.9, speedVarianceReductionPct = 6.0, lightingBoost = 0.16, uncertaintyStdPct = 3.5, equityScore = 90.0, complexityScore = 12.0, description = "Community reflective tape kits for tractor trailers, carts, and bicycles."),
        Intervention("SP-17", "Thimmapur Hospital EMS Preemption Plan", "Traffic Calming", "RH-02", "Thimmapur Rural Junction", 1.8, 0.12, 5, 10500, 5.9, -2.6, 4.4, 7.8, speedVarianceReductionPct = 7.0, signalBoost = 0.22, uncertaintyStdPct = 4.3, equityScore = 95.0, complexityScore = 46.0, description = "Advisory emergency corridor clearance logic without physical chicane obstacles."),
        Intervention("SP-18", "Curve Warning Radar + Signage (RS-15)", "Speed Feedback", "RS-15", "Kothur–Shadnagar Taper", 1.2, 0.07, 3, 16900, 7.1, 0.2, 3.8, 12.2, speedVarianceReductionPct = 15.5, lightingBoost = 0.14, uncertaintyStdPct = 3.4, equityScore = 75.0, complexityScore = 25.0, description = "Flags overspeeding trucks and cars approaching high-variance highway taper."),
        Intervention("SP-19", "Jadcherla Village Gateway Arches", "Village Gateway", "RH-05", "Jadcherla Market", 1.7, 0.09, 4, 12100, 6.4, 0.8, 9.8, 10.6, speedVarianceReductionPct = 14.5, crossingBoost = 0.16, uncertaintyStdPct = 3.5, equityScore = 84.0, complexityScore = 34.0, description = "Visual psychological narrowing guiding traffic smoothly into market speed limit."),
        Intervention("SP-20", "Express Rural Bus Stop Shelters (3×)", "Pedestrian Infrastructure", "ALL", "NH-44 Rural Stretch", 2.3, 0.13, 6, 16400, 6.8, -0.8, 14.2, 10.4, speedVarianceReductionPct = 8.0, transitBoost = 0.28, crossingBoost = 0.18, uncertaintyStdPct = 3.9, equityScore = 91.0, complexityScore = 37.0, description = "Shaded off-shoulder waiting bays keeping rural passengers out of highway lanes.")
    )

    fun initialCausalNodes(): List<CausalNode> = listOf(
        CausalNode("weather", "Weather\nSeverity", 0.10f, 0.20f, "Environment"),
        CausalNode("visibility", "Fog / Night\nVisibility", 0.34f, 0.14f, "Environment"),
        CausalNode("mix", "Heterogeneous\nTraffic Mix", 0.14f, 0.50f, "Exposure"),
        CausalNode("infra", "Gateway & Infra\nQuality", 0.16f, 0.80f, "Infrastructure"),
        CausalNode("surface", "Surface &\nDrainage", 0.38f, 0.44f, "Infrastructure"),
        CausalNode("speed_var", "Speed\nVariation (SD)", 0.58f, 0.28f, "Behavior"),
        CausalNode("ped_exp", "VRU / Village\nExposure", 0.54f, 0.78f, "Exposure"),
        CausalNode("conflicts", "Speed-Related\nConflicts", 0.74f, 0.48f, "Behavior"),
        CausalNode("risk", "Relative Rural\nHwy Risk", 0.91f, 0.48f, "Outcome")
    )

    fun initialCausalEdges(): List<CausalEdge> = listOf(
        CausalEdge("weather", "visibility", -0.56),
        CausalEdge("weather", "surface", -0.48),
        CausalEdge("mix", "speed_var", 0.64),
        CausalEdge("infra", "speed_var", -0.46),
        CausalEdge("infra", "ped_exp", -0.34),
        CausalEdge("visibility", "conflicts", -0.48),
        CausalEdge("surface", "conflicts", -0.42),
        CausalEdge("speed_var", "conflicts", 0.68),
        CausalEdge("speed_var", "risk", 0.31),
        CausalEdge("ped_exp", "conflicts", 0.55),
        CausalEdge("ped_exp", "risk", 0.26),
        CausalEdge("conflicts", "risk", 0.74),
        CausalEdge("mix", "conflicts", 0.29)
    )

    fun initialPolicies(): List<PolicyEvaluation> = listOf(
        PolicyEvaluation(
            id = "POL-01",
            name = "Village Gateway & School Speed Calming",
            category = "Village Gateway",
            scope = "Kothur & Jadcherla Approaches",
            budgetLakhs = 5.2,
            durationWeeks = 8,
            safetyScore = 89.0,
            efficiencyScore = 66.0,
            pedestrianScore = 92.0,
            environmentScore = 77.0,
            economicScore = 84.0,
            complexityScore = 38.0,
            equityScore = 93.0,
            compositeScore = 84.1,
            uncertaintyPct = 3.9,
            notes = "Pairs physical gateway speed transitions (80 → 50 km/h) with raised school-zone crossings.",
            evidenceRef = "Synthetic Rural Twin Runs #1–5 + SP-01, SP-08, SP-19"
        ),
        PolicyEvaluation(
            id = "POL-02",
            name = "Low-Cost Signage & Radar Feedback Rollout",
            category = "Speed Feedback",
            scope = "Full 18.6 km NH-44 Stretch",
            budgetLakhs = 3.9,
            durationWeeks = 5,
            safetyScore = 78.0,
            efficiencyScore = 88.0,
            pedestrianScore = 72.0,
            environmentScore = 82.0,
            economicScore = 92.0,
            complexityScore = 24.0,
            equityScore = 81.0,
            compositeScore = 81.5,
            uncertaintyPct = 3.4,
            notes = "High ROI non-intrusive speed variance reduction; minimal freight travel-time penalty.",
            evidenceRef = "Counterfactual Pairs SP-02, SP-06, SP-18"
        ),
        PolicyEvaluation(
            id = "POL-03",
            name = "Agri-Mix Night Visibility & Shoulder Protection",
            category = "Lighting & Maintenance",
            scope = "Balanagar & Thimmapur",
            budgetLakhs = 4.1,
            durationWeeks = 6,
            safetyScore = 83.0,
            efficiencyScore = 79.0,
            pedestrianScore = 79.0,
            environmentScore = 86.0,
            economicScore = 86.0,
            complexityScore = 30.0,
            equityScore = 90.0,
            compositeScore = 83.2,
            uncertaintyPct = 3.8,
            notes = "Targets nighttime tractor/cyclist visibility and paved shoulder maintenance.",
            evidenceRef = "Near-Miss Dark Highway Filter + SP-04, SP-07, SP-16"
        )
    )

    fun riskFactorContributions(
        intersections: List<Intersection>,
        weather: WeatherCondition?
    ): List<RiskContribution> {
        val avgSpeedVar = intersections.map { it.speedStdDevKmh / 24.0 }.average() * 100
        val avgLightDef = intersections.map { 1.0 - it.lightingScore }.average() * 100
        val avgCrossDef = intersections.map { 1.0 - it.crossingQuality }.average() * 100
        val avgDrainDef = intersections.map { 1.0 - it.drainageScore }.average() * 100
        val weatherBoost = (weather?.conflictMultiplier ?: 1.15) * 20.0
        val raw = listOf(
            "Speed Variation (Mix)" to avgSpeedVar * 0.56,
            "VRU / Bus Stop Exposure" to avgCrossDef * 0.48,
            "Rural Dark-Hwy Lighting" to avgLightDef * 0.46,
            "Weather & Fog Visibility" to weatherBoost,
            "Drainage & Shoulders" to avgDrainDef * 0.36
        )
        val total = raw.sumOf { it.second }.coerceAtLeast(1.0)
        return raw.map { RiskContribution(it.first, (it.second / total) * 100.0) }
            .sortedByDescending { it.contributionPct }
    }

    fun defaultDatasetSummaries(
        importedCount: Int,
        conflictCount: Int
    ): List<DatasetSummary> = listOf(
        DatasetSummary("NH-44 Rural Highway Geometry (18.6 km)", "GeoJSON / Network", 20, "Synthetic Rural Stretch v2.0", 100.0, "2026-12-23"),
        DatasetSummary("Village Approaches & Bus Stops", "JSON", 5, "Synthetic Rural Stretch v2.0", 98.8, "2026-12-23"),
        DatasetSummary("Heterogeneous Vehicle Trajectories", "CSV / Synthetic", 1200, "Cars, Bikes, Trucks, Buses, Tractors, Cycles", 97.2, "2026-12-23"),
        DatasetSummary("Rural Pedestrian Crossing Logs", "CSV / Synthetic", 320, "Seeded Generator (seed=42)", 94.5, "2026-12-23"),
        DatasetSummary("Speed-Related Conflict Events", "Derived Metrics", conflictCount, "Surrogate Safety Engine", 99.1, "Live"),
        DatasetSummary("Weather, Fog & Visibility Logs", "JSON Time-Series", 168, "Synthetic Rural Climate Profile", 97.8, "2026-12-23"),
        DatasetSummary("Speed Management Interventions", "JSON", 20, "Illustrative INR Estimates", 100.0, "2026-12-23"),
        DatasetSummary("User Imported External Datasets", "CSV / JSON", importedCount, "SAF Local Import", if (importedCount > 0) 100.0 else 0.0, if (importedCount > 0) "Local" else "None")
    )
}
