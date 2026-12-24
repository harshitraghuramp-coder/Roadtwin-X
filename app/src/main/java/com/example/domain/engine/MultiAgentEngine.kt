package com.example.domain.engine

import com.example.data.model.AgentFinding
import com.example.data.model.Intersection
import com.example.data.model.OptimizationResult
import com.example.data.model.RiskSeverity
import com.example.data.model.RoadSegment
import com.example.data.model.SimulationMetrics
import com.example.data.model.SimulationParams
import com.example.data.model.WeatherCondition

/**
 * 9-agent computational intelligence system specialized for safer speeds on
 * Indian rural roads and highways (RoadTwin-X).
 */
object MultiAgentEngine {

    fun evaluateAll(
        intersections: List<Intersection>,
        segments: List<RoadSegment>,
        params: SimulationParams,
        baseline: SimulationMetrics,
        optimization: OptimizationResult?,
        surrogate: SurrogateSafetySummary
    ): List<AgentFinding> {
        val avgSurface = segments.map { it.surfaceQuality }.average()
        val avgLight = intersections.map { it.lightingScore }.average()
        val avgDrain = intersections.map { it.drainageScore }.average()
        val avgCross = intersections.map { it.crossingQuality }.average()
        val totalDefs = intersections.sumOf { it.infrastructureDeficiencies.size }
        val worstInt = intersections.maxByOrNull { it.baselineRisk } ?: intersections.first()
        val schoolInts = intersections.filter { it.nearSchool }
        val hospitalInts = intersections.filter { it.nearHospital }

        // Agent 1: Speed Safety Agent
        val speedScore = (100.0 - baseline.speedRiskIndex * 0.88).coerceIn(22.0, 96.0)
        val a1 = AgentFinding(
            agentId = "AG-01",
            agentName = "Speed Safety Agent",
            role = "Speed Dispersion & Transition Risk",
            objectiveScore = speedScore,
            status = scoreToSeverity(speedScore),
            findings = listOf(
                "Corridor speed variation (SD) is ${"%.1f".format(baseline.speedDispersionKmh)} km/h; speed risk index ${"%.1f".format(baseline.speedRiskIndex)}/100.",
                "Highest excess over posted speed occurs at ${worstInt.name} (${"%.1f".format(worstInt.avgObservedSpeedKmh)} vs ${worstInt.postedSpeedKmh} km/h)."
            ),
            evidence = listOf("Mean conflict ΔV=${"%.1f".format(surrogate.avgSpeedDiffKmh)} km/h", "Tractor/truck/bike mix ~${"%.1f".format(baseline.heavyAgriMixPct)}%"),
            recommendations = listOf(
                "Install village gateway transition treatments at Kothur (SP-01).",
                "Deploy radar speed feedback signage across NH-44 village approaches (SP-02)."
            ),
            assumptions = "Advisory speed risk model does not issue live driving commands.",
            uncertaintyPct = 4.9,
            conflictsWith = listOf("Traffic Efficiency Agent (calming lowers peak freight cruise speed)")
        )

        // Agent 2: Rural Infrastructure Agent
        val infraScore = ((avgSurface * 0.40 + avgLight * 0.35 + avgDrain * 0.25) * 100.0).coerceIn(25.0, 95.0)
        val a2 = AgentFinding(
            agentId = "AG-02",
            agentName = "Rural Infrastructure Agent",
            role = "Gateways, Shoulders & Maintenance",
            objectiveScore = infraScore,
            status = scoreToSeverity(infraScore),
            findings = listOf(
                "$totalDefs deficiencies across ${"%.1f".format(baseline.highwayLengthKm)} km corridor; ${segments.count { !it.hasFootpath }}/20 segments lack paved shoulders/footpaths.",
                "Surface quality index ${(avgSurface * 100).toInt()}%, rural lighting ${(avgLight * 100).toInt()}%."
            ),
            evidence = listOf("Worst lighting: Balanagar Agri Access (${(intersections.firstOrNull { it.id == "RH-04" }?.lightingScore?.times(100) ?: 36.0).toInt()}%)"),
            recommendations = listOf(
                "Add solar LED high-mast illumination at Balanagar Agri Access (SP-04).",
                "Repair shoulders and potholes along Thimmapur–Balanagar agri road (SP-07)."
            ),
            assumptions = "Scores represent synthetic pre-monsoon inspection baselines.",
            uncertaintyPct = 5.8,
            conflictsWith = listOf("Economic Feasibility Agent (capital taper/resurfacing vs low-cost signage)")
        )

        // Agent 3: Vulnerable Road Users Agent
        val vruScore = (baseline.accessibilityIndex * 0.65 + avgCross * 35.0).coerceIn(20.0, 95.0)
        val a3 = AgentFinding(
            agentId = "AG-03",
            agentName = "Vulnerable Road Users Agent",
            role = "Pedestrians, Cyclists & School Zones",
            objectiveScore = vruScore,
            status = scoreToSeverity(vruScore),
            findings = listOf(
                "Avg pedestrian wait ${"%.1f".format(baseline.pedestrianWaitSec)}s across ${schoolInts.size} school-adjacent village zones.",
                "${surrogate.byType.firstOrNull { it.first == "Village Crossing VRU" }?.second ?: 0} village crossing near-misses flagged."
            ),
            evidence = listOf("Shadnagar bus stop crossing quality: ${(intersections.firstOrNull { it.id == "RH-03" }?.crossingQuality?.times(100) ?: 34.0).toInt()}%"),
            recommendations = listOf(
                "Build recessed bus bay & raised crossing at Shadnagar Bus Stop (SP-03).",
                "Construct raised school-zone crossing at Kothur Village Approach (SP-08)."
            ),
            assumptions = "Assumes rural pedestrian speed 1.15 m/s and unsegregated cyclist edge flow.",
            uncertaintyPct = 4.6,
            conflictsWith = listOf("Traffic Efficiency Agent (raised crossings add braking/acceleration delay)")
        )

        // Agent 4: Traffic Efficiency Agent
        val effScore = (100.0 - (baseline.avgVehicleDelaySec - 14.0) * 1.35 - baseline.avgQueueLength * 1.05).coerceIn(24.0, 96.0)
        val a4 = AgentFinding(
            agentId = "AG-04",
            agentName = "Traffic Efficiency Agent",
            role = "Freight, Buses, Tractors & Travel Time",
            objectiveScore = effScore,
            status = scoreToSeverity(effScore),
            findings = listOf(
                "Avg delay ${"%.1f".format(baseline.avgVehicleDelaySec)}s | throughput ${baseline.throughputVehPerHr} veh/hr across 7 mixed vehicle classes.",
                "Peak queue reached ${baseline.maxQueueLength} vehicles."
            ),
            evidence = listOf("Seed=${baseline.seed}", "Agri-tractor speed multiplier ~0.36x car speed"),
            recommendations = listOf(
                "Add dedicated agri-tractor acceleration taper at Balanagar (SP-09).",
                "Use advisory signal coordination instead of abrupt un-signed speed humps."
            ),
            assumptions = "Uniform highway arrival waves without unscheduled breakdowns.",
            uncertaintyPct = 5.1,
            conflictsWith = listOf("Speed Safety Agent (preserving highway cruise speed conflicts with village calming)")
        )

        // Agent 5: Environmental Conditions Agent
        val envScore = (params.weather.frictionFactor * 48.0 + params.weather.visibilityFactor * 52.0).coerceIn(22.0, 99.0)
        val a5 = AgentFinding(
            agentId = "AG-05",
            agentName = "Environmental Conditions Agent",
            role = "Monsoon, Rural Fog & Night Glare",
            objectiveScore = envScore,
            status = scoreToSeverity(envScore),
            findings = listOf(
                "Weather: ${params.weather.label} (friction ${(params.weather.frictionFactor * 100).toInt()}%, visibility ${(params.weather.visibilityFactor * 100).toInt()}%).",
                "Low-visibility conflict multiplier is ${"%.2f".format(params.weather.conflictMultiplier)}x vs clear daylight."
            ),
            evidence = listOf("Dark/Fog conflicts: ${surrogate.conflicts.count { it.weather == WeatherCondition.FOG || it.weather == WeatherCondition.NIGHT_LOW_LIGHT || it.weather == WeatherCondition.HEAVY_RAIN }}"),
            recommendations = listOf(
                "Deploy solar amber fog delineators at Jadcherla curve (SP-11).",
                "Restore anti-skid drainage along Thimmapur→Shadnagar (SP-12)."
            ),
            assumptions = "Weather regime held uniform during paired comparisons.",
            uncertaintyPct = 7.2,
            conflictsWith = listOf("Economic Feasibility Agent (seasonal fog upgrades underutilized in summer)")
        )

        // Agent 6: Economic Feasibility Agent
        val budget = optimization?.budgetLakhs ?: 10.0
        val spent = optimization?.recommended?.totalCostLakhs ?: 0.0
        val econScore = (optimization?.recommended?.expectedRiskReductionPct?.times(2.6) ?: 55.0).coerceIn(30.0, 95.0)
        val a6 = AgentFinding(
            agentId = "AG-06",
            agentName = "Economic Feasibility Agent",
            role = "INR Lakh Cost-Benefit & Maintenance",
            objectiveScore = econScore,
            status = scoreToSeverity(econScore),
            findings = listOf(
                "Optimal Knapsack allocates ₹${"%.1f".format(spent)}L of ₹${"%.1f".format(budget)}L (${((spent / budget.coerceAtLeast(0.1)) * 100).toInt()}% utilized).",
                "Remaining reserve: ₹${"%.1f".format(budget - spent)}L for signage/reflector upkeep."
            ),
            evidence = listOf("Illustrative risk reduction: ${"%.1f".format(optimization?.recommended?.expectedRiskReductionPct ?: 0.0)}%"),
            recommendations = listOf(
                "Prioritize quick-win signage & solar lighting (SP-02, SP-04, SP-06) before civil tapers.",
                "Retain maintenance contingency for monsoon markings."
            ),
            assumptions = "All costs in INR lakhs are illustrative prototype estimates.",
            uncertaintyPct = 9.4,
            conflictsWith = listOf("Rural Infrastructure Agent (favors lower-cost speed feedback over full resurfacing)")
        )

        // Agent 7: Policy Compliance Agent
        val complianceScore = (avgCross * 40.0 + avgLight * 30.0 + (if (hospitalInts.isNotEmpty()) 20.0 else 10.0)).coerceIn(32.0, 94.0)
        val a7 = AgentFinding(
            agentId = "AG-07",
            agentName = "Policy Compliance Agent",
            role = "Posted vs Context Speed Governance",
            objectiveScore = complianceScore,
            status = scoreToSeverity(complianceScore),
            findings = listOf(
                "Posted limits range 35–80 km/h; advisory context risk exceeds posted safety margin at ${intersections.count { it.avgObservedSpeedKmh > it.postedSpeedKmh }}/5 nodes.",
                "Advisory-only tool: zero direct signal or vehicle control."
            ),
            evidence = listOf("School/hospital proximity flags: ${(schoolInts + hospitalInts).distinctBy { it.id }.size}/5 corridor nodes"),
            recommendations = listOf(
                "Ensure legally posted speed transition boards match physical village gateways.",
                "Require certified road safety engineer audit prior to construction."
            ),
            assumptions = "No unverified statutory citations assumed; internal evaluation rubric only.",
            uncertaintyPct = 4.2,
            conflictsWith = listOf("Speed Safety Agent (cautions against recommending unofficial legal limits)")
        )

        // Agent 8: Uncertainty & Validation Agent
        val valScore = (86.0 - (params.weather.conflictMultiplier - 1.0) * 18.0).coerceIn(36.0, 88.0)
        val a8 = AgentFinding(
            agentId = "AG-08",
            agentName = "Uncertainty & Validation Agent",
            role = "Data Provenance & Calibration Bounds",
            objectiveScore = valScore,
            status = scoreToSeverity(valScore),
            findings = listOf(
                "100% synthetic NH-44 rural demonstration dataset; real radar speed counts pending.",
                "Bootstrap interval widens under ${params.weather.label} extremes."
            ),
            evidence = listOf("Reproducible seed=${params.seed}", "No fabricated accuracy claims"),
            recommendations = listOf(
                "Interpret simulated reductions as comparative prioritizations only.",
                "Calibrate speed SD against field ANPR/radar loop counts before deployment."
            ),
            assumptions = "Corridor errors may correlate across adjacent highway segments.",
            uncertaintyPct = 10.8,
            conflictsWith = listOf("Decision Orchestrator (warns against single-point risk ranking)")
        )

        // Agent 9: Decision Orchestrator
        val others = listOf(a1, a2, a3, a4, a5, a6, a7, a8)
        val composite = others.map { it.objectiveScore }.average()
        val a9 = AgentFinding(
            agentId = "AG-09",
            agentName = "Decision Orchestrator",
            role = "Balanced Rural Speed Governance",
            objectiveScore = composite,
            status = scoreToSeverity(composite),
            findings = listOf(
                "Balanced corridor score ${"%.1f".format(composite)}/100 across 8 specialist agents.",
                "Core trade-off: Speed Safety (${a1.objectiveScore.toInt()}) vs Freight Efficiency (${a4.objectiveScore.toInt()})."
            ),
            evidence = listOf("Priority hotspot: ${worstInt.name} (${worstInt.zoneType})", "Optimal bundle size: ${optimization?.recommended?.selectedInterventions?.size ?: 0}"),
            recommendations = listOf(
                "Combine SP-01 (Village Gateway) + SP-02 (Radar Feedback) + SP-04 (Agri LED) for high safety ROI.",
                "Export dossier via Reports & Analytics for stakeholder review."
            ),
            assumptions = "Equal-weight consensus across specialist agents.",
            uncertaintyPct = others.map { it.uncertaintyPct }.average(),
            conflictsWith = listOf("Mediates 3 active safety vs efficiency vs budget tensions")
        )

        return others + a9
    }

    private fun scoreToSeverity(score: Double): RiskSeverity = when {
        score >= 76 -> RiskSeverity.LOW
        score >= 60 -> RiskSeverity.MODERATE
        score >= 45 -> RiskSeverity.HIGH
        else -> RiskSeverity.CRITICAL
    }
}
