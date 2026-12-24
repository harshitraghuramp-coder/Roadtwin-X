package com.example.data.model

// --- 1. Rural Speed Transition Intelligence ---
data class SpeedTransitionZone(
    val id: String,
    val title: String,
    val fromContext: String,
    val toContext: String,
    val fromSpeedKmh: Int,
    val toAdvisorySpeedKmh: Int,
    val lat: Double,
    val lon: Double,
    val relativeRiskIndex: Double,
    val severity: RiskSeverity,
    val factors: List<String>,
    val recommendedCategories: List<String>,
    val dataLimitations: String,
    val provenance: DataProvenance
)

// --- 2. Virtual V2X Communication Network ---
data class V2xConfig(
    val enabled: Boolean = true,
    val rsuSpacingMeters: Int = 1500,
    val packetLatencyMs: Int = 65,
    val reliabilityPct: Double = 94.0,
    val connectedVehiclePct: Double = 55.0
)

data class V2xNotification(
    val id: String,
    val type: String, // "V2V", "V2I", "WEATHER", "VRU"
    val message: String,
    val latencyMs: Int,
    val delivered: Boolean,
    val locationLabel: String
)

data class V2xSimulationResult(
    val config: V2xConfig,
    val baselineRisk: Double,
    val v2xRisk: Double,
    val baselineConflicts: Int,
    val v2xConflicts: Int,
    val avgDelayDeltaSec: Double,
    val messageDeliveryRatePct: Double,
    val effectiveWarningLeadSec: Double,
    val rsuCount: Int,
    val sampleNotifications: List<V2xNotification>
)

// --- 3. Predictive Weather Risk Intelligence ---
data class WeatherForecastPoint(
    val hourLabel: String,
    val temperatureC: Double,
    val precipitationMm: Double,
    val precipProbPct: Int,
    val windKmh: Double,
    val visibilityKm: Double?,
    val weatherCode: Int,
    val relativeRiskIndex: Double,
    val isForecast: Boolean = true
)

data class WeatherIntelligenceReport(
    val corridorLabel: String,
    val current: GisWeatherObservation?,
    val hourlyForecast: List<WeatherForecastPoint>,
    val scenarioComparison: List<Pair<String, Double>>, // weather scenario -> risk
    val peakRiskHour: String,
    val peakRiskValue: Double,
    val uncertaintyPct: Double,
    val freshnessLabel: String,
    val sourceNote: String
)

// --- 4. Satellite-Based Infrastructure Intelligence ---
data class SatelliteChangeReport(
    val id: String,
    val areaName: String,
    val sourceLabel: String,
    val resolutionMeters: Double,
    val builtUpDeltaPct: Double,
    val vegetationDeltaPct: Double,
    val brightnessMean: Double,
    val changeIndex: Double,
    val zonesFlagged: List<String>,
    val analyzedCustomImage: Boolean,
    val limitationNote: String
)

// --- 5. AR / 3D Infrastructure Preview ---
data class ArSceneConfig(
    val afterMode: Boolean = true,
    val showGateway: Boolean = true,
    val showSpeedFeedback: Boolean = true,
    val showCrossing: Boolean = true,
    val showLighting: Boolean = true,
    val showBusShelter: Boolean = false,
    val showRumbleStrips: Boolean = true,
    val lightingCondition: String = "DAY", // "DAY", "DUSK", "FOG"
    val cameraPreset: String = "DRIVER" // "DRIVER", "OVERHEAD", "SIDE", "GATE"
)

// --- 6. Digital Twin Time Machine ---
data class TimeMachineComparison(
    val snapshotAName: String,
    val snapshotBName: String,
    val riskDelta: Double,
    val speedRiskDelta: Double,
    val conflictsDelta: Int,
    val equityDelta: Double,
    val notes: String
)

