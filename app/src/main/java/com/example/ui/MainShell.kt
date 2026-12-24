package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.AltRoute
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CellTower
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Dataset
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DeviceHub
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ModelTraining
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.SatelliteAlt
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Signpost
import androidx.compose.material.icons.outlined.Traffic
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppNotificationEntity
import com.example.data.model.AppDestination
import com.example.data.model.AuthenticatedSession
import com.example.ui.screens.ActionTrackingScreen
import com.example.ui.screens.AdvisoryBoardsScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AnimalCrossingScreen
import com.example.ui.screens.ArInfrastructureScreen
import com.example.ui.screens.AutonomousDiscoveryScreen
import com.example.ui.screens.BudgetOptimizationScreen
import com.example.ui.screens.CausalLabScreen
import com.example.ui.screens.CitizenIntelligenceScreen
import com.example.ui.screens.CommandCenterScreen
import com.example.ui.screens.CounterfactualScreen
import com.example.ui.screens.DatasetManagementScreen
import com.example.ui.screens.DigitalTwinScreen
import com.example.ui.screens.DriverPortalScreen
import com.example.ui.screens.EvidenceExplorerScreen
import com.example.ui.screens.FederatedLearningScreen
import com.example.ui.screens.GisCommandCenterScreen
import com.example.ui.screens.GoldenHourScreen
import com.example.ui.screens.GraphRiskScreen
import com.example.ui.screens.InfraPassportScreen
import com.example.ui.screens.InfrastructureAuditScreen
import com.example.ui.screens.MultiAgentScreen
import com.example.ui.screens.NearMissScreen
import com.example.ui.screens.PolicyImpactScreen
import com.example.ui.screens.PortalAuthScreen
import com.example.ui.screens.PostInterventionScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.RestFacilitiesScreen
import com.example.ui.screens.SatelliteObservatoryScreen
import com.example.ui.screens.SchoolZoneScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocioeconomicScreen
import com.example.ui.screens.SpeedTransitionScreen
import com.example.ui.screens.TimeMachineScreen
import com.example.ui.screens.UncertaintyScreen
import com.example.ui.screens.VirtualV2xScreen
import com.example.ui.screens.VruEquityScreen
import com.example.ui.screens.WeatherIntelligenceScreen
import com.example.ui.theme.RoadTwinColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadTwinMainShell(viewModel: RoadTwinViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val gisState by viewModel.gisState.collectAsStateWithLifecycle()
    val reportsHistory by viewModel.generatedReportsDb.collectAsStateWithLifecycle()
    val importedDatasets by viewModel.importedDatasetsDb.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogsDb.collectAsStateWithLifecycle()
    val twinSnapshots by viewModel.twinSnapshotsDb.collectAsStateWithLifecycle()
    val citizenReports by viewModel.citizenReportsDb.collectAsStateWithLifecycle()
    val postInterventions by viewModel.postInterventionsDb.collectAsStateWithLifecycle()
    val advisoryBoards by viewModel.advisoryBoardsDb.collectAsStateWithLifecycle()
    val animalReports by viewModel.animalReportsDb.collectAsStateWithLifecycle()
    val infraPassports by viewModel.infraPassportsDb.collectAsStateWithLifecycle()
    val govProjects by viewModel.govProjectsDb.collectAsStateWithLifecycle()
    val savedTrips by viewModel.savedTripsDb.collectAsStateWithLifecycle()
    val notifications by viewModel.notificationsDb.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showNotifications by remember { mutableStateOf(false) }
    var sidebarCollapsed by remember { mutableStateOf(false) }

    val unreadCount = notifications.count { !it.isRead }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    BackHandler(enabled = state.currentDestination != AppDestination.COMMAND_CENTER || drawerState.isOpen) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.navigateBack()
        }
    }

    if (showNotifications) {
        NotificationCenterDialog(
            notifications = notifications,
            onMarkAllRead = { viewModel.markAllNotificationsRead() },
            onDismiss = { showNotifications = false }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        val mainContent: @Composable (Boolean) -> Unit = { showMenuButton ->
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = state.currentDestination.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "RoadTwin-X • ${state.session.role.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        navigationIcon = {
                            if (showMenuButton) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_drawer_button")
                                ) {
                                    Icon(Icons.Outlined.Menu, contentDescription = "Open navigation menu")
                                }
                            } else if (state.currentDestination != AppDestination.COMMAND_CENTER) {
                                IconButton(onClick = { viewModel.navigateBack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showNotifications = true },
                                modifier = Modifier.testTag("topbar_notifications_button")
                            ) {
                                Box {
                                    Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                                    if (unreadCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(RoadTwinColors.semantic.critical)
                                                .align(Alignment.TopEnd)
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { viewModel.launchInteractiveDemo() },
                                modifier = Modifier.testTag("topbar_demo_button")
                            ) {
                                Icon(Icons.Outlined.PlayArrow, contentDescription = "Launch Interactive Demo", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(
                                onClick = { viewModel.toggleTheme() },
                                modifier = Modifier.testTag("toggle_theme_button")
                            ) {
                                Icon(
                                    if (state.isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                    contentDescription = if (state.isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = RoadTwinColors.semantic.sidebarBg,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                },
                bottomBar = {
                    if (state.isDemoModeActive && state.demoSteps.isNotEmpty()) {
                        DemoModeBar(
                            stepIndex = state.demoStepIndex,
                            totalSteps = state.demoSteps.size,
                            title = state.demoSteps[state.demoStepIndex].title,
                            detail = state.demoSteps[state.demoStepIndex].detail,
                            onNext = { viewModel.advanceDemoStep() },
                            onClose = { viewModel.closeDemoMode() }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    when (state.currentDestination) {
                        AppDestination.COMMAND_CENTER -> CommandCenterScreen(
                            state = state,
                            filteredIntersections = viewModel.filteredIntersections(state.filters),
                            filteredSegments = viewModel.filteredSegments(state.filters),
                            activeBoardsCount = advisoryBoards.count { it.status.contains("Active", true) },
                            citizenReportsCount = citizenReports.size,
                            projectsCount = govProjects.size,
                            onLaunchDemo = { viewModel.launchInteractiveDemo() },
                            onNavigate = { viewModel.navigateTo(it) },
                            onRoadCategoryChange = { cat -> viewModel.updateFilters { it.copy(roadCategory = cat) } },
                            onTimeRangeChange = { tr -> viewModel.updateFilters { it.copy(timeRange = tr) } },
                            onWeatherChange = { w -> viewModel.updateFilters { it.copy(weather = w) } },
                            onSeverityChange = { s -> viewModel.updateFilters { it.copy(severity = s) } }
                        )
                        AppDestination.PORTAL_AUTH -> PortalAuthScreen(
                            session = state.session,
                            authError = state.authError,
                            onSwitchDemoRole = { viewModel.switchDemoRole(it) },
                            onLogin = { e, p -> viewModel.loginLocal(e, p) },
                            onRegister = { n, e, p, r -> viewModel.registerLocal(n, e, p, r) },
                            onSignOutToDemo = { viewModel.signOutToDemo() },
                            onEnterPortal = { viewModel.enterPortal(it) }
                        )
                        AppDestination.DRIVER_PORTAL -> DriverPortalScreen(
                            corridorLabel = state.activeCorridorLabel,
                            corridorLengthKm = state.baselineMetrics?.highwayLengthKm ?: 18.6,
                            weather = state.weatherReport,
                            advisoryBoards = advisoryBoards,
                            restReport = state.restReport,
                            goldenHour = state.goldenHourReport,
                            savedTrips = savedTrips,
                            onSaveTrip = { o, d -> viewModel.saveDriverTrip(o, d) },
                            onDeleteTrip = { viewModel.deleteDriverTrip(it) },
                            onOpenGisMap = { viewModel.navigateTo(AppDestination.GIS_MAP) }
                        )
                        AppDestination.ADVISORY_BOARDS -> AdvisoryBoardsScreen(
                            boards = advisoryBoards,
                            canManage = state.session.role.canManageBoards,
                            onCreateBoard = { n, seg, t, l, m, sch -> viewModel.createAdvisoryBoard(n, seg, t, l, m, sch) },
                            onCycleStatus = { viewModel.cycleAdvisoryBoardStatus(it) }
                        )
                        AppDestination.GOLDEN_HOUR -> GoldenHourScreen(report = state.goldenHourReport)
                        AppDestination.SCHOOL_ZONES -> SchoolZoneScreen(zones = state.schoolZones)
                        AppDestination.ANIMAL_CROSSING -> AnimalCrossingScreen(
                            reports = animalReports,
                            defaultLat = gisState.startCoord.lat,
                            defaultLon = gisState.startCoord.lon,
                            canVerify = state.session.role.isPrivileged,
                            onSubmitReport = { sp, sev, sea, desc, lat, lon, p -> viewModel.submitAnimalCrossingReport(sp, sev, sea, desc, lat, lon, p) },
                            onToggleVerified = { viewModel.toggleAnimalReportVerified(it) }
                        )
                        AppDestination.REST_FACILITIES -> RestFacilitiesScreen(report = state.restReport)
                        AppDestination.INFRA_PASSPORT -> InfraPassportScreen(passports = infraPassports)
                        AppDestination.ACTION_TRACKING -> ActionTrackingScreen(
                            projects = govProjects,
                            canApprove = state.session.role.canApproveProjects,
                            approverLabel = "${state.session.displayName} (${state.session.role.label})",
                            onCreateProposal = { t, d, b, dt -> viewModel.createGovProposal(t, d, b, dt) },
                            onAdvanceStage = { viewModel.advanceGovProjectStage(it) }
                        )
                        AppDestination.SOCIOECONOMIC -> SocioeconomicScreen(
                            result = state.socioeconomicResult,
                            onInputsChange = { viewModel.updateSocioeconomicInputs(it) }
                        )
                        AppDestination.GIS_MAP -> GisCommandCenterScreen(
                            gis = gisState,
                            citizenReports = citizenReports,
                            animalReports = animalReports,
                            govProjects = govProjects,
                            infraPassports = infraPassports,
                            onSearchQueryChange = { viewModel.updateGisSearchQuery(it) },
                            onRunSearch = { viewModel.runGisSearch() },
                            onSelectSearchResult = { viewModel.selectGisSearchResult(it) },
                            onApplyQuickCategory = { viewModel.applyGisQuickCategory(it) },
                            onSelectPreset = { viewModel.selectHighwayPreset(it) },
                            onSelectAlternativeRoute = { viewModel.selectGisAlternativeRoute(it) },
                            onSetSelectingEndpoint = { viewModel.setGisSelectingEndpoint(it) },
                            onMapLongPress = { lat, lon -> viewModel.onGisMapLongPress(lat, lon) },
                            onLoadCorridor = { viewModel.loadGisCorridorRoute() },
                            onSetLayerMode = { viewModel.setGisLayerMode(it) },
                            onToggleOverlay = { viewModel.toggleGisOverlay(it) },
                            onToggleLayerPanel = { viewModel.toggleGisLayerPanel() },
                            onSelectSegment = { viewModel.selectGisSegment(it) },
                            onToggleFullscreen = { viewModel.toggleGisFullscreen() },
                            onTogglePanel = { viewModel.toggleGisPanel() },
                            onToggle3D = { viewModel.toggleGis3D() },
                            onToggleMeasureDistance = { viewModel.toggleGisMeasureDistance() },
                            onMeasureUpdated = { viewModel.onGisMeasureUpdated(it) },
                            onCameraChanged = { la, lo, z, b, p -> viewModel.onGisCameraChanged(la, lo, z, b, p) },
                            onToggleFollowGps = { viewModel.toggleGisFollowGps() },
                            onStartGps = { viewModel.startGpsTracking() },
                            onStopGps = { viewModel.stopGpsTracking() },
                            onPermissionDenied = { viewModel.onGpsPermissionDenied() },
                            onImportWeatherToTwin = { viewModel.importLiveWeatherToTwin() },
                            onAnalyzeSegment = { viewModel.navigateTo(AppDestination.SPEED_TRANSITION) },
                            onGenerateDigitalTwin = { viewModel.generateDigitalTwinFromGisCorridor(true) },
                            onOpenInfraPassport = { viewModel.navigateTo(AppDestination.INFRA_PASSPORT) },
                            onRunCounterfactual = { viewModel.runCounterfactualFromGis() },
                            onGenerateReport = { viewModel.navigateTo(AppDestination.REPORTS) }
                        )
                        AppDestination.SPEED_TRANSITION -> SpeedTransitionScreen(
                            transitions = state.speedTransitions,
                            hasLiveCorridor = gisState.corridor != null && gisState.corridor?.isFallbackGeometry == false,
                            onOpenGisMap = { viewModel.navigateTo(AppDestination.GIS_MAP) }
                        )
                        AppDestination.AUTONOMOUS_DISCOVERY -> AutonomousDiscoveryScreen(
                            result = state.discoveryResult,
                            budgetLakhs = state.budgetLakhs,
                            onRunDiscovery = { viewModel.runAutonomousDiscovery(it) },
                            onApplyPortfolioToCounterfactual = { viewModel.applyDiscoveredPortfolioToCounterfactual(it) }
                        )
                        AppDestination.EVIDENCE_EXPLORER -> EvidenceExplorerScreen(report = state.evidenceReport)
                        AppDestination.WEATHER_INTEL -> WeatherIntelligenceScreen(
                            report = state.weatherReport,
                            isLoading = state.isWeatherLoading,
                            onRefreshWeather = { viewModel.refreshLiveWeatherForecast() }
                        )
                        AppDestination.VIRTUAL_V2X -> VirtualV2xScreen(
                            config = state.v2xConfig,
                            result = state.v2xResult,
                            onConfigChange = { viewModel.updateV2xConfig(it) }
                        )
                        AppDestination.SATELLITE_OBS -> SatelliteObservatoryScreen(
                            report = state.satelliteReport,
                            onAnalyzeBitmap = { name, bmp -> viewModel.analyzeSatelliteBitmap(name, bmp) }
                        )
                        AppDestination.AR_INFRA -> ArInfrastructureScreen()
                        AppDestination.ROAD_USER_EQUITY -> VruEquityScreen(report = state.vruEquityReport)
                        AppDestination.CITIZEN_INTEL -> CitizenIntelligenceScreen(
                            reports = citizenReports,
                            defaultLat = gisState.corridor?.polyline?.let { it[it.size / 2].lat } ?: gisState.startCoord.lat,
                            defaultLon = gisState.corridor?.polyline?.let { it[it.size / 2].lon } ?: gisState.startCoord.lon,
                            onSubmitReport = { l, txt, lat, lon, photo, voice ->
                                viewModel.submitCitizenReport(l, txt, lat, lon, photo, voice)
                            },
                            onAdvanceStatus = { viewModel.advanceCitizenReportStatus(it) }
                        )
                        AppDestination.TIME_MACHINE -> TimeMachineScreen(
                            snapshots = twinSnapshots,
                            onCaptureSnapshot = { n, note -> viewModel.captureTwinSnapshot(n, note) },
                            onRestoreSnapshot = { viewModel.restoreTwinSnapshot(it) }
                        )
                        AppDestination.FEDERATED_LEARNING -> FederatedLearningScreen(
                            rounds = state.federatedRounds,
                            onRunSimulation = { viewModel.runFederatedLearningSim() }
                        )
                        AppDestination.POST_INTERVENTION -> PostInterventionScreen(
                            records = postInterventions,
                            summary = state.postInterventionSummary,
                            onToggleApproval = { viewModel.togglePostInterventionApproval(it) }
                        )
                        AppDestination.DIGITAL_TWIN -> DigitalTwinScreen(
                            state = state,
                            gisCorridor = gisState.corridor,
                            onStart = { viewModel.startLiveSimulation() },
                            onPause = { viewModel.pauseLiveSimulation() },
                            onReset = { viewModel.resetLiveSimulation() },
                            onImportLiveWeather = { viewModel.importLiveWeatherToTwin() },
                            onUpdateParams = { viewModel.updateSimParams(it) }
                        )
                        AppDestination.NEAR_MISS -> NearMissScreen(state = state)
                        AppDestination.CAUSAL_LAB -> CausalLabScreen(
                            state = state,
                            onToggleEdge = { f, t -> viewModel.toggleCausalEdge(f, t) },
                            onAddEdge = { f, t -> viewModel.addCausalEdge(f, t) },
                            onSelectQuery = { tr, out -> viewModel.updateCausalQuery(tr, out) },
                            onToggleConfounder = { viewModel.toggleConfounder(it) }
                        )
                        AppDestination.COUNTERFACTUAL -> CounterfactualScreen(
                            state = state,
                            onToggleIntervention = { viewModel.toggleCounterfactualIntervention(it) },
                            onRunComparison = { viewModel.runCounterfactualComparison() }
                        )
                        AppDestination.MULTI_AGENT -> MultiAgentScreen(
                            state = state,
                            onSelectAgent = { viewModel.selectAgent(it) },
                            onRerun = { viewModel.rerunMultiAgentEvaluation() }
                        )
                        AppDestination.GRAPH_RISK -> GraphRiskScreen(
                            state = state,
                            onSelectNode = { viewModel.selectGraphNode(it) },
                            onSetColorMode = { viewModel.setGraphColorMode(it) }
                        )
                        AppDestination.POLICY_IMPACT -> PolicyImpactScreen(
                            state = state,
                            onAddPolicy = { n, c, sc, b, d, sf, ef, p, nt ->
                                viewModel.addCustomPolicy(n, c, sc, b, d, sf, ef, p, nt)
                            }
                        )
                        AppDestination.BUDGET_OPTIMIZATION -> BudgetOptimizationScreen(
                            state = state,
                            onBudgetChange = { viewModel.updateBudget(it) },
                            onWeightsChange = { viewModel.updateOptWeights(it) },
                            onApplyToCounterfactual = { viewModel.applyPortfolioToCounterfactual() }
                        )
                        AppDestination.UNCERTAINTY -> UncertaintyScreen(
                            state = state,
                            onRecompute = { viewModel.recomputeUncertainty() }
                        )
                        AppDestination.INFRASTRUCTURE_AUDIT -> InfrastructureAuditScreen(
                            state = state,
                            onRunSampleAudit = { viewModel.runSampleDocumentAudit() },
                            onAuditUri = { ctx, uri -> viewModel.auditUriDocument(ctx, uri) },
                            onRunGeminiDeepAudit = { viewModel.runGeminiDeepAudit() }
                        )
                        AppDestination.AI_ASSISTANT -> AiAssistantScreen(
                            state = state,
                            onToggleCloudAi = { viewModel.setUseGeminiCloudAi(it) },
                            onSendMessage = { viewModel.sendChatMessage(it) }
                        )
                        AppDestination.REPORTS -> ReportsScreen(
                            state = state,
                            reportsHistory = reportsHistory,
                            onExportPdf = { ctx, share -> viewModel.exportPdfReport(ctx, share) },
                            onExportCsv = { ctx, share -> viewModel.exportCsvData(ctx, share) },
                            onShareReport = { ctx, entity -> viewModel.shareSavedReport(ctx, entity) }
                        )
                        AppDestination.DATASET_MGMT -> DatasetManagementScreen(
                            state = state,
                            importedDatasets = importedDatasets,
                            onImportUri = { ctx, uri -> viewModel.importDatasetUri(ctx, uri) },
                            onExportCsv = { ctx, share -> viewModel.exportCsvData(ctx, share) }
                        )
                        AppDestination.SETTINGS -> SettingsScreen(
                            state = state,
                            auditLogs = auditLogs,
                            onToggleTheme = { viewModel.toggleTheme() },
                            onSeedChange = { viewModel.updateGlobalSeed(it) },
                            onReplicationsChange = { viewModel.updateReplications(it) },
                            onToggleCloudAi = { viewModel.setUseGeminiCloudAi(it) },
                            onClearHistory = { viewModel.clearLocalHistory() }
                        )
                    }
                }
            }
        }

        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier
                        .width(if (sidebarCollapsed) 68.dp else 276.dp)
                        .fillMaxHeight(),
                    color = RoadTwinColors.semantic.sidebarBg,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    SidebarContent(
                        current = state.currentDestination,
                        session = state.session,
                        isDarkTheme = state.isDarkTheme,
                        collapsed = sidebarCollapsed,
                        onToggleCollapsed = { sidebarCollapsed = !sidebarCollapsed },
                        onToggleTheme = { viewModel.toggleTheme() },
                        onSelect = { viewModel.navigateTo(it) }
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    mainContent(false)
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = RoadTwinColors.semantic.sidebarBg,
                        modifier = Modifier.width(304.dp)
                    ) {
                        SidebarContent(
                            current = state.currentDestination,
                            session = state.session,
                            isDarkTheme = state.isDarkTheme,
                            collapsed = false,
                            onToggleCollapsed = null,
                            onToggleTheme = { viewModel.toggleTheme() },
                            onSelect = {
                                viewModel.navigateTo(it)
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                }
            ) {
                mainContent(true)
            }
        }
    }
}

private val sidebarCategoryOrder = listOf(
    "COMMAND CENTRE",
    "GEOSPATIAL INTELLIGENCE",
    "DIGITAL TWIN LABORATORY",
    "AI SAFETY INTELLIGENCE",
    "INFRASTRUCTURE MANAGEMENT",
    "INTERVENTION PLANNING",
    "GOVERNMENT OPERATIONS",
    "CITIZEN INTELLIGENCE",
    "REPORTS AND ANALYTICS",
    "SETTINGS"
)

private fun sidebarCategory(dest: AppDestination): String = when (dest) {
    AppDestination.COMMAND_CENTER,
    AppDestination.PORTAL_AUTH,
    AppDestination.DRIVER_PORTAL -> "COMMAND CENTRE"

    AppDestination.GIS_MAP,
    AppDestination.WEATHER_INTEL,
    AppDestination.SATELLITE_OBS,
    AppDestination.SPEED_TRANSITION -> "GEOSPATIAL INTELLIGENCE"

    AppDestination.DIGITAL_TWIN,
    AppDestination.VIRTUAL_V2X,
    AppDestination.AR_INFRA,
    AppDestination.TIME_MACHINE -> "DIGITAL TWIN LABORATORY"

    AppDestination.CAUSAL_LAB,
    AppDestination.NEAR_MISS,
    AppDestination.MULTI_AGENT,
    AppDestination.GRAPH_RISK,
    AppDestination.EVIDENCE_EXPLORER,
    AppDestination.FEDERATED_LEARNING,
    AppDestination.POST_INTERVENTION,
    AppDestination.UNCERTAINTY,
    AppDestination.AI_ASSISTANT -> "AI SAFETY INTELLIGENCE"

    AppDestination.INFRA_PASSPORT,
    AppDestination.INFRASTRUCTURE_AUDIT,
    AppDestination.SCHOOL_ZONES,
    AppDestination.REST_FACILITIES,
    AppDestination.GOLDEN_HOUR -> "INFRASTRUCTURE MANAGEMENT"

    AppDestination.AUTONOMOUS_DISCOVERY,
    AppDestination.COUNTERFACTUAL,
    AppDestination.BUDGET_OPTIMIZATION,
    AppDestination.POLICY_IMPACT,
    AppDestination.SOCIOECONOMIC -> "INTERVENTION PLANNING"

    AppDestination.ACTION_TRACKING,
    AppDestination.ADVISORY_BOARDS -> "GOVERNMENT OPERATIONS"

    AppDestination.CITIZEN_INTEL,
    AppDestination.ANIMAL_CROSSING,
    AppDestination.ROAD_USER_EQUITY -> "CITIZEN INTELLIGENCE"

    AppDestination.REPORTS,
    AppDestination.DATASET_MGMT -> "REPORTS AND ANALYTICS"

    AppDestination.SETTINGS -> "SETTINGS"
}

@Composable
private fun SidebarContent(
    current: AppDestination,
    session: AuthenticatedSession,
    isDarkTheme: Boolean,
    collapsed: Boolean,
    onToggleCollapsed: (() -> Unit)?,
    onToggleTheme: () -> Unit,
    onSelect: (AppDestination) -> Unit
) {
    val sem = RoadTwinColors.semantic
    var searchQuery by remember { mutableStateOf("") }

    val grouped = remember {
        sidebarCategoryOrder.associateWith { cat ->
            AppDestination.entries.filter { sidebarCategory(it) == cat }
        }
    }
    val expandedSections = remember {
        mutableStateMapOf(
            "COMMAND CENTRE" to true,
            "GEOSPATIAL INTELLIGENCE" to true,
            "DIGITAL TWIN LABORATORY" to false,
            "AI SAFETY INTELLIGENCE" to false,
            "INFRASTRUCTURE MANAGEMENT" to true,
            "INTERVENTION PLANNING" to false,
            "GOVERNMENT OPERATIONS" to true,
            "CITIZEN INTELLIGENCE" to false,
            "REPORTS AND ANALYTICS" to false,
            "SETTINGS" to false
        )
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (collapsed) 8.dp else 12.dp, vertical = 14.dp)
    ) {
        // Brand Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!collapsed) {
                Column {
                    Text(
                        text = "RoadTwin-X",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Road Safety Intelligence",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.textMuted
                    )
                }
            }
            if (onToggleCollapsed != null) {
                IconButton(onClick = onToggleCollapsed) {
                    Icon(
                        if (collapsed) Icons.Outlined.ChevronRight else Icons.Outlined.ChevronLeft,
                        contentDescription = if (collapsed) "Expand sidebar" else "Collapse sidebar",
                        tint = sem.textMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (collapsed) {
            // Compact Icon Rail with Content Descriptions
            AppDestination.entries.take(12).forEach { dest ->
                IconButton(
                    onClick = { onSelect(dest) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = destIcon(dest),
                        contentDescription = dest.title,
                        tint = if (dest == current) MaterialTheme.colorScheme.primary else sem.textMuted
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            IconButton(onClick = onToggleTheme, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Icon(
                    if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = "Toggle theme",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            return@Column
        }

        // Sidebar Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search modules…", style = MaterialTheme.typography.bodySmall) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear search", modifier = Modifier.size(16.dp))
                    }
                }
            } else null,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodySmall,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().testTag("sidebar_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(6.dp))

        // 10 Collapsible Navigation Categories
        grouped.forEach { (cat, allItems) ->
            val items = if (searchQuery.isBlank()) allItems else allItems.filter {
                it.title.contains(searchQuery, true) || it.shortTitle.contains(searchQuery, true)
            }
            if (items.isEmpty()) return@forEach

            val isOpen = searchQuery.isNotBlank() || (expandedSections[cat] ?: false) || items.any { it == current }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedSections[cat] = !isOpen }
                    .padding(horizontal = 8.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cat,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (items.any { it == current }) MaterialTheme.colorScheme.primary else sem.textMuted,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    if (isOpen) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = "Toggle $cat",
                    tint = sem.textMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
            if (isOpen) {
                items.forEach { dest ->
                    NavigationDrawerItem(
                        label = {
                            Text(
                                dest.title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (dest == current) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        selected = dest == current,
                        onClick = { onSelect(dest) },
                        icon = {
                            Icon(
                                imageVector = destIcon(dest),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        shape = MaterialTheme.shapes.small,
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .padding(vertical = 1.dp)
                            .testTag("nav_${dest.route}")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(10.dp))

        // User Profile & Portal Switcher Card
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelect(AppDestination.PORTAL_AUTH) }
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(session.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${session.role.label}${if (session.isDemoAccount) " • Demo" else ""}", style = MaterialTheme.typography.labelSmall, color = sem.textMuted, maxLines = 1)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Theme Switcher inside Sidebar
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleTheme() }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        if (isDarkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        if (isDarkTheme) "Midnight Intelligence" else "Clean Infrastructure",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text("SWITCH", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun NotificationCenterDialog(
    notifications: List<AppNotificationEntity>,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit
) {
    val sem = RoadTwinColors.semantic
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Notifications", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (notifications.isEmpty()) {
                    Text("No alerts or notifications yet.", style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                } else {
                    notifications.forEach { n ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (!n.isRead) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${n.category} • ${n.title}", style = MaterialTheme.typography.titleSmall, color = if (!n.isRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                Text(n.message, style = MaterialTheme.typography.bodySmall, color = sem.textMuted)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onMarkAllRead) { Text("Mark All Read") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun DemoModeBar(
    stepIndex: Int,
    totalSteps: Int,
    title: String,
    detail: String,
    onNext: () -> Unit,
    onClose: () -> Unit
) {
    val progress = ((stepIndex + 1).toFloat() / totalSteps.coerceAtLeast(1)).coerceIn(0f, 1f)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DEMO STEP ${stepIndex + 1}/$totalSteps: $title",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onNext, shape = MaterialTheme.shapes.small, modifier = Modifier.testTag("demo_next_button")) {
                    Text(if (stepIndex + 1 >= totalSteps) "Finish" else "Next")
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close demo mode")
                }
            }
        }
    }
}

private fun destIcon(dest: AppDestination): ImageVector = when (dest) {
    AppDestination.COMMAND_CENTER -> Icons.Outlined.Dashboard
    AppDestination.PORTAL_AUTH -> Icons.Outlined.Security
    AppDestination.DRIVER_PORTAL -> Icons.Outlined.DirectionsCar
    AppDestination.GIS_MAP -> Icons.Outlined.Map
    AppDestination.DIGITAL_TWIN -> Icons.Outlined.Traffic
    AppDestination.SPEED_TRANSITION -> Icons.Outlined.AltRoute
    AppDestination.AUTONOMOUS_DISCOVERY -> Icons.Outlined.AutoAwesome
    AppDestination.COUNTERFACTUAL -> Icons.Outlined.CompareArrows
    AppDestination.NEAR_MISS -> Icons.Outlined.Radar
    AppDestination.CAUSAL_LAB -> Icons.Outlined.AccountTree
    AppDestination.MULTI_AGENT -> Icons.Outlined.Hub
    AppDestination.GRAPH_RISK -> Icons.Outlined.DeviceHub
    AppDestination.EVIDENCE_EXPLORER -> Icons.Outlined.Description
    AppDestination.WEATHER_INTEL -> Icons.Outlined.WbCloudy
    AppDestination.VIRTUAL_V2X -> Icons.Outlined.CellTower
    AppDestination.SATELLITE_OBS -> Icons.Outlined.SatelliteAlt
    AppDestination.AR_INFRA -> Icons.Outlined.ViewInAr
    AppDestination.ROAD_USER_EQUITY -> Icons.Outlined.AccessibilityNew
    AppDestination.CITIZEN_INTEL -> Icons.Outlined.ReportProblem
    AppDestination.POLICY_IMPACT -> Icons.Outlined.Policy
    AppDestination.BUDGET_OPTIMIZATION -> Icons.Outlined.AccountBalanceWallet
    AppDestination.TIME_MACHINE -> Icons.Outlined.History
    AppDestination.FEDERATED_LEARNING -> Icons.Outlined.Hub
    AppDestination.POST_INTERVENTION -> Icons.Outlined.ModelTraining
    AppDestination.UNCERTAINTY -> Icons.Outlined.Assessment
    AppDestination.INFRASTRUCTURE_AUDIT -> Icons.Outlined.Description
    AppDestination.AI_ASSISTANT -> Icons.Outlined.AutoAwesome
    AppDestination.REPORTS -> Icons.Outlined.PictureAsPdf
    AppDestination.DATASET_MGMT -> Icons.Outlined.Dataset
    AppDestination.SETTINGS -> Icons.Outlined.Settings
    AppDestination.ADVISORY_BOARDS -> Icons.Outlined.Signpost
    AppDestination.GOLDEN_HOUR -> Icons.Outlined.LocalHospital
    AppDestination.SCHOOL_ZONES -> Icons.Outlined.School
    AppDestination.ANIMAL_CROSSING -> Icons.Outlined.Pets
    AppDestination.REST_FACILITIES -> Icons.Outlined.Hotel
    AppDestination.INFRA_PASSPORT -> Icons.Outlined.Badge
    AppDestination.ACTION_TRACKING -> Icons.Outlined.AssignmentTurnedIn
    AppDestination.SOCIOECONOMIC -> Icons.Outlined.Calculate
}
