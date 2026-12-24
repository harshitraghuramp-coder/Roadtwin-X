package com.example.data.model

enum class GisLayerMode(val id: String, val label: String, val attribution: String) {
    STREET(
        "street",
        "Street",
        "© OpenStreetMap contributors (ODbL)"
    ),
    SATELLITE(
        "satellite",
        "Satellite",
        "Imagery © Esri, Maxar, Earthstar Geographics"
    ),
    HYBRID(
        "hybrid",
        "Hybrid",
        "Imagery © Esri, Maxar | Labels © CARTO / OpenStreetMap"
    ),
    TERRAIN(
        "terrain",
        "Terrain",
        "© OpenStreetMap contributors, SRTM | © OpenTopoMap (CC-BY-SA)"
    ),
    DARK(
        "dark",
        "Dark Intel",
        "© OpenStreetMap contributors | © CARTO Dark Matter"
    ),
    LIGHT(
        "light",
        "Light",
        "© OpenStreetMap contributors | © CARTO Positron"
    ),
    TERRAIN_3D(
        "terrain3d",
        "3D Terrain",
        "Imagery © Esri | Elevation © AWS Terrarium Terrain Tiles"
    ),
    RISK(
        "risk",
        "Risk Map",
        "© CARTO Dark Matter | Model-estimated RoadTwin-X risk overlay"
    )
}

enum class DataProvenance(val label: String, val shortLabel: String) {
    LIVE_GPS("Live GPS Position", "LIVE GPS"),
    LIVE_WEATHER("Live Weather (Open-Meteo)", "LIVE WX"),
    REAL_OSM_INFRA("Real OSM Infrastructure", "OSM REAL"),
    HISTORICAL_DATASET("Historical Published Stats", "HIST DATA"),
    CITIZEN_REPORT("Citizen Report (Unverified unless reviewed)", "CITIZEN"),
    SIMULATED_TRAFFIC("Simulated Traffic Model", "SIMULATED"),
    AI_ESTIMATED_RISK("AI / Model-Estimated Risk", "EST RISK")
}

enum class GisOverlayKey(val label: String, val provenanceTag: String = "OSM REAL") {
    RISK_SEGMENTS("Relative Risk", "EST RISK"),
    HISTORICAL_HOTSPOTS("Historical Stats", "HIST DATA"),
    SIMULATED_NEAR_MISS("Near-Miss (Sim)", "SIMULATED"),
    SCHOOLS("Schools", "OSM REAL"),
    HOSPITALS("Hospitals", "OSM REAL"),
    VILLAGES("Villages", "OSM REAL"),
    ANIMAL_CROSSINGS("Animal Crossings", "CITIZEN"),
    DEFICIENCIES("Infra Concerns", "EST RISK"),
    CITIZEN_REPORTS("Citizen Reports", "CITIZEN"),
    WEATHER("Weather", "LIVE WX"),
    REST_FACILITIES("Rest & Fuel", "OSM REAL"),
    INTERVENTIONS("Proposed Fixes", "EST RISK"),
    COMPLETED_IMPROVEMENTS("Completed Works", "VERIFIED")
}

data class GeoCoord(
    val lat: Double,
    val lon: Double
)

object CoordinateParser {
    private val latLonRegex = Regex("^\\s*(-?\\d{1,2}(?:\\.\\d+)?)\\s*[,\\s]+\\s*(-?\\d{1,3}(?:\\.\\d+)?)\\s*$")

    fun parseLatLon(raw: String): GeoCoord? {
        val m = latLonRegex.matchEntire(raw.trim()) ?: return null
        val lat = m.groupValues[1].toDoubleOrNull() ?: return null
        val lon = m.groupValues[2].toDoubleOrNull() ?: return null
        if (lat !in -85.0..85.0 || lon !in -180.0..180.0) return null
        return GeoCoord(lat, lon)
    }
}

data class GisSearchResult(
    val displayName: String,
    val shortName: String,
    val lat: Double,
    val lon: Double,
    val type: String,
    val osmClass: String
)

data class HighwayPreset(
    val id: String,
    val code: String,
    val name: String,
    val state: String,
    val startName: String,
    val start: GeoCoord,
    val endName: String,
    val end: GeoCoord,
    val defaultPostedKmh: Int,
    val description: String,
    val historicalNote: String
)

