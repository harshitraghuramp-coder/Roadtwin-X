package com.example.data.model

enum class PortalType(val label: String, val subtitle: String) {
    GOVERNMENT("Government & Authority Portal", "Engineers, inspectors, traffic authorities & administrators"),
    DRIVER("Driver Portal", "Pre-trip & passenger-safe corridor advisories"),
    CITIZEN("Citizen Portal", "Multilingual hazard reporting & status tracking")
}

enum class UserRole(
    val label: String,
    val portal: PortalType,
    val isPrivileged: Boolean,
    val canApproveProjects: Boolean,
    val canManageBoards: Boolean
) {
    ADMIN("Administrator", PortalType.GOVERNMENT, true, true, true),
    GOV_AUTHORITY("Government Authority", PortalType.GOVERNMENT, true, true, true),
    TRANSPORT_ENGINEER("Transportation Engineer", PortalType.GOVERNMENT, true, false, true),
    INFRA_INSPECTOR("Infrastructure Inspector", PortalType.GOVERNMENT, true, false, false),
    DRIVER("Driver", PortalType.DRIVER, false, false, false),
    CITIZEN("Citizen", PortalType.CITIZEN, false, false, false)
}

data class AuthenticatedSession(
    val userId: String,
    val displayName: String,
    val email: String,
    val role: UserRole,
    val portal: PortalType,
    val isDemoAccount: Boolean,
    val localOnlyNotice: String = "Local on-device session (production deployment requires server-side Auth & RBAC)."
)

enum class AdvisoryBoardType(val label: String) {
    WEATHER("Weather Warning"),
    MAINTENANCE("Road Maintenance"),
    SPEED_ADVISORY("Speed Advisory"),
    CLOSURE("Lane Closure"),
    EMERGENCY("Emergency Notice")
}

enum class AdvisoryBoardStatus(val label: String) {
    DRAFT("Draft"),
    SCHEDULED("Scheduled"),
    ACTIVE("Active (Virtual)"),
    ARCHIVED("Archived")
}

data class GoldenHourFacility(
    val id: String,
    val name: String,
    val facilityType: String, // "Trauma Care", "District Hospital", "PHC", "Ambulance Base"
    val lat: Double,
    val lon: Double,
    val nearestSegmentName: String,
    val distanceKm: Double,
    val estimatedTravelMin: Int, // Heuristic road estimate, NOT actual ambulance dispatch time
    val hasEmergencyCare: Boolean,
    val sourceLabel: String
)

data class GoldenHourSegmentGap(
    val segmentId: String,
    val segmentName: String,
    val nearestFacilityName: String,
    val estimatedMin: Int,
    val withinGoldenHour: Boolean,
    val severity: RiskSeverity,
    val recommendation: String
)

data class GoldenHourReport(
    val corridorLabel: String,
    val facilities: List<GoldenHourFacility>,
    val segmentGaps: List<GoldenHourSegmentGap>,
    val avgEstimatedMinutes: Double,
    val maxEstimatedMinutes: Int,
    val pctWithin30Min: Double,
    val pctWithin60Min: Double,
    val disclaimer: String
)

data class AnimalCrossingCluster(
    val clusterId: String,
    val speciesSummary: String,
    val reportCount: Int,
    val verifiedCount: Int,
    val centerLat: Double,
    val centerLon: Double,
    val seasonalContext: String,
    val riskSeverity: RiskSeverity,
    val proposal: String
)

data class SchoolZoneAssessment(
    val id: String,
    val schoolName: String,
    val corridorNode: String,
    val distanceFromHighwayM: Int,
    val crossingScore: Int,      // 0..100
    val footpathScore: Int,      // 0..100
    val lightingScore: Int,      // 0..100
    val accessibilityScore: Int, // 0..100
    val compositeScore: Int,     // 0..100
    val severity: RiskSeverity,
    val deficiencies: List<String>,
    val proposedUpgrades: List<String>,
    val illustrativeCostLakhs: Double,
    val privacyNote: String = "Facility-level infrastructure review only; zero student identities or tracking."
)

data class RestFacility(
    val id: String,
    val name: String,
    val facilityType: String, // "Rest Area", "Truck Parking", "Fuel Station", "Food Plaza", "Public Toilets"
    val kmMarker: Double,
    val lat: Double,
    val lon: Double,
    val hasParking: Boolean,
    val hasToilets: Boolean,
    val hasWaterFood: Boolean,
    val hasFuel: Boolean,
    val hasLighting: Boolean,
    val sourceLabel: String
)

data class RestCoverageReport(
    val corridorLengthKm: Double,
    val facilities: List<RestFacility>,
    val maxGapKm: Double,
    val avgGapKm: Double,
    val gapZones: List<String>,
    val planningRecommendations: List<String>,
    val disclaimer: String = "Infrastructure spacing & amenity planning only — does not diagnose driver fatigue."
)

enum class ComplianceClassification(val label: String) {
    SUPPORTS_COMPLIANCE("Evidence supports compliance"),
    POTENTIAL_ISSUE("Potential issue requiring review"),
    INSUFFICIENT_EVIDENCE("Insufficient evidence"),
    NOT_APPLICABLE("Not applicable")
}

enum class ProjectStatus(val label: String, val stepNumber: Int) {
    PROPOSED("Proposed", 1),
    TECHNICAL_REVIEW("Under technical review", 2),
    APPROVED("Approved", 3),
    BUDGET_ALLOCATED("Budget allocated", 4),
    IMPLEMENTATION("Implementation in progress", 5),
    INSPECTION_PENDING("Inspection pending", 6),
    COMPLETED("Completed", 7),
    POST_EVALUATION("Post-intervention evaluation", 8)
}

data class SocioeconomicInputs(
    val capitalCostLakhs: Double = 10.0,
    val annualMaintenanceLakhs: Double = 1.2,
    val horizonYears: Int = 10,
    val discountRatePct: Double = 7.0,
    val annualSafetyValueProxyLakhs: Double = 4.0,
    val annualAccessMedicalBenefitLakhs: Double = 1.8,
    val annualTravelTimeChangeLakhs: Double = -0.35
)

data class SensitivityScenario(
    val label: String,
    val benefitMultiplier: Double,
    val costMultiplier: Double,
    val npvLakhs: Double,
    val bcr: Double
)

data class SocioeconomicResult(
    val inputs: SocioeconomicInputs,
    val pvCostsLakhs: Double,
    val pvBenefitsLakhs: Double,
    val npvLakhs: Double,
    val benefitCostRatio: Double,
    val paybackYears: Double?,
    val sensitivityScenarios: List<SensitivityScenario>,
    val annualNetCashFlows: List<Pair<String, Double>>,
    val disclaimer: String
)
