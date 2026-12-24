package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class AppDestination(
    val route: String,
    val title: String,
    val shortTitle: String,
    val section: String
) {
    COMMAND_CENTER("command_center", "Highway Command Center", "Command", "OPERATIONS"),
    GIS_MAP("gis_map", "Live GIS Command Map", "GIS Map", "OPERATIONS"),
    DIGITAL_TWIN("digital_twin", "Rural Digital Twin Studio", "Twin Studio", "OPERATIONS"),
    SPEED_TRANSITION("speed_transition", "Speed Transition Intelligence", "Transitions", "SPEED & DISCOVERY"),
    AUTONOMOUS_DISCOVERY("auto_discovery", "Autonomous Discovery Engine", "Auto Discovery", "SPEED & DISCOVERY"),
    COUNTERFACTUAL("counterfactual", "Counterfactual Simulator", "Counterfactual", "SPEED & DISCOVERY"),
    NEAR_MISS("near_miss", "Speed & Near-Miss Intel", "Near-Miss", "AI & CAUSAL"),
    CAUSAL_LAB("causal_lab", "Causal Discovery Lab", "Causal Lab", "AI & CAUSAL"),
    MULTI_AGENT("multi_agent", "Multi-Agent Intelligence", "Agents (9)", "AI & CAUSAL"),
    GRAPH_RISK("graph_risk", "Corridor Risk Graph", "Graph Risk", "AI & CAUSAL"),
    EVIDENCE_EXPLORER("evidence_explorer", "Evidence Explorer", "Evidence", "AI & CAUSAL"),
    WEATHER_INTEL("weather_intel", "Weather Intelligence", "Weather", "REAL-WORLD INTEL"),
    VIRTUAL_V2X("virtual_v2x", "Virtual V2X Lab", "V2X Lab", "REAL-WORLD INTEL"),
    SATELLITE_OBS("satellite_obs", "Satellite Observatory", "Satellite", "REAL-WORLD INTEL"),
    AR_INFRA("ar_infra", "AR Infrastructure Studio", "AR / 3D", "REAL-WORLD INTEL"),
    ROAD_USER_EQUITY("vru_equity", "Road User Equity", "Equity", "EQUITY & CITIZEN"),
    CITIZEN_INTEL("citizen_intel", "Citizen Intelligence", "Citizen", "EQUITY & CITIZEN"),
    POLICY_IMPACT("policy_impact", "Speed Policy Analyzer", "Policies", "EQUITY & CITIZEN"),
    BUDGET_OPTIMIZATION("budget_opt", "Budget Optimization", "Budget Opt", "EQUITY & CITIZEN"),
    TIME_MACHINE("time_machine", "Digital Twin Time Machine", "Time Machine", "LEARNING & SYSTEM"),
    FEDERATED_LEARNING("federated_learning", "Federated Learning Lab", "Fed Learning", "LEARNING & SYSTEM"),
    POST_INTERVENTION("post_intervention", "Post-Intervention Learning", "Post-Learn", "LEARNING & SYSTEM"),
    UNCERTAINTY("uncertainty", "Uncertainty Observatory", "Uncertainty", "LEARNING & SYSTEM"),
    INFRASTRUCTURE_AUDIT("infra_audit", "Rural Infra Audit", "Infra Audit", "LEARNING & SYSTEM"),
    AI_ASSISTANT("ai_assistant", "AI Research Assistant", "AI Assistant", "LEARNING & SYSTEM"),
    REPORTS("reports", "Reports & Analytics", "Reports", "LEARNING & SYSTEM"),
    DATASET_MGMT("dataset_mgmt", "Dataset Management", "Datasets", "LEARNING & SYSTEM"),
    SETTINGS("settings", "System Settings", "Settings", "LEARNING & SYSTEM"),
    PORTAL_AUTH("portal_auth", "Portals & Access", "Portals", "PORTALS & ACCESS"),
    DRIVER_PORTAL("driver_portal", "Driver Safety Companion", "Driver Mode", "PORTALS & ACCESS"),
    ADVISORY_BOARDS("advisory_boards", "Smart Advisory Boards", "Advisory Signs", "CORRIDOR OPERATIONS"),
    GOLDEN_HOUR("golden_hour", "Golden Hour Access", "Golden Hour", "CORRIDOR OPERATIONS"),
    SCHOOL_ZONES("school_zones", "School Zone Safety", "School Zones", "CORRIDOR OPERATIONS"),
    ANIMAL_CROSSING("animal_crossing", "Animal Crossing Intel", "Wildlife", "CORRIDOR OPERATIONS"),
    REST_FACILITIES("rest_facilities", "Rest & Fatigue Planning", "Rest Areas", "CORRIDOR OPERATIONS"),
    INFRA_PASSPORT("infra_passport", "Infra Health Passport", "Passport", "GOVERNANCE"),
    ACTION_TRACKING("action_tracking", "Gov Action Tracker", "Action Board", "GOVERNANCE"),
    SOCIOECONOMIC("socioeconomic", "Socioeconomic CBA", "CBA / NPV", "GOVERNANCE")
}

