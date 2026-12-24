package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AuditLogEntity
import com.example.data.local.GeneratedReportEntity
import com.example.data.local.ImportedDatasetEntity
import com.example.data.local.RoadTwinDatabase
import com.example.data.local.RoadTwinRepository
import com.example.data.local.SavedPolicyEntity
import com.example.data.local.SimulationRunEntity
import com.example.data.model.AgentFinding
import com.example.data.model.AppDestination
import com.example.data.model.AuditDocumentResult
import com.example.data.model.CausalEdge
import com.example.data.model.CausalEstimate
import com.example.data.model.CausalNode
import com.example.data.model.ChatMessage
import com.example.data.model.CommandFilterState
import com.example.data.model.ContextSpeedAssessment
import com.example.data.model.CounterfactualComparison
import com.example.data.model.DemoStep
import com.example.data.model.GraphNodeAnalysis
import com.example.data.model.Intersection
import com.example.data.model.Intervention
import com.example.data.model.LiveSimulationSnapshot
import com.example.data.model.OptimizationResult
import com.example.data.model.OptimizationWeights
import com.example.data.model.PolicyEvaluation
import com.example.data.model.RiskContribution
import com.example.data.model.RoadCategory
import com.example.data.model.RoadSegment
import com.example.data.model.SimulationMetrics
import com.example.data.model.SimulationParams
import com.example.data.model.TimeRange
import com.example.data.model.TimeSeriesPoint
import com.example.data.model.TrajectoryRecord
import com.example.data.model.UncertaintyReport
import com.example.data.model.WeatherCondition
import com.example.data.synthetic.HyderabadDatasetGenerator
import com.example.domain.ai.GeminiAiRepository
import com.example.domain.engine.BudgetOptimizationEngine
import com.example.domain.engine.CausalInferenceEngine
import com.example.domain.engine.CounterfactualEngine
import com.example.domain.engine.DocumentAuditEngine
import com.example.domain.engine.GraphRiskEngine
import com.example.domain.engine.MultiAgentEngine
import com.example.domain.engine.ReportExportEngine
import com.example.domain.engine.SpeedIntelligenceEngine
import com.example.domain.engine.SurrogateSafetyEngine
import com.example.domain.engine.SurrogateSafetySummary
import com.example.domain.engine.TrafficSimulationEngine
import com.example.data.local.CitizenReportEntity
import com.example.data.local.PostInterventionRecordEntity
import com.example.data.local.TwinSnapshotEntity
import com.example.data.model.AutonomousDiscoveryResult
import com.example.data.model.CitizenLanguage
import com.example.data.model.DiscoveredPortfolio
import com.example.data.model.EvidenceChainReport
import com.example.data.model.FederatedRoundResult
import com.example.data.model.GeoCoord
import com.example.data.model.GisLayerMode
import com.example.data.model.GisOverlayKey
import com.example.data.model.GisSearchResult
import com.example.data.model.GisUiState
import com.example.data.model.HighwayPreset
import com.example.data.model.IndianHighwayPresets
import com.example.data.model.PostInterventionSummary
import com.example.data.model.SatelliteChangeReport
import com.example.data.model.SpeedTransitionZone
import com.example.data.model.V2xConfig
import com.example.data.model.V2xSimulationResult
import com.example.data.model.VruEquityReport
import com.example.data.model.WeatherIntelligenceReport
import com.example.data.remote.GisApiClient
import com.example.domain.engine.AutonomousDiscoveryEngine
import com.example.domain.engine.CitizenIntelligenceEngine
import com.example.domain.engine.EvidenceChainEngine
import com.example.domain.engine.FederatedLearningEngine
import com.example.domain.engine.GisCorridorAnalyzer
import com.example.domain.engine.GisDigitalTwinBridge
import com.example.domain.engine.PostInterventionLearningEngine
import com.example.domain.engine.SatelliteIntelligenceEngine
import com.example.domain.engine.SpeedTransitionEngine
import com.example.domain.engine.TimeMachineEngine
import com.example.domain.engine.VirtualV2xEngine
import com.example.domain.engine.VruEquityEngine
import com.example.domain.location.GpsLocationTracker
import com.example.domain.engine.UncertaintyEngine
import com.example.data.local.AdvisoryBoardEntity
import com.example.data.local.AnimalCrossingReportEntity
import com.example.data.local.AppNotificationEntity
import com.example.data.local.GovernmentProjectEntity
import com.example.data.local.InfraPassportEntity
import com.example.data.local.SavedTripEntity
import com.example.data.model.AdvisoryBoardStatus
import com.example.data.model.AdvisoryBoardType
import com.example.data.model.AuthenticatedSession
import com.example.data.model.GoldenHourReport
import com.example.data.model.PortalType
import com.example.data.model.ProjectStatus
import com.example.data.model.RestCoverageReport
import com.example.data.model.RiskSeverity
import com.example.data.model.SchoolZoneAssessment
import com.example.data.model.SocioeconomicInputs
import com.example.data.model.SocioeconomicResult
import com.example.data.model.UserRole
import com.example.domain.auth.LocalAuthManager
import com.example.domain.engine.EcosystemSeedEngine
import com.example.domain.engine.GoldenHourEngine
import com.example.domain.engine.RestFacilitiesEngine
import com.example.domain.engine.SchoolZoneEngine
import com.example.domain.engine.SocioeconomicEngine
import android.graphics.Bitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private const val TAG = "RoadTwinViewModel"

data class RoadTwinUiState(
    val currentDestination: AppDestination = AppDestination.COMMAND_CENTER,
    val backStack: List<AppDestination> = emptyList(),
    val isDarkTheme: Boolean = true,
    val globalSeed: Long = 42L,
    val replications: Int = 5,
    val filters: CommandFilterState = CommandFilterState(),
    val intersections: List<Intersection> = emptyList(),
    val segments: List<RoadSegment> = emptyList(),
    val interventions: List<Intervention> = emptyList(),
    val trajectories: List<TrajectoryRecord> = emptyList(),
    val simParams: SimulationParams = SimulationParams(),
    val liveSnapshot: LiveSimulationSnapshot = LiveSimulationSnapshot(),
    val baselineMetrics: SimulationMetrics? = null,
    val speedAssessments: List<ContextSpeedAssessment> = emptyList(),
    val commandTimeline: List<TimeSeriesPoint> = emptyList(),
    val riskContributions: List<RiskContribution> = emptyList(),
    val surrogateSummary: SurrogateSafetySummary? = null,
    // Causal
    val causalNodes: List<CausalNode> = emptyList(),
    val causalEdges: List<CausalEdge> = emptyList(),
    val causalTreatmentId: String = "speed_var",
    val causalOutcomeId: String = "risk",
    val selectedConfounders: Set<String> = setOf("mix"),
    val causalEstimate: CausalEstimate? = null,
    val causalHasCycle: Boolean = false,
    // Counterfactual
    val selectedCounterfactualIds: Set<String> = setOf("SP-01", "SP-02", "SP-04"),
    val counterfactualComparison: CounterfactualComparison? = null,
    // Multi-Agent
    val agentFindings: List<AgentFinding> = emptyList(),
    val selectedAgentId: String = "AG-09",
    // Graph
    val graphAnalysis: List<GraphNodeAnalysis> = emptyList(),
    val selectedGraphNodeId: String = "RH-04",
    val graphColorMode: String = "GNN Baseline", // "Heuristic", "GNN Baseline", "Betweenness", "Community"
    // Policy
    val policies: List<PolicyEvaluation> = emptyList(),
    // Budget Optimization
    val budgetLakhs: Double = 10.0,
    val optWeights: OptimizationWeights = OptimizationWeights(),
    val optimizationResult: OptimizationResult? = null,
    // Uncertainty
    val uncertaintyReport: UncertaintyReport? = null,
    // Document Audit
    val auditResult: AuditDocumentResult? = null,
    val isAuditingDoc: Boolean = false,
    val auditError: String? = null,
    val lastAuditRawText: String? = null,
    // AI Assistant
    val chatMessages: List<ChatMessage> = emptyList(),
    val useGeminiCloudAi: Boolean = true,
    val isAiStreaming: Boolean = false,
    val aiErrorBanner: String? = null,
    // Export & Status feedback
    val snackbarMessage: String? = null,
    val lastExportedFile: File? = null,
    // Hackathon Interactive Demo Mode
    val isDemoModeActive: Boolean = false,
    val demoStepIndex: Int = 0,
    val demoSteps: List<DemoStep> = emptyList(),
    // RoadTwin-X Advanced Intelligence & Ecosystem Modules
    val activeCorridorLabel: String = "NH-44 Rural Stretch (Synthetic 18.6 km)",
    val isLiveGisTwinSynced: Boolean = false,
    val speedTransitions: List<SpeedTransitionZone> = emptyList(),
    val discoveryResult: AutonomousDiscoveryResult? = null,
    val evidenceReport: EvidenceChainReport? = null,
    val weatherReport: WeatherIntelligenceReport? = null,
    val isWeatherLoading: Boolean = false,
    val vruEquityReport: VruEquityReport? = null,
    val v2xConfig: V2xConfig = V2xConfig(),
    val v2xResult: V2xSimulationResult? = null,
    val satelliteReport: SatelliteChangeReport? = null,
    val federatedRounds: List<FederatedRoundResult> = emptyList(),
    val postInterventionSummary: PostInterventionSummary? = null,
    val session: AuthenticatedSession = LocalAuthManager.seedDemoSession(UserRole.GOV_AUTHORITY),
    val authError: String? = null,
    val goldenHourReport: GoldenHourReport? = null,
    val schoolZones: List<SchoolZoneAssessment> = emptyList(),
    val restReport: RestCoverageReport? = null,
    val socioeconomicResult: SocioeconomicResult = SocioeconomicEngine.calculate(SocioeconomicInputs())
)

class RoadTwinViewModel(application: Application) : AndroidViewModel(application) {

    private val db = RoadTwinDatabase.getInstance(application)
    private val repository = RoadTwinRepository(db.dao())
    private val aiRepository = GeminiAiRepository()

    private val gisApiClient = GisApiClient()
    private val gpsTracker = GpsLocationTracker(application)

    private var allIntersections = HyderabadDatasetGenerator.intersections()
    private var allSegments = HyderabadDatasetGenerator.roadSegments(allIntersections)
    private val allInterventions = HyderabadDatasetGenerator.interventions()
    private var simEngine = TrafficSimulationEngine(allIntersections, allSegments, allInterventions)