enum class GisInfraKind(val label: String, val iconCode: String) {
    SCHOOL("School", "school"),
    HOSPITAL("Hospital / Clinic", "hospital"),
    CROSSING("Pedestrian Crossing", "crossing"),
    BUS_STOP("Bus Stop", "bus"),
    BRIDGE("Bridge", "bridge"),
    JUNCTION("Junction / Signal", "junction"),
    VILLAGE("Village / Settlement", "village"),
    CURVE("Sharp Curve", "curve"),
    SPEED_SIGN("Speed Limit Sign", "speed"),
    REST_STOP("Fuel / Rest Stop", "rest")
}

data class GisInfraFeature(
    val id: String,
    val kind: GisInfraKind,
    val name: String,
    val lat: Double,
    val lon: Double,
    val tagsSummary: String,
    val provenance: DataProvenance = DataProvenance.REAL_OSM_INFRA
)

data class GisRoadSegment(
    val id: String,
    val index: Int,
    val roadName: String,
    val highwayClass: String,
    val coordinates: List<GeoCoord>,
    val center: GeoCoord,
    val lengthMeters: Double,
    val postedSpeedKmh: Int,
    val surface: String,
    val curveSinuosity: Double,
    val nearbyInfraCount: Int,
    val nearbySchoolOrHospital: Boolean,
    val nearbyVillage: Boolean,
    val nearbyCrossing: Boolean,
    val hasBridgeOrJunction: Boolean,
    val relativeRiskScore: Double,
    val speedRiskIndex: Double,
    val severity: RiskSeverity,
    val contributingFactors: List<String>,
    val deficiencies: List<String>,
    val recommendedInterventions: List<String>,
    val uncertaintyPct: Double,
    val geometrySource: String,
    val riskProvenance: DataProvenance = DataProvenance.AI_ESTIMATED_RISK,
    val documentedSpeedLimitKmh: Int? = null
)

data class GisWeatherObservation(
    val temperatureC: Double,
    val humidityPct: Int,
    val windSpeedKmh: Double,
    val precipitationMm: Double,
    val weatherCode: Int,
    val conditionLabel: String,
    val visibilityKm: Double?,
    val mappedWeather: WeatherCondition,
    val observedAtIso: String,
    val source: String = "Open-Meteo Current API",
    val isLive: Boolean = true
)

data class VerifiedReferenceHotspot(
    val id: String,
    val label: String,
    val stateName: String,
    val highwayRef: String,
    val lat: Double,
    val lon: Double,
    val contextSummary: String,
    val sourceCitation: String
)

data class GisAlternativeRoute(
    val id: String,
    val label: String,
    val polyline: List<GeoCoord>,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val roadNames: List<String>,
    val source: String
)

data class GisRouteCorridor(
    val id: String,
    val highwayCode: String,
    val corridorTitle: String,
    val startName: String,
    val endName: String,
    val start: GeoCoord,
    val end: GeoCoord,
    val polyline: List<GeoCoord>,
    val totalDistanceKm: Double,
    val estimatedDurationMin: Double,
    val segments: List<GisRoadSegment>,
    val infraFeatures: List<GisInfraFeature>,
    val referenceHotspots: List<VerifiedReferenceHotspot>,
    val weather: GisWeatherObservation?,
    val routeSource: String,
    val infraSource: String,
    val generatedAtMs: Long,
    val isFallbackGeometry: Boolean = false,
    val isFallbackInfra: Boolean = false,
    val alternativeRoutes: List<GisAlternativeRoute> = emptyList(),
    val selectedRouteIndex: Int = 0
)

data class GisGpsState(
    val isTracking: Boolean = false,
    val hasPermission: Boolean = false,
    val permissionDenied: Boolean = false,
    val lat: Double? = null,
    val lon: Double? = null,
    val accuracyMeters: Float? = null,
    val speedMs: Float? = null,
    val lastUpdatedMs: Long? = null,
    val statusMessage: String = "Location tracking off (optional, never saved)."
)