enum class RiskSeverity(val label: String) {
    LOW("Low"),
    MODERATE("Moderate"),
    HIGH("High"),
    CRITICAL("Critical")
}

enum class WeatherCondition(
    val label: String,
    val frictionFactor: Double,
    val visibilityFactor: Double,
    val conflictMultiplier: Double
) {
    CLEAR("Clear Day", 1.0, 1.0, 1.0),
    OVERCAST("Overcast", 0.94, 0.90, 1.08),
    RAIN("Light Rain", 0.78, 0.72, 1.36),
    HEAVY_RAIN("Heavy Monsoon", 0.60, 0.48, 1.78),
    FOG("Rural Fog", 0.86, 0.40, 1.66),
    NIGHT_LOW_LIGHT("Dark Highway", 0.91, 0.46, 1.58)
}

enum class RoadCategory(val label: String) {
    ALL("All Corridors"),
    ARTERIAL("National Hwy"),
    COLLECTOR("Village Approach"),
    URBAN_LOCAL("Agri Access")
}

enum class TimeRange(val label: String, val multiplier: Double) {
    H24("24 Hours", 0.34),
    D7("7 Days", 0.70),
    D30("30 Days", 1.0),
    Q1("90 Days", 2.35)
}

data class CommandFilterState(
    val stateName: String = "Telangana",
    val district: String = "NH-44 Rural Stretch",
    val roadCategory: RoadCategory = RoadCategory.ALL,
    val timeRange: TimeRange = TimeRange.D30,
    val weather: WeatherCondition? = null,
    val severity: RiskSeverity? = null,
    val datasetType: String = "Synthetic Rural Highway"
)

data class Intersection(
    val id: String,
    val name: String,
    val district: String,
    val state: String,
    val zoneType: String = "Rural Junction", // "Village Approach", "Rural Junction", "Bus Stop", "Agri Access", "Market Crossing"
    val lat: Double,
    val lon: Double,
    val x: Float,
    val y: Float,
    val signalCycleSec: Int,
    val greenPhaseNS: Int,
    val greenPhaseEW: Int,
    val postedSpeedKmh: Int = 60,
    val avgObservedSpeedKmh: Double = 58.0,
    val speedStdDevKmh: Double = 16.5,
    val crossingQuality: Double,
    val lightingScore: Double,
    val drainageScore: Double,
    val pedestrianVolumePerHr: Int,
    val vehicleVolumePerHr: Int,
    val nearSchool: Boolean,
    val nearHospital: Boolean,
    val baselineRisk: Double,
    val infrastructureDeficiencies: List<String>
) {
    val severity: RiskSeverity
        get() = when {
            baselineRisk >= 75 -> RiskSeverity.CRITICAL
            baselineRisk >= 58 -> RiskSeverity.HIGH
            baselineRisk >= 38 -> RiskSeverity.MODERATE
            else -> RiskSeverity.LOW
        }
}

