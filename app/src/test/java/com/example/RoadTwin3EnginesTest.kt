package com.example

import com.example.data.local.CitizenReportEntity
import com.example.data.model.CitizenLanguage
import com.example.data.model.GeoCoord
import com.example.data.model.GisInfraFeature
import com.example.data.model.GisInfraKind
import com.example.data.model.OptimizationWeights
import com.example.data.model.SimulationParams
import com.example.data.model.V2xConfig
import com.example.data.model.WeatherCondition
import com.example.data.synthetic.HyderabadDatasetGenerator
import com.example.domain.engine.AutonomousDiscoveryEngine
import com.example.domain.engine.CitizenIntelligenceEngine
import com.example.domain.engine.EvidenceChainEngine
import com.example.domain.engine.FederatedLearningEngine
import com.example.domain.engine.GisCorridorAnalyzer
import com.example.domain.engine.GisDigitalTwinBridge
import com.example.domain.engine.PostInterventionLearningEngine
import com.example.domain.engine.SpeedTransitionEngine
import com.example.domain.engine.TrafficSimulationEngine
import com.example.domain.engine.VirtualV2xEngine
import com.example.domain.engine.VruEquityEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadTwin3EnginesTest {

    private val intersections = HyderabadDatasetGenerator.intersections()
    private val segments = HyderabadDatasetGenerator.roadSegments(intersections)
    private val interventions = HyderabadDatasetGenerator.interventions()
    private val simEngine = TrafficSimulationEngine(intersections, segments, interventions)

    @Test
    fun gisCorridorAnalyzer_segmentsRealPolylineAndBridgesToTwin() {
        val start = GeoCoord(17.1527, 78.2886)
        val end = GeoCoord(16.7664, 78.1407)
        val poly = GisCorridorAnalyzer.buildGeodesicFallback(start, end, steps = 30)
        val distM = GisCorridorAnalyzer.polylineLengthMeters(poly)
        assertTrue("Expected >35km corridor length, got $distM", distM > 35_000.0)

        val infra = listOf(
            GisInfraFeature("n-1", GisInfraKind.VILLAGE, "Shadnagar", 17.068, 78.208, "place=village"),
            GisInfraFeature("n-2", GisInfraKind.SCHOOL, "Govt School", 17.070, 78.209, "amenity=school")
        )
        val corridor = GisCorridorAnalyzer.buildCorridorAnalysis(
            highwayCode = "NH-44",
            startName = "Kothur",
            endName = "Jadcherla",
            start = start,
            end = end,
            polyline = poly,
            totalDistanceMeters = distM,
            durationSeconds = 2400.0,
            stepRoadNames = listOf("NH-44"),
            infraFeatures = infra,
            weather = null,
            routeSource = "Test Route",
            infraSource = "Test Overpass",
            isFallbackGeometry = false,
            isFallbackInfra = false
        )
        assertTrue(corridor.segments.size >= 8)
        val twin = GisDigitalTwinBridge.toDigitalTwinNetwork(corridor)
        assertEquals(5, twin.intersections.size)
        assertTrue(twin.segments.size >= 8)
        val transitions = SpeedTransitionEngine.analyzeTransitions(twin.intersections, corridor, WeatherCondition.CLEAR)
        assertTrue(transitions.isNotEmpty())
    }

    @Test
    fun autonomousDiscovery_respectsBudgetAndReturnsPareto() {
        val res = AutonomousDiscoveryEngine.discover(interventions, 10.0, OptimizationWeights(), seed = 42L)
        assertTrue(res.topPortfolios.isNotEmpty())
        res.topPortfolios.forEach { pf ->
            assertTrue("Portfolio cost ${pf.totalCostLakhs} exceeded budget 10.0", pf.totalCostLakhs <= 10.0 + 1e-6)
        }
        assertTrue(res.paretoPoints.any { it.isOptimal })
        assertTrue(res.generationBestFitness.isNotEmpty())
    }

    @Test
    fun vruEquity_and_virtualV2x_and_evidenceChain_work() {
        val base = simEngine.evaluateSummary(SimulationParams(seed = 42L))
        val eq = VruEquityEngine.evaluate(intersections, interventions.take(3))
        assertEquals(7, eq.groupScorecards.size)
        assertTrue(eq.compositeWithInterventions >= eq.compositeBaseline)

        val v2xOn = VirtualV2xEngine.simulate(V2xConfig(enabled = true), base, intersections, WeatherCondition.FOG, 42L)
        val v2xOff = VirtualV2xEngine.simulate(V2xConfig(enabled = false), base, intersections, WeatherCondition.FOG, 42L)
        assertTrue(v2xOn.v2xRisk <= v2xOff.v2xRisk)

        val ev = EvidenceChainEngine.buildChain(null, base, null, null, emptyList(), null, eq, null, 42L)
        assertTrue(ev.nodes.size >= 7)
        assertTrue(ev.completenessPct > 0.0)
    }

    @Test
    fun citizen_federated_and_postIntervention_enginesValid() {
        val cat = CitizenIntelligenceEngine.categorize("रात में बहुत अंधेरा और गड्ढा है")
        assertTrue(cat.isNotBlank())
        val trans = CitizenIntelligenceEngine.translateToEnglishAdvisory("अंधेरा गड्ढा", CitizenLanguage.HINDI)
        assertTrue(trans.contains("darkness") || trans.contains("pothole"))

        val existing = listOf(
            CitizenReportEntity("R1", "hi", cat, "अंधेरा गड्ढा", trans, 17.10, 78.20, null, false, "Submitted", "CL-10-20", false)
        )
        val (cluster, dup) = CitizenIntelligenceEngine.assignClusterAndCheckDuplicate("अंधेरा गड्ढा", cat, 17.101, 78.201, existing)
        assertEquals("CL-10-20", cluster)
        assertTrue(dup)

        val rounds = FederatedLearningEngine.runFederatedRounds(6, seed = 42L)
        assertEquals(6, rounds.size)
        assertTrue(rounds.last().globalAuc in 0.0..1.0)
        assertTrue(rounds.last().globalLoss.isFinite())

        val postRecs = PostInterventionLearningEngine.defaultSyntheticRecords()
        val summary = PostInterventionLearningEngine.summarize(postRecs)
        assertEquals(3, summary.recordCount)
        assertTrue(summary.rmsePct >= 0.0)
    }
}