data class GisUiState(
    val layerMode: GisLayerMode = GisLayerMode.DARK,
    val enabledOverlays: Set<GisOverlayKey> = setOf(
        GisOverlayKey.RISK_SEGMENTS,
        GisOverlayKey.HISTORICAL_HOTSPOTS,
        GisOverlayKey.SCHOOLS,
        GisOverlayKey.HOSPITALS,
        GisOverlayKey.VILLAGES,
        GisOverlayKey.ANIMAL_CROSSINGS,
        GisOverlayKey.DEFICIENCIES,
        GisOverlayKey.CITIZEN_REPORTS,
        GisOverlayKey.WEATHER,
        GisOverlayKey.REST_FACILITIES,
        GisOverlayKey.INTERVENTIONS,
        GisOverlayKey.COMPLETED_IMPROVEMENTS
    ),
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val searchResults: List<GisSearchResult> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val searchError: String? = null,
    val activePresetId: String = "nh44_rural",
    val startName: String = "Kothur (NH-44)",
    val startCoord: GeoCoord = GeoCoord(17.1527, 78.2886),
    val endName: String = "Jadcherla (NH-44)",
    val endCoord: GeoCoord = GeoCoord(16.7664, 78.1407),
    val selectingEndpoint: String = "END", // "START" or "END"
    val isLoadingCorridor: Boolean = false,
    val corridorError: String? = null,
    val corridor: GisRouteCorridor? = null,
    val selectedSegmentId: String? = null,
    val isFullscreen: Boolean = false,
    val isPanelExpanded: Boolean = true,
    val isLayerPanelExpanded: Boolean = false,
    val isMeasuringDistance: Boolean = false,
    val measuredDistanceKm: Double = 0.0,
    val is3DView: Boolean = false,
    val followGps: Boolean = true,
    val cameraLat: Double = 16.96,
    val cameraLon: Double = 78.21,
    val cameraZoom: Double = 9.5,
    val cameraBearing: Double = 0.0,
    val cameraPitch: Double = 0.0,
    val gps: GisGpsState = GisGpsState(),
    val digitalTwinSyncedCorridorName: String? = null,
    val lastTwinSyncMs: Long? = null
) {
    val selectedSegment: GisRoadSegment?
        get() = corridor?.segments?.firstOrNull { it.id == selectedSegmentId }
}

object IndianHighwayPresets {
    val presets: List<HighwayPreset> = listOf(
        HighwayPreset(
            id = "nh44_rural",
            code = "NH-44",
            name = "Kothur – Jadcherla Rural Stretch",
            state = "Telangana",
            startName = "Kothur Village (NH-44)",
            start = GeoCoord(17.1527, 78.2886),
            endName = "Jadcherla Market (NH-44)",
            end = GeoCoord(16.7664, 78.1407),
            defaultPostedKmh = 80,
            description = "High-speed rural highway traversing village approaches, bus bays, and agri access merges.",
            historicalNote = "National highways account for ~30%+ of road fatalities in India despite ~2% length (MoRTH published annual reports)."
        ),
        HighwayPreset(
            id = "nh65_suryapet",
            code = "NH-65",
            name = "Choutuppal – Suryapet Rural",
            state = "Telangana",
            startName = "Choutuppal (NH-65)",
            start = GeoCoord(17.2535, 78.8942),
            endName = "Suryapet (NH-65)",
            end = GeoCoord(17.1415, 79.6236),
            defaultPostedKmh = 80,
            description = "Heavy freight & intercity bus corridor crossing semi-rural towns and agricultural crossings.",
            historicalNote = "State & national highway junctions with ribbon development are key MoRTH blackspot review priorities."
        ),
        HighwayPreset(
            id = "nh48_satara",
            code = "NH-48",
            name = "Shirwal – Satara Highway",
            state = "Maharashtra",
            startName = "Shirwal (NH-48)",
            start = GeoCoord(18.1415, 73.9806),
            endName = "Satara Bypass (NH-48)",
            end = GeoCoord(17.6805, 74.0183),
            defaultPostedKmh = 80,
            description = "Rolling terrain national highway with rural ghat approaches, curves, and village exits.",
            historicalNote = "Speed mismatch on curved segments increases rear-end and run-off-road conflict severity."
        ),
        HighwayPreset(
            id = "nh16_guntur",
            code = "NH-16",
            name = "Mangalagiri – Chilakaluripet",
            state = "Andhra Pradesh",
            startName = "Mangalagiri (NH-16)",
            start = GeoCoord(16.4307, 80.5681),
            endName = "Chilakaluripet (NH-16)",
            end = GeoCoord(16.0894, 80.1670),
            defaultPostedKmh = 80,
            description = "Coastal agricultural highway corridor with frequent bus stops and pedestrian market edges.",
            historicalNote = "Published MoRTH data highlights overspeeding as the largest single recorded contributing category."
        ),
        HighwayPreset(
            id = "nh27_jhansi",
            code = "NH-27",
            name = "Jhansi – Orai Rural Corridor",
            state = "Uttar Pradesh",
            startName = "Jhansi East (NH-27)",
            start = GeoCoord(25.4484, 78.5685),
            endName = "Orai Approach (NH-27)",
            end = GeoCoord(25.9901, 79.4517),
            defaultPostedKmh = 80,
            description = "East-West rural corridor prone to winter fog, slow tractors, and night-time visibility drops.",
            historicalNote = "Winter fog conditions on northern Indian highways significantly elevate low-visibility pile-up risk."
        ),
        HighwayPreset(
            id = "sh10_shirdi",
            code = "SH-10",
            name = "Sinnar – Shirdi State Hwy",
            state = "Maharashtra",
            startName = "Sinnar (SH-10)",
            start = GeoCoord(19.8450, 73.9986),
            endName = "Shirdi (SH-10)",
            end = GeoCoord(19.7645, 74.4762),
            defaultPostedKmh = 60,
            description = "Rural two/four-lane state highway serving pilgrims, cyclists, and agricultural carts.",
            historicalNote = "State highways carry heavy mixed rural traffic and high vulnerable road user (VRU) exposure."
        )
    )