data class RoadSegment(
    val id: String,
    val name: String,
    val fromId: String,
    val toId: String,
    val category: RoadCategory,
    val lengthMeters: Double,
    val lanes: Int,
    val speedLimitKmh: Int,
    val avgSpeedKmh: Double = 55.0,
    val speedStdDevKmh: Double = 15.0,
    val surfaceQuality: Double,
    val lightingScore: Double,
    val drainageScore: Double,
    val pedestrianExposure: Double,
    val baseTrafficFlow: Int,
    val hasFootpath: Boolean,
    val hasCycleLane: Boolean,
    val riskScore: Double,
    val deficienciesCount: Int
) {
    val severity: RiskSeverity
        get() = when {
            riskScore >= 75 -> RiskSeverity.CRITICAL
            riskScore >= 58 -> RiskSeverity.HIGH
            riskScore >= 38 -> RiskSeverity.MODERATE
            else -> RiskSeverity.LOW
        }
}

enum class AgentType(val label: String, val speedMultiplier: Float) {
    CAR("Car", 1.15f),
    MOTORCYCLE("Motorcycle", 1.05f),
    TRUCK("Truck", 0.72f),
    BUS("Bus", 0.80f),
    TRACTOR("Tractor", 0.36f),
    CYCLIST("Cyclist", 0.28f),
    PEDESTRIAN("Pedestrian", 0.14f)
}

data class TrajectoryRecord(
    val id: String,
    val agentType: AgentType,
    val segmentId: String,
    val intersectionId: String,
    val timestampSec: Double,
    val x: Float,
    val y: Float,
    val speedMs: Double,
    val accelMs2: Double,
    val headingDeg: Double
)

data class ConflictEvent(
    val id: String,
    val intersectionId: String,
    val segmentId: String,
    val x: Float,
    val y: Float,
    val ttcSec: Double,
    val petSec: Double,
    val dracMs2: Double,
    val speedDiffKmh: Double = 24.0,
    val conflictType: String,
    val weather: WeatherCondition,
    val hourOfDay: Int,
    val severity: RiskSeverity
)

data class ContextSpeedAssessment(
    val locationId: String,
    val locationName: String,
    val zoneType: String,
    val postedSpeedLimitKmh: Int,
    val observedMeanSpeedKmh: Double,
    val speedDispersionKmh: Double,
    val relativeSpeedRiskIndex: Double, // 0..100
    val severity: RiskSeverity,
    val contextFactors: List<Pair<String, Double>>,
    val advisoryConsideration: String,
    val uncertaintyStdPct: Double,
    val legalVsSafetyNote: String
)

data class Intervention(
    val id: String,
    val title: String,
    val category: String,
    val targetId: String,
    val targetName: String,
    val costLakhs: Double,
    val maintenanceAnnualLakhs: Double,
    val durationWeeks: Int,
    val usersAffectedDaily: Int,
    val safetyRiskReductionPct: Double,
    val delayChangeSec: Double,
    val pedestrianAccessGain: Double,
    val conflictReductionPct: Double,
    val speedVarianceReductionPct: Double = 10.0,
    val lightingBoost: Double = 0.0,
    val surfaceBoost: Double = 0.0,
    val crossingBoost: Double = 0.0,
    val signalBoost: Double = 0.0,
    val transitBoost: Double = 0.0,
    val uncertaintyStdPct: Double = 4.5,
    val equityScore: Double = 72.0,
    val complexityScore: Double = 42.0,
    val description: String
)

data class SimulationParams(
    val seed: Long = 42L,
    val trafficVolumeFactor: Double = 1.0,
    val pedestrianVolumeFactor: Double = 1.0,
    val weather: WeatherCondition = WeatherCondition.CLEAR,
    val greenPhaseOffsetSec: Int = 0,
    val speedMultiplier: Double = 1.0,
    val appliedInterventionIds: Set<String> = emptySet(),
    val isIsometric3D: Boolean = false
)