    val simulationRuns: StateFlow<List<SimulationRunEntity>> = repository.simulationRuns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val savedPoliciesDb: StateFlow<List<SavedPolicyEntity>> = repository.savedPolicies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val generatedReportsDb: StateFlow<List<GeneratedReportEntity>> = repository.generatedReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val importedDatasetsDb: StateFlow<List<ImportedDatasetEntity>> = repository.importedDatasets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val auditLogsDb: StateFlow<List<AuditLogEntity>> = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val twinSnapshotsDb: StateFlow<List<TwinSnapshotEntity>> = repository.twinSnapshots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val citizenReportsDb: StateFlow<List<CitizenReportEntity>> = repository.citizenReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val prefs = application.getSharedPreferences("roadtwin_x_prefs", Context.MODE_PRIVATE)

    val postInterventionsDb: StateFlow<List<PostInterventionRecordEntity>> = repository.postInterventions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val advisoryBoardsDb: StateFlow<List<AdvisoryBoardEntity>> = repository.advisoryBoards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val animalReportsDb: StateFlow<List<AnimalCrossingReportEntity>> = repository.animalReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val infraPassportsDb: StateFlow<List<InfraPassportEntity>> = repository.infraPassports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val govProjectsDb: StateFlow<List<GovernmentProjectEntity>> = repository.govProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val savedTripsDb: StateFlow<List<SavedTripEntity>> = repository.savedTrips
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val notificationsDb: StateFlow<List<AppNotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(RoadTwinUiState(isDarkTheme = prefs.getBoolean("dark_theme", true)))
    val uiState: StateFlow<RoadTwinUiState> = _uiState.asStateFlow()

    private val _gisState = MutableStateFlow(
        GisUiState(
            recentSearches = prefs.getString("gis_recent_searches", "")
                ?.split("|")?.filter { it.isNotBlank() }.orEmpty()
        )
    )
    private var gisSearchJob: Job? = null
    val gisState: StateFlow<GisUiState> = _gisState.asStateFlow()

    private var simLoopJob: Job? = null

    init {
        initializePlatform()
    }

    private fun initializePlatform() {
        val seed = 42L
        val params = SimulationParams(seed = seed)
        val trajectories = HyderabadDatasetGenerator.generateTrajectories(seed, allSegments, allIntersections)
        val live = simEngine.initializeLiveSnapshot(params)
        val baseline = live.metrics ?: simEngine.evaluateSummary(params)
        val timeline = live.timeline
        val surrogate = SurrogateSafetyEngine.generateConflictAnalysis(seed, allIntersections, allSegments)
        val causalNodes = HyderabadDatasetGenerator.initialCausalNodes()
        val causalEdges = HyderabadDatasetGenerator.initialCausalEdges()
        val causalEst = CausalInferenceEngine.estimateEffect(
            causalNodes, causalEdges, "speed_var", "risk", setOf("mix"), seed
        )
        val defaultCfIds = setOf("SP-01", "SP-02", "SP-04")
        val cf = CounterfactualEngine.compareScenario(
            simEngine, allInterventions, "Village Gateway + Radar Feedback + Agri LED",
            params, defaultCfIds.toList(), 5
        )
        val speedAssess = SpeedIntelligenceEngine.assessNodes(allIntersections, params.weather)
        val graph = GraphRiskEngine.analyzeNetwork(allIntersections, allSegments)
        val opt = BudgetOptimizationEngine.optimize(allInterventions, 10.0, OptimizationWeights())
        val agents = MultiAgentEngine.evaluateAll(allIntersections, allSegments, params, baseline, opt, surrogate)
        val unc = UncertaintyEngine.generateReport(simEngine, params, allIntersections, allSegments, trajectories)
        val contribs = HyderabadDatasetGenerator.riskFactorContributions(allIntersections, null)

        val transitions = SpeedTransitionEngine.analyzeTransitions(allIntersections, null, params.weather)
        val discovery = AutonomousDiscoveryEngine.discover(allInterventions, 10.0, OptimizationWeights(), seed)
        val equity = VruEquityEngine.evaluate(allIntersections, allInterventions.filter { it.id in defaultCfIds })
        val v2xCfg = V2xConfig()
        val v2x = VirtualV2xEngine.simulate(v2xCfg, baseline, allIntersections, params.weather, seed)
        val sat = SatelliteIntelligenceEngine.analyzeCorridorBaseline(null)
        val fed = FederatedLearningEngine.runFederatedRounds(6, seed)
        val defaultPost = PostInterventionLearningEngine.defaultSyntheticRecords()
        val postSummary = PostInterventionLearningEngine.summarize(defaultPost)
        val weatherRep = WeatherIntelligenceReport(
            corridorLabel = "NH-44 Rural Stretch",
            current = null,
            hourlyForecast = emptyList(),
            scenarioComparison = WeatherCondition.entries.map { it.label to (baseline.speedRiskIndex * (0.85 + (it.conflictMultiplier - 1.0) * 0.45)).coerceIn(20.0, 96.0) },
            peakRiskHour = "—",
            peakRiskValue = baseline.speedRiskIndex,
            uncertaintyPct = 8.5,
            freshnessLabel = "Scenario baseline (open Weather Intel to fetch live Open-Meteo)",
            sourceNote = "Distinguishes observed weather, 24h forecasts, and simulated scenarios."
        )
        val evidence = EvidenceChainEngine.buildChain(null, baseline, causalEst, cf, agents, opt, equity, unc, seed)

        val goldenHour = GoldenHourEngine.analyze("NH-44 Rural Stretch", allIntersections, null)
        val schoolZones = SchoolZoneEngine.assess(allIntersections)
        val restReport = RestFacilitiesEngine.analyze(baseline.highwayLengthKm, allIntersections)
        val socio = SocioeconomicEngine.calculate(SocioeconomicInputs())
        val savedDarkTheme = prefs.getBoolean("dark_theme", true)

        viewModelScope.launch {
            defaultPost.forEach { repository.savePostIntervention(it) }
            EcosystemSeedEngine.defaultBoards(allIntersections).forEach { repository.upsertAdvisoryBoard(it) }
            EcosystemSeedEngine.defaultAnimalReports(allIntersections).forEach { repository.submitAnimalReport(it) }
            EcosystemSeedEngine.defaultPassports(allSegments, allIntersections).forEach { repository.upsertInfraPassport(it) }
            EcosystemSeedEngine.defaultProjects().forEach { repository.upsertGovProject(it) }
            EcosystemSeedEngine.defaultTrips().forEach { repository.saveTrip(it) }
            EcosystemSeedEngine.defaultNotifications().forEach { repository.postNotification(it) }
        }

        val welcomeMsg = ChatMessage(
            id = "msg-init",
            isUser = false,
            text = "RoadTwin-X Assistant ready. From Road Safety Analysis to Autonomous Safety Discovery — grounded in real GIS corridors when synced, or the synthetic 18.6 km NH-44 rural highway baseline.",
            timestampMs = System.currentTimeMillis(),
            sourceLabel = "System Grounding"
        )

        _uiState.value = RoadTwinUiState(
            isDarkTheme = savedDarkTheme,
            intersections = allIntersections,
            segments = allSegments,
            interventions = allInterventions,
            trajectories = trajectories,
            simParams = params,
            liveSnapshot = live,
            baselineMetrics = baseline,
            speedAssessments = speedAssess,
            commandTimeline = timeline,
            riskContributions = contribs,
            surrogateSummary = surrogate,
            causalNodes = causalNodes,
            causalEdges = causalEdges,
            causalEstimate = causalEst,
            selectedCounterfactualIds = defaultCfIds,
            counterfactualComparison = cf,
            agentFindings = agents,
            graphAnalysis = graph,
            policies = HyderabadDatasetGenerator.initialPolicies(),
            optimizationResult = opt,
            uncertaintyReport = unc,
            chatMessages = listOf(welcomeMsg),
            demoSteps = buildDemoSteps(),
            speedTransitions = transitions,
            discoveryResult = discovery,
            evidenceReport = evidence,
            weatherReport = weatherRep,
            vruEquityReport = equity,
            v2xConfig = v2xCfg,
            v2xResult = v2x,
            satelliteReport = sat,
            federatedRounds = fed,
            postInterventionSummary = postSummary,
            goldenHourReport = goldenHour,
            schoolZones = schoolZones,
            restReport = restReport,
            socioeconomicResult = socio
        )
    }

    private fun buildDemoSteps(): List<DemoStep> = listOf(
        DemoStep(0, "Select Demo Portal", "Explore Government, Driver & Citizen portals", AppDestination.PORTAL_AUTH),
        DemoStep(1, "Select Real Highway", "Load Indian NH/SH corridors on OpenStreetMap", AppDestination.GIS_MAP),
        DemoStep(2, "Review Weather & Infra", "Open-Meteo live conditions & 24h risk forecast", AppDestination.WEATHER_INTEL),
        DemoStep(3, "Load Digital Twin", "7 mixed rural agent classes in simulation", AppDestination.DIGITAL_TWIN),
        DemoStep(4, "Speed Transition Risk", "Highway → Village / School step-down analysis", AppDestination.SPEED_TRANSITION),
        DemoStep(5, "Healthcare & Equity", "Golden Hour medical coverage & travel-time gaps", AppDestination.GOLDEN_HOUR),
        DemoStep(6, "School Zone Safety", "Infrastructure-only crossing & lighting audit", AppDestination.SCHOOL_ZONES),
        DemoStep(7, "Discover Interventions", "GA evolutionary search & Pareto frontier", AppDestination.AUTONOMOUS_DISCOVERY),
        DemoStep(8, "Counterfactual Check", "Paired-seed before vs after evaluation", AppDestination.COUNTERFACTUAL),
        DemoStep(9, "Budget Optimization", "0/1 Knapsack DP & Socioeconomic CBA/NPV", AppDestination.BUDGET_OPTIMIZATION),
        DemoStep(10, "Evidence Chain", "Traceable provenance knowledge graph", AppDestination.EVIDENCE_EXPLORER),
        DemoStep(11, "Action Kanban Board", "8-stage proposal, budget & approval workflow", AppDestination.ACTION_TRACKING),
        DemoStep(12, "Citizen Reports", "Multilingual reporting & cluster status tracking", AppDestination.CITIZEN_INTEL),
        DemoStep(13, "Export Report", "Download PDF/CSV audit dossier", AppDestination.REPORTS)
    )