    val referenceHotspots: List<VerifiedReferenceHotspot> = listOf(
        VerifiedReferenceHotspot(
            id = "REF-NH44-TS",
            label = "NH-44 Rural Speed Audit Reference (Telangana)",
            stateName = "Telangana",
            highwayRef = "NH-44",
            lat = 17.0715,
            lon = 78.2089,
            contextSummary = "Published national/state safety reviews emphasize village-approach speed transitions and bus-bay separation.",
            sourceCitation = "MoRTH Road Accidents in India (open aggregate reference — not a live crash feed)"
        ),
        VerifiedReferenceHotspot(
            id = "REF-NH65-TS",
            label = "NH-65 Junction Cluster Reference",
            stateName = "Telangana",
            highwayRef = "NH-65",
            lat = 17.2041,
            lon = 79.1982,
            contextSummary = "High-speed freight corridor intersecting agricultural access roads and town ribbon markets.",
            sourceCitation = "MoRTH / State Transport Open Statistical Reference (historical aggregate)"
        ),
        VerifiedReferenceHotspot(
            id = "REF-NH48-MH",
            label = "NH-48 Ghat & Curve Zone Reference",
            stateName = "Maharashtra",
            highwayRef = "NH-48",
            lat = 17.9896,
            lon = 74.0061,
            contextSummary = "Curved terrain approach requiring speed calming signage and chevron delineation.",
            sourceCitation = "MoRTH Highway Safety Statistical Reference (historical aggregate)"
        ),
        VerifiedReferenceHotspot(
            id = "REF-NH16-AP",
            label = "NH-16 Rural Crossing Reference",
            stateName = "Andhra Pradesh",
            highwayRef = "NH-16",
            lat = 16.2981,
            lon = 80.4220,
            contextSummary = "Frequent informal pedestrian and two-wheeler crossings near rural settlements.",
            sourceCitation = "MoRTH Road Accidents in India (historical aggregate reference)"
        ),
        VerifiedReferenceHotspot(
            id = "REF-NH27-UP",
            label = "NH-27 Low-Visibility Fog Belt Reference",
            stateName = "Uttar Pradesh",
            highwayRef = "NH-27",
            lat = 25.7102,
            lon = 79.0410,
            contextSummary = "Seasonal rural fog reducing sight distances on open flat highway segments.",
            sourceCitation = "MoRTH / IMD Seasonal Advisory Reference (historical aggregate)"
        ),
        VerifiedReferenceHotspot(
            id = "REF-SH10-MH",
            label = "SH-10 Mixed Pilgrim/Agri Corridor Reference",
            stateName = "Maharashtra",
            highwayRef = "SH-10",
            lat = 19.8110,
            lon = 74.2450,
            contextSummary = "State highway segment with heavy pedestrian, cycle, and bus-bay exposure.",
            sourceCitation = "State Highway Open Safety Reference (historical aggregate)"
        )
    )
}