data class LiveVehicleAgent(
    val id: Int,
    val type: AgentType,
    val segmentId: String,
    val progress: Float,
    val laneOffset: Float,
    val speedFactor: Float,
    val isWaiting: Boolean,
    val x: Float,
    val y: Float,
    val headingRad: Float
)

data class SignalState(
    val intersectionId: String,
    val nsGreen: Boolean,
    val amber: Boolean,
    val remainingSec: Int
)

data class SimulationMetrics(
    val seed: Long,
    val highwayLengthKm: Double = 18.6,
    val avgVehicleDelaySec: Double,
    val throughputVehPerHr: Int,
    val avgQueueLength: Double,
    val maxQueueLength: Int,
    val pedestrianWaitSec: Double,
    val speedDispersionKmh: Double = 16.4,
    val speedRiskIndex: Double = 64.0,
    val heavyAgriMixPct: Double = 32.5,
    val simulatedConflicts: Int,
    val criticalConflicts: Int,
    val accessibilityIndex: Double,
    val relativeSafetyRisk: Double,
    val networkSafetyIndex: Double,
    val avgTtcSec: Double,
    val avgPetSec: Double
)

data class TimeSeriesPoint(
    val tick: Int,
    val label: String,
    val riskIndex: Double,
    val conflicts: Int,
    val avgDelay: Double,
    val queueLength: Double
)

data class LiveSimulationSnapshot(
    val simTimeSec: Double = 0.0,
    val isRunning: Boolean = false,
    val vehicles: List<LiveVehicleAgent> = emptyList(),
    val signals: Map<String, SignalState> = emptyMap(),
    val activeConflictPoints: List<Pair<Float, Float>> = emptyList(),
    val metrics: SimulationMetrics? = null,
    val timeline: List<TimeSeriesPoint> = emptyList()
)

data class CausalNode(
    val id: String,
    val label: String,
    val x: Float,
    val y: Float,
    val category: String
)

data class CausalEdge(
    val from: String,
    val to: String,
    val weight: Double,
    val enabled: Boolean = true
)

data class CausalEstimate(
    val treatmentId: String,
    val outcomeId: String,
    val adjustedSet: List<String>,
    val observationalCorr: Double,
    val backdoorAteEstimate: Double,
    val ciLow: Double,
    val ciHigh: Double,
    val sensitivityGamma: List<Pair<Double, Double>>,
    val confoundingDetected: List<String>,
    val assumptions: List<String>,
    val warningNote: String
)

data class CounterfactualComparison(
    val scenarioName: String,
    val interventionIds: List<String>,
    val seedsUsed: List<Long>,
    val baseline: SimulationMetrics,
    val counterfactual: SimulationMetrics,
    val riskDeltaMean: Double,
    val riskDeltaCiLow: Double,
    val riskDeltaCiHigh: Double,
    val conflictReductionPct: Double,
    val delayDeltaSec: Double,
    val accessibilityDelta: Double,
    val estimatedCostLakhs: Double,
    val unintendedConsequences: List<String>,
    val assumptions: List<String>,
    val recommendation: String,
    val pairedSeedResults: List<Pair<Long, Pair<Double, Double>>>
)

data class AgentFinding(
    val agentId: String,
    val agentName: String,
    val role: String,
    val objectiveScore: Double,
    val status: RiskSeverity,
    val findings: List<String>,
    val evidence: List<String>,
    val recommendations: List<String>,
    val assumptions: String,
    val uncertaintyPct: Double,
    val conflictsWith: List<String>
)

data class GraphNodeAnalysis(
    val nodeId: String,
    val label: String,
    val degreeCentrality: Double,
    val betweennessCentrality: Double,
    val pageRankRisk: Double,
    val heuristicRisk: Double,
    val messagePassingGnnBaselineRisk: Double,
    val communityId: Int,
    val emergencyAccessScore: Double
)