    // --- Navigation ---
    fun navigateTo(destination: AppDestination) {
        _uiState.update { state ->
            if (state.currentDestination == destination) return@update state
            state.copy(
                currentDestination = destination,
                backStack = (state.backStack + state.currentDestination).takeLast(12)
            )
        }
    }

    fun navigateBack(): Boolean {
        val stack = _uiState.value.backStack
        return if (stack.isNotEmpty()) {
            _uiState.update { it.copy(currentDestination = stack.last(), backStack = stack.dropLast(1)) }
            true
        } else if (_uiState.value.currentDestination != AppDestination.COMMAND_CENTER) {
            _uiState.update { it.copy(currentDestination = AppDestination.COMMAND_CENTER) }
            true
        } else {
            false
        }
    }

    // --- Theme & Messages ---
    fun toggleTheme() {
        _uiState.update { state ->
            val next = !state.isDarkTheme
            prefs.edit().putBoolean("dark_theme", next).apply()
            state.copy(isDarkTheme = next)
        }
    }
    fun clearSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }
    fun clearAiError() = _uiState.update { it.copy(aiErrorBanner = null) }

    // --- Hackathon Demo Mode ---
    fun launchInteractiveDemo() {
        _uiState.update {
            it.copy(
                isDemoModeActive = true,
                demoStepIndex = 0,
                demoSteps = buildDemoSteps(),
                currentDestination = AppDestination.COMMAND_CENTER
            )
        }
        viewModelScope.launch { repository.logAction("DEMO_STARTED", "Launched 2-minute interactive NH-44 rural highway demo") }
    }

    fun advanceDemoStep() {
        val state = _uiState.value
        val next = state.demoStepIndex + 1
        if (next >= state.demoSteps.size) {
            _uiState.update { it.copy(isDemoModeActive = false, snackbarMessage = "Interactive Demo completed! Export PDF/CSV from Reports.") }
            return
        }
        val dest = state.demoSteps[next].destination
        val updatedSteps = state.demoSteps.mapIndexed { i, step -> step.copy(completed = i < next) }
        _uiState.update {
            it.copy(demoStepIndex = next, demoSteps = updatedSteps, currentDestination = dest)
        }
        if (dest == AppDestination.DIGITAL_TWIN && !state.liveSnapshot.isRunning) {
            startLiveSimulation()
        } else if (dest == AppDestination.COUNTERFACTUAL) {
            runCounterfactualComparison()
        }
    }

    fun jumpToDemoStep(index: Int) {
        val steps = _uiState.value.demoSteps
        if (index !in steps.indices) return
        _uiState.update {
            it.copy(
                demoStepIndex = index,
                demoSteps = steps.mapIndexed { i, s -> s.copy(completed = i < index) },
                currentDestination = steps[index].destination
            )
        }
    }

    fun closeDemoMode() = _uiState.update { it.copy(isDemoModeActive = false) }

    // --- Command Center Filters ---
    fun updateFilters(transform: (CommandFilterState) -> CommandFilterState) {
        _uiState.update { state ->
            val nf = transform(state.filters)
            val simParams = state.simParams.copy(weather = nf.weather ?: WeatherCondition.CLEAR)
            val metrics = simEngine.evaluateSummary(simParams)
            val timeline = simEngine.generateTimeline(simParams).map { pt ->
                pt.copy(
                    riskIndex = (pt.riskIndex * (0.92 + nf.timeRange.multiplier * 0.08)).coerceIn(8.0, 96.0),
                    conflicts = (pt.conflicts * nf.timeRange.multiplier).toInt().coerceAtLeast(1)
                )
            }
            val surr = SurrogateSafetyEngine.generateConflictAnalysis(
                state.globalSeed, allIntersections, allSegments, nf.weather
            )
            val contribs = HyderabadDatasetGenerator.riskFactorContributions(
                filteredIntersections(nf), nf.weather
            )
            val speedAssess = SpeedIntelligenceEngine.assessNodes(
                filteredIntersections(nf), nf.weather ?: WeatherCondition.CLEAR
            )
            state.copy(
                filters = nf,
                baselineMetrics = metrics,
                speedAssessments = speedAssess,
                commandTimeline = timeline,
                surrogateSummary = surr,
                riskContributions = contribs
            )
        }
    }

    fun filteredIntersections(f: CommandFilterState = _uiState.value.filters): List<Intersection> {
        return allIntersections.filter { inter ->
            val distOk = f.district == "All Districts" || inter.district == f.district
            val sevOk = f.severity == null || inter.severity == f.severity
            distOk && sevOk
        }.ifEmpty { allIntersections }
    }

    fun filteredSegments(f: CommandFilterState = _uiState.value.filters): List<RoadSegment> {
        return allSegments.filter { seg ->
            val catOk = f.roadCategory == RoadCategory.ALL || seg.category == f.roadCategory
            val sevOk = f.severity == null || seg.severity == f.severity
            catOk && sevOk
        }.ifEmpty { allSegments }
    }

    // --- Digital Twin Live Simulation ---
    fun updateSimParams(transform: (SimulationParams) -> SimulationParams) {
        _uiState.update { state ->
            val next = transform(state.simParams)
            val metrics = simEngine.evaluateSummary(next)
            val timeline = simEngine.generateTimeline(next)
            val speedAssess = SpeedIntelligenceEngine.assessNodes(allIntersections, next.weather)
            val live = state.liveSnapshot.copy(metrics = metrics, timeline = timeline)
            state.copy(simParams = next, liveSnapshot = live, baselineMetrics = metrics, speedAssessments = speedAssess, commandTimeline = timeline)
        }
    }

    fun startLiveSimulation() {
        if (simLoopJob?.isActive == true) return
        _uiState.update { it.copy(liveSnapshot = it.liveSnapshot.copy(isRunning = true)) }
        simLoopJob = viewModelScope.launch {
            while (isActive) {
                delay(120L)
                _uiState.update { state ->
                    if (!state.liveSnapshot.isRunning) state
                    else {
                        val stepped = simEngine.stepLiveSnapshot(state.liveSnapshot, state.simParams, 0.5)
                        state.copy(liveSnapshot = stepped)
                    }
                }
            }
        }
    }

    fun pauseLiveSimulation() {
        simLoopJob?.cancel()
        simLoopJob = null
        _uiState.update { it.copy(liveSnapshot = it.liveSnapshot.copy(isRunning = false)) }
    }

    fun resetLiveSimulation() {
        pauseLiveSimulation()
        val p = _uiState.value.simParams
        val fresh = simEngine.initializeLiveSnapshot(p)
        _uiState.update {
            it.copy(
                liveSnapshot = fresh,
                baselineMetrics = fresh.metrics,
                commandTimeline = fresh.timeline,
                snackbarMessage = "Simulation reset deterministically (seed=${p.seed})."
            )
        }
    }

    // --- Causal Lab ---
    fun toggleCausalEdge(from: String, to: String) {
        _uiState.update { state ->
            val updated = state.causalEdges.map {
                if (it.from == from && it.to == to) it.copy(enabled = !it.enabled) else it
            }
            val cycle = CausalInferenceEngine.hasCycle(state.causalNodes, updated)
            val est = CausalInferenceEngine.estimateEffect(
                state.causalNodes, updated, state.causalTreatmentId, state.causalOutcomeId,
                state.selectedConfounders, state.globalSeed
            )
            state.copy(causalEdges = updated, causalHasCycle = cycle, causalEstimate = est)
        }
    }

    fun addCausalEdge(from: String, to: String, weight: Double = 0.35) {
        if (from == to) return
        _uiState.update { state ->
            val exists = state.causalEdges.any { it.from == from && it.to == to }
            val updated = if (exists) state.causalEdges.map {
                if (it.from == from && it.to == to) it.copy(enabled = true) else it
            } else state.causalEdges + CausalEdge(from, to, weight, true)
            val cycle = CausalInferenceEngine.hasCycle(state.causalNodes, updated)
            val est = CausalInferenceEngine.estimateEffect(
                state.causalNodes, updated, state.causalTreatmentId, state.causalOutcomeId,
                state.selectedConfounders, state.globalSeed
            )
            state.copy(
                causalEdges = updated,
                causalHasCycle = cycle,
                causalEstimate = est,
                snackbarMessage = if (cycle) "Warning: added edge introduces a directed cycle!" else "Added causal edge $from → $to"
            )
        }
    }

    fun updateCausalQuery(treatmentId: String, outcomeId: String) {
        _uiState.update { state ->
            val est = CausalInferenceEngine.estimateEffect(
                state.causalNodes, state.causalEdges, treatmentId, outcomeId,
                state.selectedConfounders, state.globalSeed
            )
            state.copy(causalTreatmentId = treatmentId, causalOutcomeId = outcomeId, causalEstimate = est)
        }
    }

    fun toggleConfounder(nodeId: String) {
        _uiState.update { state ->
            val nextSet = state.selectedConfounders.toMutableSet().apply {
                if (contains(nodeId)) remove(nodeId) else add(nodeId)
            }
            val est = CausalInferenceEngine.estimateEffect(
                state.causalNodes, state.causalEdges, state.causalTreatmentId, state.causalOutcomeId,
                nextSet, state.globalSeed
            )
            state.copy(selectedConfounders = nextSet, causalEstimate = est)
        }
    }

    // --- Counterfactual Simulator ---
    fun toggleCounterfactualIntervention(id: String) {
        _uiState.update { state ->
            val next = state.selectedCounterfactualIds.toMutableSet().apply {
                if (contains(id)) remove(id) else add(id)
            }
            state.copy(selectedCounterfactualIds = next)
        }
    }

    fun runCounterfactualComparison(customName: String? = null) {
        val state = _uiState.value
        val ids = state.selectedCounterfactualIds.toList()
        if (ids.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "Select at least one intervention to simulate.") }
            return
        }
        val name = customName ?: "${ids.size}-Intervention Scenario (${ids.take(3).joinToString("+")})"
        val comp = CounterfactualEngine.compareScenario(
            simEngine, allInterventions, name, state.simParams, ids, state.replications
        )
        val agents = MultiAgentEngine.evaluateAll(
            allIntersections, allSegments, state.simParams, comp.counterfactual,
            state.optimizationResult, state.surrogateSummary ?: return
        )
        _uiState.update {
            it.copy(
                counterfactualComparison = comp,
                agentFindings = agents,
                snackbarMessage = "Paired counterfactual complete: Δ Risk ${"%.1f".format(comp.riskDeltaMean)} across ${comp.seedsUsed.size} seeds."
            )
        }
        viewModelScope.launch {
            repository.recordSimulation(
                SimulationRunEntity(
                    scenarioName = name,
                    seed = state.simParams.seed,
                    weather = state.simParams.weather.label,
                    appliedInterventionsCsv = ids.joinToString(","),
                    baselineRisk = comp.baseline.relativeSafetyRisk,
                    counterfactualRisk = comp.counterfactual.relativeSafetyRisk,
                    delaySec = comp.counterfactual.avgVehicleDelaySec,
                    conflicts = comp.counterfactual.simulatedConflicts
                )
            )
        }
    }

    // --- Multi-Agent & Graph Selection ---
    fun selectAgent(id: String) = _uiState.update { it.copy(selectedAgentId = id) }
    fun selectGraphNode(id: String) = _uiState.update { it.copy(selectedGraphNodeId = id) }
    fun setGraphColorMode(mode: String) = _uiState.update { it.copy(graphColorMode = mode) }

    fun rerunMultiAgentEvaluation() {
        val s = _uiState.value
        val surr = s.surrogateSummary ?: return
        val base = s.baselineMetrics ?: return
        val findings = MultiAgentEngine.evaluateAll(allIntersections, allSegments, s.simParams, base, s.optimizationResult, surr)
        _uiState.update { it.copy(agentFindings = findings, snackbarMessage = "All 9 computational agents re-evaluated.") }
    }

    // --- Policy Impact Analyzer ---
    fun addCustomPolicy(
        name: String,
        category: String,
        scope: String,
        budgetLakhs: Double,
        durationWeeks: Int,
        safety: Double,
        efficiency: Double,
        pedestrian: Double,
        notes: String
    ) {
        val env = (72.0 + (budgetLakhs * 1.4)).coerceIn(45.0, 94.0)
        val econ = (96.0 - budgetLakhs * 3.1).coerceIn(30.0, 96.0)
        val complexity = (25.0 + durationWeeks * 3.2).coerceIn(15.0, 92.0)
        val equity = (pedestrian * 0.65 + safety * 0.35).coerceIn(35.0, 97.0)
        val composite = (safety * 0.28 + efficiency * 0.16 + pedestrian * 0.20 + env * 0.10 + econ * 0.12 + equity * 0.14)
        val id = "POL-${UUID.randomUUID().toString().take(4).uppercase()}"
        val policy = PolicyEvaluation(
            id = id,
            name = name.ifBlank { "Custom Corridor Policy" },
            category = category,
            scope = scope,
            budgetLakhs = budgetLakhs,
            durationWeeks = durationWeeks,
            safetyScore = safety,
            efficiencyScore = efficiency,
            pedestrianScore = pedestrian,
            environmentScore = env,
            economicScore = econ,
            complexityScore = complexity,
            equityScore = equity,
            compositeScore = composite,
            uncertaintyPct = 4.8 + complexity * 0.04,
            notes = notes.ifBlank { "User-defined policy evaluation." },
            evidenceRef = "User input + synthetic corridor baselines"
        )
        _uiState.update { it.copy(policies = listOf(policy) + it.policies, snackbarMessage = "Policy '${policy.name}' evaluated.") }
        viewModelScope.launch {
            repository.savePolicy(
                SavedPolicyEntity(
                    id, policy.name, policy.category, policy.scope, budgetLakhs, durationWeeks,
                    safety, efficiency, pedestrian, env, econ, complexity, equity, policy.notes
                )
            )
        }
    }

    // --- Budget Optimization ---
    fun updateBudget(budgetLakhs: Double) {
        _uiState.update { state ->
            val opt = BudgetOptimizationEngine.optimize(allInterventions, budgetLakhs, state.optWeights)
            val agents = state.surrogateSummary?.let { surr ->
                state.baselineMetrics?.let { bm ->
                    MultiAgentEngine.evaluateAll(allIntersections, allSegments, state.simParams, bm, opt, surr)
                }
            } ?: state.agentFindings
            state.copy(budgetLakhs = budgetLakhs, optimizationResult = opt, agentFindings = agents)
        }
    }

    fun updateOptWeights(transform: (OptimizationWeights) -> OptimizationWeights) {
        _uiState.update { state ->
            val w = transform(state.optWeights)
            val opt = BudgetOptimizationEngine.optimize(allInterventions, state.budgetLakhs, w)
            state.copy(optWeights = w, optimizationResult = opt)
        }
    }

    fun applyPortfolioToCounterfactual() {
        val rec = _uiState.value.optimizationResult?.recommended ?: return
        val ids = rec.selectedInterventions.map { it.id }.toSet()
        _uiState.update { it.copy(selectedCounterfactualIds = ids) }
        runCounterfactualComparison("Optimal ₹${"%.1f".format(_uiState.value.budgetLakhs)}L Portfolio")
        navigateTo(AppDestination.COUNTERFACTUAL)
    }

    // --- Uncertainty ---
    fun recomputeUncertainty() {
        val s = _uiState.value
        val rep = UncertaintyEngine.generateReport(simEngine, s.simParams, allIntersections, allSegments, s.trajectories)
        _uiState.update { it.copy(uncertaintyReport = rep, snackbarMessage = "Bootstrap uncertainty & logistic baseline recalculated.") }
    }

    // --- Infrastructure Audit ---
    fun runSampleDocumentAudit() {
        val sample = DocumentAuditEngine.sampleAuditDocument()
        val res = DocumentAuditEngine.auditText("NH44_Rural_Speed_Audit_Sample.txt", sample.length.toLong(), sample)
        _uiState.update { it.copy(auditResult = res, lastAuditRawText = sample, auditError = null) }
    }

    fun auditUriDocument(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuditingDoc = true, auditError = null) }
            try {
                val (fileName, size, text) = withContext(Dispatchers.IO) {
                    val name = queryFileName(context, uri) ?: "uploaded_doc"
                    val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
                    val decoded = rawBytes.toString(Charsets.UTF_8).replace(Regex("[^\\x20-\\x7E\\r\\n\\t]"), " ").trim()
                    Triple(name, rawBytes.size.toLong(), decoded)
                }
                val res = DocumentAuditEngine.auditText(fileName, size, text)
                _uiState.update { it.copy(auditResult = res, lastAuditRawText = text, isAuditingDoc = false) }
                repository.logAction("DOCUMENT_AUDITED", "$fileName (${res.extractedSectionsCount} findings)")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Document audit read failed", e)
                _uiState.update { it.copy(isAuditingDoc = false, auditError = e.localizedMessage ?: "Failed to read selected file.") }
            }
        }
    }

    fun runGeminiDeepAudit() {
        val s = _uiState.value
        val text = s.lastAuditRawText ?: DocumentAuditEngine.sampleAuditDocument()
        val fileName = s.auditResult?.fileName ?: "NH44_Rural_Speed_Audit_Sample.txt"
        viewModelScope.launch {
            _uiState.update { it.copy(isAuditingDoc = true, auditError = null) }
            try {
                val geminiText = aiRepository.analyzeDocumentWithGemini(fileName, text)
                if (geminiText.isBlank()) {
                    _uiState.update { it.copy(isAuditingDoc = false, auditError = "Gemini returned an empty response.") }
                } else {
                    val base = s.auditResult ?: DocumentAuditEngine.auditText(fileName, text.length.toLong(), text)
                    _uiState.update {
                        it.copy(
                            isAuditingDoc = false,
                            auditResult = base.copy(summary = geminiText, usedGeminiAi = true, evidenceWarning = null)
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini audit timed out", e)
                _uiState.update { it.copy(isAuditingDoc = false, auditError = "Gemini audit timed out. Please retry.") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini audit failed", e)
                _uiState.update { it.copy(isAuditingDoc = false, auditError = e.localizedMessage ?: "Gemini audit failed.") }
            }
        }
    }

    // --- Dataset SAF Import ---
    fun importDatasetUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val (name, rows, validRows, missingCount) = withContext(Dispatchers.IO) {
                    val fn = queryFileName(context, uri) ?: "imported_dataset.csv"
                    val content = context.contentResolver.openInputStream(uri)?.use { it.bufferedReader().readText() }.orEmpty()
                    val lines = content.lines().filter { it.isNotBlank() && !it.startsWith("#") }
                    val isJson = fn.lowercase().endsWith(".json") || content.trimStart().startsWith("{") || content.trimStart().startsWith("[")
                    if (isJson) {
                        val objCount = Regex("\\{").findAll(content).count().coerceAtLeast(1)
                        val nulls = Regex(":\\s*null").findAll(content).count()
                        Tuple4(fn, objCount, objCount, nulls)
                    } else {
                        val dataRows = (lines.size - 1).coerceAtLeast(0)
                        val empties = lines.drop(1).sumOf { line -> line.split(",").count { it.trim().isEmpty() } }
                        Tuple4(fn, dataRows, dataRows, empties)
                    }
                }
                repository.recordDatasetImport(
                    ImportedDatasetEntity(
                        name = name,
                        format = if (name.lowercase().endsWith(".json")) "JSON" else "CSV",
                        recordCount = rows,
                        validRows = validRows,
                        missingValuesCount = missingCount,
                        provenance = "SAF Local Import"
                    )
                )
                _uiState.update { it.copy(snackbarMessage = "Validated & logged '$name' ($validRows rows, $missingCount missing cells).") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Dataset import error", e)
                _uiState.update { it.copy(snackbarMessage = "Import failed: ${e.localizedMessage}") }
            }
        }
    }

    // --- AI Research Assistant ---
    fun setUseGeminiCloudAi(enabled: Boolean) = _uiState.update { it.copy(useGeminiCloudAi = enabled, aiErrorBanner = null) }

    fun sendChatMessage(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || _uiState.value.isAiStreaming) return
        val s = _uiState.value
        val userMsg = ChatMessage(UUID.randomUUID().toString(), true, trimmed, System.currentTimeMillis(), "User")
        val placeholderId = UUID.randomUUID().toString()

        if (!s.useGeminiCloudAi) {
            val reply = aiRepository.answerLocally(
                trimmed, s.intersections, s.baselineMetrics ?: return,
                s.counterfactualComparison, s.agentFindings, s.optimizationResult,
                s.causalEstimate, s.uncertaintyReport
            )
            val botMsg = ChatMessage(placeholderId, false, reply, System.currentTimeMillis(), "Structured Query Engine")
            _uiState.update { it.copy(chatMessages = it.chatMessages + userMsg + botMsg, aiErrorBanner = null) }
            return
        }

        val contextBlock = buildGroundingContext(s)
        val fullPrompt = "LIVE PLATFORM CONTEXT:\n$contextBlock\n\nUSER QUESTION: $trimmed"
        val streamingMsg = ChatMessage(placeholderId, false, "", System.currentTimeMillis(), "Gemini (Firebase AI Logic)")
        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMsg + streamingMsg,
                isAiStreaming = true,
                aiErrorBanner = null
            )
        }

        viewModelScope.launch {
            try {
                val final = aiRepository.streamGroundedAnswer(fullPrompt) { partial ->
                    _uiState.update { state ->
                        state.copy(
                            chatMessages = state.chatMessages.map {
                                if (it.id == placeholderId) it.copy(text = partial) else it
                            }
                        )
                    }
                }
                if (final.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isAiStreaming = false,
                            aiErrorBanner = "Gemini returned an empty response.",
                            chatMessages = it.chatMessages.filterNot { m -> m.id == placeholderId }
                        )
                    }
                } else {
                    _uiState.update { it.copy(isAiStreaming = false) }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out", e)
                _uiState.update {
                    it.copy(
                        isAiStreaming = false,
                        aiErrorBanner = "Generation timed out. You can retry or switch to Structured Query Engine.",
                        chatMessages = it.chatMessages.filterNot { m -> m.id == placeholderId && m.text.isBlank() }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                _uiState.update {
                    it.copy(
                        isAiStreaming = false,
                        aiErrorBanner = e.localizedMessage ?: "Firebase AI call failed. Switch to Structured Query Engine for offline queries.",
                        chatMessages = it.chatMessages.filterNot { m -> m.id == placeholderId && m.text.isBlank() }
                    )
                }
            }
        }
    }

    private fun buildGroundingContext(s: RoadTwinUiState): String = buildString {
        appendLine("Dataset: Synthetic 18.6 km NH-44 rural highway stretch (5 nodes, 20 segments, seed=${s.globalSeed}).")
        s.intersections.forEach {
            appendLine("${it.id} ${it.name} (${it.zoneType}): posted=${it.postedSpeedKmh}km/h, sd=${"%.1f".format(it.speedStdDevKmh)}km/h, risk=${"%.1f".format(it.baselineRisk)}, light=${(it.lightingScore * 100).toInt()}%, crossing=${(it.crossingQuality * 100).toInt()}%, peds=${it.pedestrianVolumePerHr}/hr, gaps=${it.infrastructureDeficiencies.joinToString("; ")}")
        }
        s.baselineMetrics?.let {
            appendLine("Baseline Sim: speedRisk=${"%.1f".format(it.speedRiskIndex)}, safetyIndex=${"%.1f".format(it.networkSafetyIndex)}, speedSD=${"%.1f".format(it.speedDispersionKmh)}km/h, delay=${"%.1f".format(it.avgVehicleDelaySec)}s, conflicts=${it.simulatedConflicts} (crit=${it.criticalConflicts})")
        }
        s.counterfactualComparison?.let {
            appendLine("Counterfactual (${it.scenarioName}): risk ${"%.1f".format(it.baseline.relativeSafetyRisk)}->${"%.1f".format(it.counterfactual.relativeSafetyRisk)} (delta ${"%.1f".format(it.riskDeltaMean)}, 95%CI [${"%.1f".format(it.riskDeltaCiLow)},${"%.1f".format(it.riskDeltaCiHigh)}]), conflictRed=${"%.1f".format(it.conflictReductionPct)}%, cost=₹${"%.1f".format(it.estimatedCostLakhs)}L")
        }
        s.optimizationResult?.recommended?.let {
            appendLine("Budget Opt (₹${"%.1f".format(s.budgetLakhs)}L): spend=₹${"%.1f".format(it.totalCostLakhs)}L, items=${it.selectedInterventions.joinToString { iv -> "${iv.id}:${iv.title}(₹${iv.costLakhs}L)" }}")
        }
        s.causalEstimate?.let {
            appendLine("Causal (${it.treatmentId}->${it.outcomeId}): r=${"%.2f".format(it.observationalCorr)}, adjustedATE=${"%.2f".format(it.backdoorAteEstimate)}, adjustedSet=${it.adjustedSet}")
        }
        s.agentFindings.forEach {
            appendLine("${it.agentName}: score=${"%.1f".format(it.objectiveScore)}, conflict=${it.conflictsWith.firstOrNull().orEmpty()}")
        }
        s.uncertaintyReport?.let {
            appendLine("Uncertainty: bootstrapMean=${"%.1f".format(it.bootstrapMeanRisk)} CI=[${"%.1f".format(it.bootstrapCiLow)},${"%.1f".format(it.bootstrapCiHigh)}], F1=${"%.2f".format(it.baselineModelF1)}, ROC-AUC=${"%.2f".format(it.baselineModelRocAuc)}")
        }
    }

    // --- Report Exports ---
    fun exportPdfReport(context: Context, shareImmediately: Boolean = false) {
        val s = _uiState.value
        val bm = s.baselineMetrics ?: return
        viewModelScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    ReportExportEngine.generatePdfReport(
                        context, s.simParams, s.intersections, s.segments, bm,
                        s.counterfactualComparison, s.agentFindings, s.optimizationResult, s.uncertaintyReport
                    )
                }
                repository.recordReport(
                    GeneratedReportEntity(
                        title = file.name,
                        format = "PDF",
                        filePath = file.absolutePath,
                        sizeBytes = file.length(),
                        summary = "Executive research report (seed=${s.simParams.seed}, safety=${"%.1f".format(bm.networkSafetyIndex)})"
                    )
                )
                _uiState.update { it.copy(lastExportedFile = file, snackbarMessage = "PDF generated: ${file.name} (${file.length() / 1024} KB)") }
                if (shareImmediately) {
                    ReportExportEngine.shareFile(context, file, "application/pdf")
                }
            } catch (e: Exception) {
                Log.e(TAG, "PDF generation failed", e)
                _uiState.update { it.copy(snackbarMessage = "PDF export failed: ${e.localizedMessage}") }
            }
        }
    }

    fun exportCsvData(context: Context, shareImmediately: Boolean = false) {
        val s = _uiState.value
        viewModelScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    ReportExportEngine.generateCsvExport(context, s.intersections, s.segments, s.optimizationResult)
                }
                repository.recordReport(
                    GeneratedReportEntity(
                        title = file.name,
                        format = "CSV",
                        filePath = file.absolutePath,
                        sizeBytes = file.length(),
                        summary = "Corridor & optimal intervention CSV export"
                    )
                )
                _uiState.update { it.copy(lastExportedFile = file, snackbarMessage = "CSV exported: ${file.name}") }
                if (shareImmediately) {
                    ReportExportEngine.shareFile(context, file, "text/csv")
                }
            } catch (e: Exception) {
                Log.e(TAG, "CSV export failed", e)
                _uiState.update { it.copy(snackbarMessage = "CSV export failed: ${e.localizedMessage}") }
            }
        }
    }

    fun shareSavedReport(context: Context, entity: GeneratedReportEntity) {
        val file = File(entity.filePath)
        if (!file.exists()) {
            _uiState.update { it.copy(snackbarMessage = "Cached file no longer exists; regenerate report.") }
            return
        }
        val mime = if (entity.format == "PDF") "application/pdf" else "text/csv"
        ReportExportEngine.shareFile(context, file, mime)
    }

    // --- System Settings ---
    fun updateGlobalSeed(newSeed: Long) {
        _uiState.update { state ->
            val p = state.simParams.copy(seed = newSeed)
            val trajectories = HyderabadDatasetGenerator.generateTrajectories(newSeed, allSegments, allIntersections)
            val live = simEngine.initializeLiveSnapshot(p)
            val surr = SurrogateSafetyEngine.generateConflictAnalysis(newSeed, allIntersections, allSegments, state.filters.weather)
            val unc = UncertaintyEngine.generateReport(simEngine, p, allIntersections, allSegments, trajectories)
            state.copy(
                globalSeed = newSeed,
                simParams = p,
                trajectories = trajectories,
                liveSnapshot = live,
                baselineMetrics = live.metrics,
                commandTimeline = live.timeline,
                surrogateSummary = surr,
                uncertaintyReport = unc,
                snackbarMessage = "Global seed updated to $newSeed; synthetic telemetry regenerated."
            )
        }
    }

    fun updateReplications(count: Int) = _uiState.update { it.copy(replications = count.coerceIn(3, 12)) }

    fun clearLocalHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _uiState.update { it.copy(snackbarMessage = "Local simulation & audit history cleared.") }
        }
    }

    // --- Real-World GIS, GPS & Corridor Sync ---
    fun updateGisSearchQuery(q: String) {
        _gisState.update { it.copy(searchQuery = q, searchError = null) }
        gisSearchJob?.cancel()
        if (q.trim().length < 3) {
            if (q.isBlank()) _gisState.update { it.copy(searchResults = emptyList()) }
            return
        }
        gisSearchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(420)
            runGisSearch()
        }
    }

    fun applyGisQuickCategory(cat: String) {
        val currentCode = _gisState.value.corridor?.highwayCode ?: "NH-44"
        val query = when (cat.lowercase()) {
            "hospitals" -> "hospital $currentCode Telangana"
            "schools" -> "school $currentCode Telangana"
            "fuel" -> "fuel station $currentCode"
            "rest area" -> "rest area dhaba $currentCode"
            "villages" -> "village $currentCode Telangana"
            else -> cat
        }
        _gisState.update { it.copy(searchQuery = query, searchError = null) }
        runGisSearch()
    }

    private fun recordRecentSearch(label: String) {
        val clean = label.trim()
        if (clean.length < 2) return
        val updated = (listOf(clean) + _gisState.value.recentSearches.filterNot { it.equals(clean, ignoreCase = true) }).take(6)
        prefs.edit().putString("gis_recent_searches", updated.joinToString("|")).apply()
        _gisState.update { it.copy(recentSearches = updated) }
    }

    fun runGisSearch() {
        val q = _gisState.value.searchQuery.trim()
        if (q.length < 2) return
        viewModelScope.launch {
            _gisState.update { it.copy(isSearching = true, searchError = null) }
            gisApiClient.searchLocations(q)
                .onSuccess { res ->
                    _gisState.update { it.copy(isSearching = false, searchResults = res) }
                }
                .onFailure { err ->
                    _gisState.update { it.copy(isSearching = false, searchError = err.localizedMessage ?: "Search failed") }
                }
        }
    }

    fun selectGisSearchResult(res: GisSearchResult) {
        recordRecentSearch(res.shortName)
        _gisState.update { s ->
            val coord = GeoCoord(res.lat, res.lon)
            if (s.selectingEndpoint == "START") {
                s.copy(startName = res.shortName, startCoord = coord, searchResults = emptyList(), searchQuery = res.shortName)
            } else {
                s.copy(endName = res.shortName, endCoord = coord, searchResults = emptyList(), searchQuery = res.shortName)
            }
        }
        loadGisCorridorRoute()
    }

    fun selectHighwayPreset(preset: HighwayPreset) {
        _gisState.update {
            it.copy(
                activePresetId = preset.id,
                startName = preset.startName,
                startCoord = preset.start,
                endName = preset.endName,
                endCoord = preset.end,
                searchResults = emptyList()
            )
        }
        loadGisCorridorRoute(preset.code, preset.defaultPostedKmh)
    }

    fun setGisSelectingEndpoint(ep: String) = _gisState.update { it.copy(selectingEndpoint = ep) }

    fun onGisMapLongPress(lat: Double, lon: Double) {
        val label = "${"%.3f".format(lat)}, ${"%.3f".format(lon)}"
        _gisState.update { s ->
            if (s.selectingEndpoint == "START") s.copy(startName = "Pin $label", startCoord = GeoCoord(lat, lon))
            else s.copy(endName = "Pin $label", endCoord = GeoCoord(lat, lon))
        }
        loadGisCorridorRoute()
    }

    fun setGisLayerMode(mode: GisLayerMode) = _gisState.update {
        it.copy(layerMode = mode, is3DView = if (mode == GisLayerMode.TERRAIN_3D) true else it.is3DView)
    }
    fun toggleGisOverlay(key: GisOverlayKey) = _gisState.update {
        val next = if (key in it.enabledOverlays) it.enabledOverlays - key else it.enabledOverlays + key
        it.copy(enabledOverlays = next)
    }
    fun toggleGisLayerPanel() = _gisState.update { it.copy(isLayerPanelExpanded = !it.isLayerPanelExpanded) }
    fun selectGisSegment(id: String?) = _gisState.update { it.copy(selectedSegmentId = id) }
    fun toggleGisFullscreen() = _gisState.update { it.copy(isFullscreen = !it.isFullscreen) }
    fun toggleGisPanel() = _gisState.update { it.copy(isPanelExpanded = !it.isPanelExpanded) }
    fun toggleGis3D() = _gisState.update { it.copy(is3DView = !it.is3DView) }
    fun toggleGisMeasureDistance() = _gisState.update {
        it.copy(isMeasuringDistance = !it.isMeasuringDistance)
    }
    fun onGisMeasureUpdated(km: Double) = _gisState.update { it.copy(measuredDistanceKm = km) }
    fun onGisCameraChanged(lat: Double, lon: Double, zoom: Double, bearing: Double, pitch: Double) =
        _gisState.update {
            it.copy(cameraLat = lat, cameraLon = lon, cameraZoom = zoom, cameraBearing = bearing, cameraPitch = pitch)
        }
    fun toggleGisFollowGps() = _gisState.update { it.copy(followGps = !it.followGps) }

    fun importLiveWeatherToTwin() {
        val wx = _gisState.value.corridor?.weather ?: return
        updateSimParams { it.copy(weather = wx.mappedWeather) }
        _uiState.update {
            it.copy(snackbarMessage = "Imported live weather (${wx.conditionLabel}, ${"%.1f".format(wx.temperatureC)}°C) into Digital Twin.")
        }
    }

    fun selectGisAlternativeRoute(index: Int) {
        val cur = _gisState.value.corridor ?: return
        val alt = cur.alternativeRoutes.getOrNull(index) ?: return
        val preset = IndianHighwayPresets.presets.firstOrNull { it.id == _gisState.value.activePresetId }
        val posted = preset?.defaultPostedKmh ?: 80
        val updated = GisCorridorAnalyzer.buildCorridorAnalysis(
            highwayCode = cur.highwayCode,
            startName = cur.startName,
            endName = cur.endName,
            start = cur.start,
            end = cur.end,
            polyline = alt.polyline,
            totalDistanceMeters = alt.distanceMeters,
            durationSeconds = alt.durationSeconds,
            stepRoadNames = alt.roadNames,
            infraFeatures = cur.infraFeatures,
            weather = cur.weather,
            routeSource = alt.source,
            infraSource = cur.infraSource,
            isFallbackGeometry = cur.isFallbackGeometry,
            isFallbackInfra = cur.isFallbackInfra,
            defaultPostedKmh = posted,
            alternativeRoutes = cur.alternativeRoutes,
            selectedRouteIndex = index
        )
        _gisState.update {
            it.copy(
                corridor = updated,
                selectedSegmentId = updated.segments.maxByOrNull { seg -> seg.relativeRiskScore }?.id
            )
        }
        val transitions = SpeedTransitionEngine.analyzeTransitions(
            allIntersections, updated, updated.weather?.mappedWeather ?: _uiState.value.simParams.weather
        )
        val sat = SatelliteIntelligenceEngine.analyzeCorridorBaseline(updated)
        _uiState.update { ui ->
            ui.copy(
                speedTransitions = transitions,
                satelliteReport = sat,
                snackbarMessage = "Switched to ${alt.label} (${"%.1f".format(alt.distanceMeters / 1000.0)} km)"
            )
        }
    }

    fun loadGisCorridorRoute(
        overrideCode: String? = null,
        overridePostedKmh: Int = 80
    ) {
        val s = _gisState.value
        val preset = IndianHighwayPresets.presets.firstOrNull { it.id == s.activePresetId }
        val hwCode = overrideCode ?: preset?.code ?: "NH"
        val posted = preset?.defaultPostedKmh ?: overridePostedKmh

        viewModelScope.launch {
            _gisState.update { it.copy(isLoadingCorridor = true, corridorError = null) }

            val routesRes = gisApiClient.fetchRouteAlternatives(s.startCoord, s.endCoord)
            val isFallbackGeo = routesRes.isFailure
            val altList = routesRes.getOrNull()?.mapIndexed { idx, r ->
                com.example.data.model.GisAlternativeRoute(
                    id = "ALT-${idx + 1}",
                    label = if (idx == 0) "Fastest" else "Alt ${idx + 1}",
                    polyline = r.polyline,
                    distanceMeters = r.distanceMeters,
                    durationSeconds = r.durationSeconds,
                    roadNames = r.stepRoadNames,
                    source = r.source
                )
            }.orEmpty()
            val primary = altList.firstOrNull()
            val poly = primary?.polyline ?: GisCorridorAnalyzer.buildGeodesicFallback(s.startCoord, s.endCoord)
            val distM = primary?.distanceMeters ?: GisCorridorAnalyzer.polylineLengthMeters(poly)
            val durS = primary?.durationSeconds ?: (distM / 15.0)
            val names = primary?.roadNames ?: listOf("$hwCode Corridor")
            val routeSrc = primary?.source ?: "Offline Geodesic Fallback (OSRM unreachable)"

            val infraRes = gisApiClient.fetchInfrastructure(poly)
            val isFallbackInfra = infraRes.isFailure
            val infraList = infraRes.getOrDefault(emptyList())
            val infraSrc = if (isFallbackInfra) "Overpass unavailable" else "Overpass API (OpenStreetMap)"

            val mid = poly[poly.size / 2]
            val wxRes = gisApiClient.fetchCurrentWeather(mid)
            val wx = wxRes.getOrNull()

            val corridor = GisCorridorAnalyzer.buildCorridorAnalysis(
                highwayCode = hwCode,
                startName = s.startName,
                endName = s.endName,
                start = s.startCoord,
                end = s.endCoord,
                polyline = poly,
                totalDistanceMeters = distM,
                durationSeconds = durS,
                stepRoadNames = names,
                infraFeatures = infraList,
                weather = wx,
                routeSource = routeSrc,
                infraSource = infraSrc,
                isFallbackGeometry = isFallbackGeo,
                isFallbackInfra = isFallbackInfra,
                defaultPostedKmh = posted,
                alternativeRoutes = altList,
                selectedRouteIndex = 0
            )

            val errNote = if (isFallbackGeo) "Using geodesic fallback (OSRM offline). Risk analysis remains active."
            else if (isFallbackInfra) "Route loaded from OSRM; Overpass infra timed out." else null

            _gisState.update {
                it.copy(
                    isLoadingCorridor = false,
                    corridor = corridor,
                    corridorError = errNote,
                    selectedSegmentId = corridor.segments.maxByOrNull { seg -> seg.relativeRiskScore }?.id
                )
            }

            // Refresh transitions, satellite baseline, and weather report automatically
            val transitions = SpeedTransitionEngine.analyzeTransitions(
                allIntersections, corridor, wx?.mappedWeather ?: _uiState.value.simParams.weather
            )
            val sat = SatelliteIntelligenceEngine.analyzeCorridorBaseline(corridor)
            _uiState.update { ui ->
                ui.copy(speedTransitions = transitions, satelliteReport = sat)
            }
            refreshLiveWeatherForecast()
        }
    }

    fun startGpsTracking() {
        val ok = gpsTracker.startTracking(
            onUpdate = { loc ->
                _gisState.update {
                    it.copy(
                        gps = it.gps.copy(
                            isTracking = true,
                            hasPermission = true,
                            permissionDenied = false,
                            lat = loc.latitude,
                            lon = loc.longitude,
                            accuracyMeters = loc.accuracy,
                            speedMs = if (loc.hasSpeed()) loc.speed else null,
                            lastUpdatedMs = loc.time,
                            statusMessage = "Live GPS active (in-memory only, never saved)"
                        )
                    )
                }
            },
            onError = { msg ->
                _gisState.update {
                    it.copy(gps = it.gps.copy(isTracking = false, statusMessage = msg))
                }
            }
        )
        if (!ok) {
            _uiState.update { it.copy(snackbarMessage = _gisState.value.gps.statusMessage) }
        }
    }

    fun stopGpsTracking() {
        gpsTracker.stopTracking()
        _gisState.update {
            it.copy(
                gps = it.gps.copy(
                    isTracking = false,
                    lat = null,
                    lon = null,
                    accuracyMeters = null,
                    speedMs = null,
                    statusMessage = "Location tracking stopped & cleared from memory."
                )
            )
        }
    }

    fun onGpsPermissionDenied() {
        _gisState.update {
            it.copy(
                gps = it.gps.copy(
                    isTracking = false,
                    permissionDenied = true,
                    statusMessage = "Location permission denied. You can still search any Indian highway manually."
                )
            )
        }
    }

    fun generateDigitalTwinFromGisCorridor(navigateToTwin: Boolean = true) {
        val corridor = _gisState.value.corridor ?: run {
            _uiState.update { it.copy(snackbarMessage = "Load a highway corridor on the GIS Map first.") }
            return
        }
        val net = GisDigitalTwinBridge.toDigitalTwinNetwork(corridor)
        allIntersections = net.intersections
        allSegments = net.segments
        simEngine = TrafficSimulationEngine(allIntersections, allSegments, allInterventions)

        val wx = corridor.weather?.mappedWeather ?: _uiState.value.simParams.weather
        val p = _uiState.value.simParams.copy(weather = wx)
        val trajectories = HyderabadDatasetGenerator.generateTrajectories(p.seed, allSegments, allIntersections)
        val live = simEngine.initializeLiveSnapshot(p)
        val baseline = live.metrics ?: simEngine.evaluateSummary(p)
        val surr = SurrogateSafetyEngine.generateConflictAnalysis(p.seed, allIntersections, allSegments, wx)
        val speedAssess = SpeedIntelligenceEngine.assessNodes(allIntersections, wx)
        val graph = GraphRiskEngine.analyzeNetwork(allIntersections, allSegments)
        val opt = BudgetOptimizationEngine.optimize(allInterventions, _uiState.value.budgetLakhs, _uiState.value.optWeights)
        val agents = MultiAgentEngine.evaluateAll(allIntersections, allSegments, p, baseline, opt, surr)
        val cf = CounterfactualEngine.compareScenario(
            simEngine, allInterventions, "GIS Corridor Counterfactual", p,
            _uiState.value.selectedCounterfactualIds.toList(), _uiState.value.replications
        )
        val unc = UncertaintyEngine.generateReport(simEngine, p, allIntersections, allSegments, trajectories)
        val equity = VruEquityEngine.evaluate(allIntersections, allInterventions.filter { it.id in _uiState.value.selectedCounterfactualIds })
        val v2x = VirtualV2xEngine.simulate(_uiState.value.v2xConfig, baseline, allIntersections, wx, p.seed)
        val transitions = SpeedTransitionEngine.analyzeTransitions(allIntersections, corridor, wx)
        val evidence = EvidenceChainEngine.buildChain(corridor, baseline, _uiState.value.causalEstimate, cf, agents, opt, equity, unc, p.seed)

        _uiState.update { state ->
            state.copy(
                intersections = allIntersections,
                segments = allSegments,
                trajectories = trajectories,
                simParams = p,
                liveSnapshot = live,
                baselineMetrics = baseline,
                commandTimeline = live.timeline,
                surrogateSummary = surr,
                speedAssessments = speedAssess,
                graphAnalysis = graph,
                selectedGraphNodeId = allIntersections.firstOrNull()?.id ?: "GW-1",
                optimizationResult = opt,
                agentFindings = agents,
                counterfactualComparison = cf,
                uncertaintyReport = unc,
                vruEquityReport = equity,
                v2xResult = v2x,
                speedTransitions = transitions,
                evidenceReport = evidence,
                activeCorridorLabel = "${net.highwayCode}: ${net.corridorLabel} (${"%.1f".format(net.totalDistanceKm)} km)",
                isLiveGisTwinSynced = !corridor.isFallbackGeometry,
                currentDestination = if (navigateToTwin) AppDestination.DIGITAL_TWIN else state.currentDestination,
                snackbarMessage = "Digital Twin synced to ${net.highwayCode} (${"%.1f".format(net.totalDistanceKm)} km real geometry)."
            )
        }
        _gisState.update { it.copy(digitalTwinSyncedCorridorName = net.corridorLabel, lastTwinSyncMs = System.currentTimeMillis()) }
    }

    fun runCounterfactualFromGis() {
        generateDigitalTwinFromGisCorridor(navigateToTwin = false)
        navigateTo(AppDestination.COUNTERFACTUAL)
    }

    // --- RoadTwin-X Intelligence & Ecosystem Actions ---
    fun runAutonomousDiscovery(budgetLakhs: Double) {
        val disc = AutonomousDiscoveryEngine.discover(
            allInterventions, budgetLakhs, _uiState.value.optWeights, _uiState.value.globalSeed
        )
        _uiState.update {
            it.copy(
                budgetLakhs = budgetLakhs,
                discoveryResult = disc,
                snackbarMessage = "GA evaluated ${disc.evaluationsCount} portfolios in ${disc.executionTimeMs}ms."
            )
        }
    }

    fun applyDiscoveredPortfolioToCounterfactual(portfolio: DiscoveredPortfolio) {
        _uiState.update {
            it.copy(
                selectedCounterfactualIds = portfolio.interventionIds.toSet(),
                currentDestination = AppDestination.COUNTERFACTUAL
            )
        }
        runCounterfactualComparison()
    }

    fun refreshLiveWeatherForecast() {
        val coord = _gisState.value.corridor?.let { it.polyline[it.polyline.size / 2] }
            ?: _gisState.value.startCoord
        val baseRisk = _uiState.value.baselineMetrics?.speedRiskIndex ?: 58.0
        viewModelScope.launch {
            _uiState.update { it.copy(isWeatherLoading = true) }
            val cur = gisApiClient.fetchCurrentWeather(coord).getOrNull()
            val fc = gisApiClient.fetchHourlyForecast(coord, baseRisk).getOrDefault(emptyList())
            val peak = fc.maxByOrNull { it.relativeRiskIndex }
            val scenarios = WeatherCondition.entries.map {
                it.label to (baseRisk * (0.85 + (it.conflictMultiplier - 1.0) * 0.45)).coerceIn(20.0, 96.0)
            }
            val report = WeatherIntelligenceReport(
                corridorLabel = _uiState.value.activeCorridorLabel,
                current = cur,
                hourlyForecast = fc,
                scenarioComparison = scenarios,
                peakRiskHour = peak?.hourLabel ?: "—",
                peakRiskValue = peak?.relativeRiskIndex ?: baseRisk,
                uncertaintyPct = if (cur?.isLive == true) 5.2 else 11.5,
                freshnessLabel = if (cur?.isLive == true) "Open-Meteo live (${cur.observedAtIso.take(16)})" else "Offline scenario fallback",
                sourceNote = "Current observations & 24h forecast from Open-Meteo (no API key). Scenario bars are simulated."
            )
            _uiState.update { it.copy(isWeatherLoading = false, weatherReport = report) }
        }
    }

    fun updateV2xConfig(cfg: V2xConfig) {
        val base = _uiState.value.baselineMetrics ?: return
        val res = VirtualV2xEngine.simulate(cfg, base, allIntersections, _uiState.value.simParams.weather, _uiState.value.globalSeed)
        _uiState.update { it.copy(v2xConfig = cfg, v2xResult = res) }
    }

    fun analyzeSatelliteBitmap(fileName: String, bitmap: Bitmap) {
        val rep = SatelliteIntelligenceEngine.analyzeUploadedBitmap(fileName, bitmap)
        _uiState.update { it.copy(satelliteReport = rep, snackbarMessage = "Analyzed image pixels (RGB / ExG proxy).") }
    }

    fun runFederatedLearningSim() {
        val rounds = FederatedLearningEngine.runFederatedRounds(6, _uiState.value.globalSeed)
        _uiState.update { it.copy(federatedRounds = rounds, snackbarMessage = "Completed 6 FedAvg rounds across 4 simulated nodes.") }
    }

    fun captureTwinSnapshot(name: String, note: String) {
        val s = _uiState.value
        val metrics = s.baselineMetrics ?: return
        val eq = s.vruEquityReport?.compositeWithInterventions ?: 55.0
        val snap = TimeMachineEngine.captureSnapshot(name, "Bookmark", s.activeCorridorLabel, s.simParams, metrics, eq, note)
        viewModelScope.launch {
            repository.saveTwinSnapshot(snap)
            _uiState.update { it.copy(snackbarMessage = "Snapshot saved: ${snap.name}") }
        }
    }

    fun restoreTwinSnapshot(snap: TwinSnapshotEntity) {
        val wx = runCatching { WeatherCondition.valueOf(snap.weatherName) }.getOrDefault(WeatherCondition.CLEAR)
        val ids = snap.appliedInterventionsCsv.split(",").filter { it.isNotBlank() }.toSet()
        _uiState.update {
            it.copy(
                globalSeed = snap.seed,
                simParams = it.simParams.copy(seed = snap.seed, weather = wx, appliedInterventionIds = ids),
                selectedCounterfactualIds = ids.ifEmpty { it.selectedCounterfactualIds },
                snackbarMessage = "Restored snapshot '${snap.name}' (seed=${snap.seed})."
            )
        }
    }

    fun submitCitizenReport(
        lang: CitizenLanguage,
        originalText: String,
        lat: Double,
        lon: Double,
        photoUri: String?,
        hasVoiceNote: Boolean
    ) {
        viewModelScope.launch {
            val cat = CitizenIntelligenceEngine.categorize(originalText)
            val trans = CitizenIntelligenceEngine.translateToEnglishAdvisory(originalText, lang)
            val (clusterId, isDup) = CitizenIntelligenceEngine.assignClusterAndCheckDuplicate(
                originalText, cat, lat, lon, citizenReportsDb.value
            )
            val entity = CitizenReportEntity(
                id = "CR-${UUID.randomUUID().toString().take(7)}",
                languageCode = lang.code,
                category = cat,
                originalText = originalText,
                translatedEnglish = trans,
                lat = lat,
                lon = lon,
                photoUri = photoUri,
                hasVoiceNote = hasVoiceNote,
                status = "Submitted",
                clusterId = clusterId,
                isDuplicate = isDup
            )
            repository.submitCitizenReport(entity)
            _uiState.update { it.copy(snackbarMessage = "Report logged ($cat • Cluster $clusterId).") }
        }
    }

    fun advanceCitizenReportStatus(entity: CitizenReportEntity) {
        val next = CitizenIntelligenceEngine.nextStatus(entity.status)
        viewModelScope.launch {
            repository.updateCitizenReportStatus(entity.id, next.label)
        }
    }

    fun togglePostInterventionApproval(rec: PostInterventionRecordEntity) {
        viewModelScope.launch {
            repository.approvePostIntervention(rec.id, !rec.approvedForRecalibration)
            val updated = postInterventionsDb.value.map {
                if (it.id == rec.id) it.copy(approvedForRecalibration = !rec.approvedForRecalibration) else it
            }
            _uiState.update {
                it.copy(postInterventionSummary = PostInterventionLearningEngine.summarize(updated))
            }
        }
    }

    // --- Ecosystem Portal, Auth & Operations Actions ---
    fun switchDemoRole(role: UserRole) {
        val sess = LocalAuthManager.seedDemoSession(role)
        _uiState.update {
            it.copy(
                session = sess,
                authError = null,
                snackbarMessage = "Switched to demo account: ${role.label}"
            )
        }
    }

    fun enterPortal(portal: PortalType) {
        val dest = when (portal) {
            PortalType.GOVERNMENT -> AppDestination.COMMAND_CENTER
            PortalType.DRIVER -> AppDestination.DRIVER_PORTAL
            PortalType.CITIZEN -> AppDestination.CITIZEN_INTEL
        }
        val targetRole = when (portal) {
            PortalType.GOVERNMENT -> if (_uiState.value.session.role.portal == PortalType.GOVERNMENT) _uiState.value.session.role else UserRole.GOV_AUTHORITY
            PortalType.DRIVER -> UserRole.DRIVER
            PortalType.CITIZEN -> UserRole.CITIZEN
        }
        _uiState.update {
            it.copy(
                session = if (it.session.isDemoAccount) LocalAuthManager.seedDemoSession(targetRole) else it.session.copy(portal = portal),
                currentDestination = dest
            )
        }
    }

    fun loginLocal(email: String, password: String) {
        viewModelScope.launch {
            val acc = repository.findUserByEmail(email.trim())
            if (acc == null || !LocalAuthManager.verifyPassword(password, acc.passwordSalt, acc.passwordHash)) {
                _uiState.update { it.copy(authError = "Invalid email or password.") }
            } else {
                val sess = LocalAuthManager.toSession(acc)
                _uiState.update {
                    it.copy(
                        session = sess,
                        authError = null,
                        snackbarMessage = "Signed in as ${sess.displayName} (${sess.role.label})"
                    )
                }
            }
        }
    }

    fun registerLocal(name: String, email: String, password: String, role: UserRole) {
        viewModelScope.launch {
            val existing = repository.findUserByEmail(email.trim())
            if (existing != null) {
                _uiState.update { it.copy(authError = "An account with this email already exists.") }
                return@launch
            }
            LocalAuthManager.createRegisteredUser(name, email, password, role)
                .onSuccess { entity ->
                    repository.insertUserAccount(entity)
                    val sess = LocalAuthManager.toSession(entity)
                    _uiState.update {
                        it.copy(
                            session = sess,
                            authError = null,
                            snackbarMessage = "Created ${sess.role.label} account (local storage)."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(authError = err.message ?: "Registration failed.") }
                }
        }
    }

    fun signOutToDemo() {
        _uiState.update {
            it.copy(
                session = LocalAuthManager.seedDemoSession(UserRole.GOV_AUTHORITY),
                authError = null,
                snackbarMessage = "Signed out to Government Authority Demo session."
            )
        }
    }

    fun createAdvisoryBoard(name: String, segment: String, type: AdvisoryBoardType, lang: CitizenLanguage, message: String, schedule: String) {
        if (!_uiState.value.session.role.canManageBoards) {
            _uiState.update { it.copy(snackbarMessage = "Role requires Engineer/Authority access to create boards.") }
            return
        }
        val anchor = allIntersections.firstOrNull()
        val entity = AdvisoryBoardEntity(
            id = "VMS-${UUID.randomUUID().toString().take(4).uppercase()}",
            name = name,
            corridorSegment = segment,
            lat = anchor?.lat ?: 17.13,
            lon = anchor?.lon ?: 78.28,
            boardType = type.label,
            languageCode = lang.code,
            message = message,
            scheduleLabel = schedule,
            status = AdvisoryBoardStatus.SCHEDULED.label
        )
        viewModelScope.launch {
            repository.upsertAdvisoryBoard(entity)
            repository.postNotification(AppNotificationEntity("N-${UUID.randomUUID().toString().take(5)}", "Board Scheduled", "${entity.name} (${entity.boardType})", "BOARD", false))
            _uiState.update { it.copy(snackbarMessage = "Virtual board ${entity.id} scheduled.") }
        }
    }

    fun cycleAdvisoryBoardStatus(board: AdvisoryBoardEntity) {
        val all = AdvisoryBoardStatus.entries
        val idx = all.indexOfFirst { it.label == board.status }
        val next = all[(idx + 1) % all.size]
        viewModelScope.launch {
            repository.updateAdvisoryBoardStatus(board.id, next.label)
        }
    }

    fun submitAnimalCrossingReport(species: String, severity: RiskSeverity, seasonNote: String, desc: String, lat: Double, lon: Double, photoUri: String?) {
        viewModelScope.launch {
            val entity = AnimalCrossingReportEntity(
                id = "WL-${UUID.randomUUID().toString().take(5).uppercase()}",
                species = species,
                severity = severity.label,
                verified = false,
                seasonNote = seasonNote,
                lat = lat,
                lon = lon,
                description = desc,
                photoUri = photoUri
            )
            repository.submitAnimalReport(entity)
            _uiState.update { it.copy(snackbarMessage = "Animal crossing observation logged (Unverified).") }
        }
    }

    fun toggleAnimalReportVerified(report: AnimalCrossingReportEntity) {
        viewModelScope.launch {
            repository.setAnimalReportVerified(report.id, !report.verified)
        }
    }

    fun createGovProposal(title: String, dept: String, budgetLakhs: Double, targetDate: String) {
        viewModelScope.launch {
            val entity = GovernmentProjectEntity(
                id = "PRJ-${UUID.randomUUID().toString().take(4).uppercase()}",
                title = title,
                department = dept,
                priority = "High",
                statusName = ProjectStatus.PROPOSED.name,
                budgetLakhs = budgetLakhs,
                targetDate = targetDate,
                inspectionEvidence = "Pending engineering attachment",
                approvedBy = null,
                linkedInterventionId = null
            )
            repository.upsertGovProject(entity)
            repository.postNotification(AppNotificationEntity("N-${UUID.randomUUID().toString().take(5)}", "Proposal Submitted", "${entity.title} (₹${"%.1f".format(budgetLakhs)}L)", "PROJECT", false))
            _uiState.update { it.copy(snackbarMessage = "Proposal ${entity.id} added to Kanban board.") }
        }
    }

    fun advanceGovProjectStage(project: GovernmentProjectEntity) {
        val all = ProjectStatus.entries
        val idx = all.indexOfFirst { it.name == project.statusName }
        if (idx < 0 || idx >= all.lastIndex) return
        val next = all[idx + 1]
        val session = _uiState.value.session
        if (next == ProjectStatus.APPROVED && !session.role.canApproveProjects) {
            _uiState.update { it.copy(snackbarMessage = "Approval requires Government Authority or Admin role.") }
            return
        }
        val approver = if (next == ProjectStatus.APPROVED) session.displayName else null
        viewModelScope.launch {
            repository.updateGovProjectStatus(project.id, next.name, approver)
            if (next == ProjectStatus.POST_EVALUATION) {
                repository.savePostIntervention(
                    PostInterventionRecordEntity(
                        id = "PI-${project.id}",
                        interventionTitle = "${project.title} (Linked Evaluation)",
                        corridorName = _uiState.value.activeCorridorLabel.take(26),
                        preRisk = 72.0,
                        postRisk = 62.5,
                        predictedReductionPct = 14.0,
                        observedReductionPct = 13.2,
                        sampleDays = 30,
                        dataQualityLabel = "Project Kanban Link (Synthetic)",
                        modelVersion = "baseline",
                        approvedForRecalibration = false
                    )
                )
                _uiState.update { it.copy(snackbarMessage = "${project.id} linked to Post-Intervention Learning.") }
            }
        }
    }

    fun updateSocioeconomicInputs(inputs: SocioeconomicInputs) {
        _uiState.update { it.copy(socioeconomicResult = SocioeconomicEngine.calculate(inputs)) }
    }

    fun saveDriverTrip(origin: String, destination: String) {
        val len = _uiState.value.baselineMetrics?.highwayLengthKm ?: 18.6
        val boards = advisoryBoardsDb.value.count { it.status.contains("Active", true) }
        val schools = _uiState.value.schoolZones.size
        viewModelScope.launch {
            repository.saveTrip(
                SavedTripEntity(
                    id = "TRP-${UUID.randomUUID().toString().take(5).uppercase()}",
                    origin = origin.trim(),
                    destination = destination.trim(),
                    corridorName = _uiState.value.activeCorridorLabel.take(28),
                    distanceKm = len,
                    advisorySummary = "$schools school zones • $boards active virtual advisories"
                )
            )
            _uiState.update { it.copy(snackbarMessage = "Trip brief saved locally.") }
        }
    }

    fun deleteDriverTrip(id: String) {
        viewModelScope.launch { repository.deleteTrip(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { repository.markAllNotificationsRead() }
    }

    override fun onCleared() {
        super.onCleared()
        simLoopJob?.cancel()
        gpsTracker.stopTracking()
    }

    private fun queryFileName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