// --- 7. Vulnerable Road User Equity Index ---
data class VruEquityWeights(
    val accessibility: Double = 0.25,
    val crossingAvailability: Double = 0.20,
    val waitTime: Double = 0.15,
    val infraAccessibility: Double = 0.15,
    val transitAccess: Double = 0.10,
    val simulatedSafety: Double = 0.15
)

data class VruGroupScorecard(
    val groupName: String,
    val baselineScore: Double,
    val withInterventionsScore: Double,
    val delta: Double,
    val keyNeed: String,
    val waitTimeSec: Double
)

data class VruEquityReport(
    val compositeBaseline: Double,
    val compositeWithInterventions: Double,
    val weights: VruEquityWeights,
    val groupScorecards: List<VruGroupScorecard>,
    val policyTradeoffs: List<String>,
    val recommendations: List<String>
)

// --- 8. Multilingual Citizen Intelligence ---
enum class CitizenLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी"),
    TELUGU("te", "తెలుగు"),
    ODIA("or", "ଓଡ଼ିଆ")
}

enum class CitizenReportStatus(val label: String) {
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under Review"),
    VERIFIED("Verified"),
    ASSIGNED("Assigned"),
    RESOLVED("Resolved")
}

data class CitizenClusterSummary(
    val clusterId: String,
    val centerLat: Double,
    val centerLon: Double,
    val reportCount: Int,
    val topCategory: String
)

// --- 9. Federated Highway Learning ---
data class FederatedNodeStatus(
    val nodeId: String,
    val organizationName: String,
    val region: String,
    val sampleCount: Int,
    val localAuc: Double,
    val globalAuc: Double,
    val localLoss: Double,
    val heavyMixSharePct: Double
)

data class FederatedRoundResult(
    val roundNumber: Int,
    val globalLoss: Double,
    val globalAuc: Double,
    val meanLocalAuc: Double,
    val nodeStatuses: List<FederatedNodeStatus>,
    val communicationMb: Double
)

// --- 10. Autonomous Intervention Discovery Engine ---
data class DiscoveredPortfolio(
    val rank: Int,
    val name: String,
    val interventionIds: List<String>,
    val interventions: List<Intervention>,
    val totalCostLakhs: Double,
    val maintenanceAnnualLakhs: Double,
    val safetyGainPct: Double,
    val delayDeltaSec: Double,
    val accessibilityGain: Double,
    val uncertaintyPct: Double,
    val fitnessScore: Double,
    val rationale: String
)

data class AutonomousDiscoveryResult(
    val budgetLakhs: Double,
    val generationsRun: Int,
    val populationSize: Int,
    val evaluationsCount: Int,
    val executionTimeMs: Long,
    val topPortfolios: List<DiscoveredPortfolio>,
    val paretoPoints: List<ParetoPoint>,
    val generationBestFitness: List<Double>,
    val advisoryDisclaimer: String
)

// --- 11. Explainable Evidence Chain ---
data class EvidenceNode(
    val id: String,
    val label: String,
    val layer: String, // "DATA", "MODEL", "CAUSAL", "SIM", "AGENT", "RECOMMENDATION"
    val x: Float,
    val y: Float,
    val detail: String,
    val provenance: DataProvenance,
    val versionOrDate: String
)

data class EvidenceLink(
    val fromId: String,
    val toId: String,
    val relation: String
)

data class EvidenceChainReport(
    val nodes: List<EvidenceNode>,
    val links: List<EvidenceLink>,
    val completenessPct: Double,
    val qualityGrade: String,
    val assumptionsSummary: List<String>
)

// --- 12. Post-Intervention Learning Engine ---
data class PostInterventionSummary(
    val modelVersion: String,
    val recordCount: Int,
    val meanPredictedReductionPct: Double,
    val meanObservedReductionPct: Double,
    val rmsePct: Double,
    val biasPct: Double,
    val driftScore: Double,
    val driftStatus: String,
    val recalibrationNeeded: Boolean,
    val recommendation: String
)