data class PolicyEvaluation(
    val id: String,
    val name: String,
    val category: String,
    val scope: String,
    val budgetLakhs: Double,
    val durationWeeks: Int,
    val safetyScore: Double,
    val efficiencyScore: Double,
    val pedestrianScore: Double,
    val environmentScore: Double,
    val economicScore: Double,
    val complexityScore: Double,
    val equityScore: Double,
    val compositeScore: Double,
    val uncertaintyPct: Double,
    val notes: String,
    val evidenceRef: String
)

data class OptimizationWeights(
    val safety: Double = 0.40,
    val accessibility: Double = 0.20,
    val usersAffected: Double = 0.15,
    val lowDelayPenalty: Double = 0.15,
    val lowUncertainty: Double = 0.10
)

data class OptimizationPortfolio(
    val name: String,
    val method: String,
    val selectedInterventions: List<Intervention>,
    val totalCostLakhs: Double,
    val remainingBudgetLakhs: Double,
    val totalSafetyBenefitScore: Double,
    val expectedRiskReductionPct: Double,
    val accessibilityGain: Double,
    val avgDelayDelta: Double,
    val weightedUtility: Double
)

data class ParetoPoint(
    val label: String,
    val costLakhs: Double,
    val safetyBenefit: Double,
    val delayDelta: Double,
    val isOptimal: Boolean,
    val interventionCount: Int
)

data class OptimizationResult(
    val budgetLakhs: Double,
    val recommended: OptimizationPortfolio,
    val alternatives: List<OptimizationPortfolio>,
    val paretoFrontier: List<ParetoPoint>,
    val executionTimeMs: Long,
    val methodSummary: String
)

data class UncertaintyReport(
    val dataCompletenessPct: Double,
    val missingFieldsSummary: List<Pair<String, Double>>,
    val bootstrapMeanRisk: Double,
    val bootstrapCiLow: Double,
    val bootstrapCiHigh: Double,
    val bootstrapStdDev: Double,
    val bootstrapSamples: List<Double>,
    val distributionShiftScore: Double,
    val shiftStatus: String,
    val baselineModelPrecision: Double,
    val baselineModelRecall: Double,
    val baselineModelF1: Double,
    val baselineModelRocAuc: Double,
    val brierCalibrationScore: Double,
    val validationNote: String,
    val limitations: List<String>
)

data class AuditDocumentResult(
    val fileName: String,
    val fileSizeBytes: Long,
    val summary: String,
    val safetyConcerns: List<AuditEvidenceItem>,
    val missingInformation: List<String>,
    val followUpActions: List<String>,
    val extractedSectionsCount: Int,
    val usedGeminiAi: Boolean,
    val evidenceWarning: String? = null
)

data class AuditEvidenceItem(
    val topic: String,
    val severity: RiskSeverity,
    val finding: String,
    val pageRef: String,
    val complianceStatus: ComplianceClassification = ComplianceClassification.POTENTIAL_ISSUE
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMs: Long,
    val sourceLabel: String = "Local Query Engine"
)

data class DatasetSummary(
    val name: String,
    val type: String,
    val recordCount: Int,
    val provenance: String,
    val completenessPct: Double,
    val lastUpdated: String
)

data class DemoStep(
    val index: Int,
    val title: String,
    val detail: String,
    val destination: AppDestination,
    val completed: Boolean = false
)

data class RiskContribution(
    val factor: String,
    val contributionPct: Double
)

fun RiskSeverity.color(
    low: Color,
    moderate: Color,
    high: Color,
    critical: Color
): Color = when (this) {
    RiskSeverity.LOW -> low
    RiskSeverity.MODERATE -> moderate
    RiskSeverity.HIGH -> high
    RiskSeverity.CRITICAL -> critical
}
