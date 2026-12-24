package com.example

import com.example.data.model.AgentType
import com.example.data.model.OptimizationWeights
import com.example.data.model.SimulationParams
import com.example.data.model.WeatherCondition
import com.example.data.synthetic.HyderabadDatasetGenerator
import com.example.domain.engine.BudgetOptimizationEngine
import com.example.domain.engine.CausalInferenceEngine
import com.example.domain.engine.CounterfactualEngine
import com.example.domain.engine.GraphRiskEngine
import com.example.domain.engine.MultiAgentEngine
import com.example.domain.engine.SpeedIntelligenceEngine
import com.example.domain.engine.SurrogateSafetyEngine
import com.example.domain.engine.TrafficSimulationEngine
import com.example.domain.engine.UncertaintyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadTwinEnginesTest {

    private val intersections = HyderabadDatasetGenerator.intersections()
    private val segments = HyderabadDatasetGenerator.roadSegments(intersections)
    private val interventions = HyderabadDatasetGenerator.interventions()
    private val simEngine = TrafficSimulationEngine(intersections, segments, interventions)

    @Test
    fun datasetCounts_matchSpecification() {
        assertEquals(5, intersections.size)
        assertEquals(20, segments.size)
        assertEquals(20, interventions.size)
        assertEquals(7, AgentType.entries.size)
        val trajectories = HyderabadDatasetGenerator.generateTrajectories(42L, segments, intersections)
        assertEquals(1520, trajectories.size)
    }

    @Test
    fun trafficSimulation_isReproducibleForSameSeed() {
        val params = SimulationParams(seed = 108L, trafficVolumeFactor = 1.2)
        val run1 = simEngine.evaluateSummary(params)
        val run2 = simEngine.evaluateSummary(params)
        assertEquals(run1.relativeSafetyRisk, run2.relativeSafetyRisk, 1e-9)
        assertEquals(run1.simulatedConflicts, run2.simulatedConflicts)
        assertEquals(run1.avgVehicleDelaySec, run2.avgVehicleDelaySec, 1e-9)
        assertEquals(run1.speedRiskIndex, run2.speedRiskIndex, 1e-9)
    }

    @Test
    fun speedIntelligence_assessesAllRuralNodesWithLegalDistinction() {
        val assessments = SpeedIntelligenceEngine.assessNodes(intersections, WeatherCondition.FOG)
        assertEquals(intersections.size, assessments.size)
        assessments.forEach { a ->
            assertTrue(a.relativeSpeedRiskIndex in 0.0..100.0)
            assertTrue(a.uncertaintyStdPct > 0.0)
            assertTrue(a.advisoryConsideration.isNotBlank())
            assertTrue(a.legalVsSafetyNote.contains("Legally posted limit", ignoreCase = true))
        }
    }

    @Test
    fun surrogateSafetyMetrics_formulasValid() {
        val ttc = SurrogateSafetyEngine.computeTtc(15.0, 10.0)
        assertEquals(1.5, ttc, 0.01)
        val pet = SurrogateSafetyEngine.computePet(2.0, 3.2)
        assertEquals(1.2, pet, 0.01)
        val drac = SurrogateSafetyEngine.computeDrac(10.0, 10.0)
        assertEquals(5.0, drac, 0.01)
    }

    @Test
    fun causalDag_initialIsAcyclicAndEstimatesEffect() {
        val nodes = HyderabadDatasetGenerator.initialCausalNodes()
        val edges = HyderabadDatasetGenerator.initialCausalEdges()
        assertFalse(CausalInferenceEngine.hasCycle(nodes, edges))
        val est = CausalInferenceEngine.estimateEffect(nodes, edges, "speed_var", "risk", setOf("mix"), 42L)
        assertTrue(est.backdoorAteEstimate.isFinite())
        assertTrue(est.ciHigh >= est.ciLow)
    }

    @Test
    fun counterfactualBundle_reducesRelativeRisk() {
        val cf = CounterfactualEngine.compareScenario(
            simEngine, interventions, "Rural Speed Bundle", SimulationParams(seed = 42L),
            listOf("SP-01", "SP-02", "SP-04"), replications = 5
        )
        assertTrue("Expected counterfactual risk reduction, got ${cf.riskDeltaMean}", cf.riskDeltaMean < 0.0)
        assertEquals(5, cf.seedsUsed.size)
    }

    @Test
    fun budgetOptimization_respectsBudgetConstraint() {
        val opt = BudgetOptimizationEngine.optimize(interventions, 10.0, OptimizationWeights())
        assertTrue(opt.recommended.totalCostLakhs <= 10.0 + 1e-6)
        assertTrue(opt.recommended.selectedInterventions.isNotEmpty())
        assertTrue(opt.paretoFrontier.any { it.isOptimal })
    }

    @Test
    fun graphAndMultiAgentAndUncertainty_computeValidOutputs() {
        val graph = GraphRiskEngine.analyzeNetwork(intersections, segments)
        assertEquals(5, graph.size)
        val surr = SurrogateSafetyEngine.generateConflictAnalysis(42L, intersections, segments)
        val base = simEngine.evaluateSummary(SimulationParams(seed = 42L))
        val opt = BudgetOptimizationEngine.optimize(interventions, 10.0, OptimizationWeights())
        val agents = MultiAgentEngine.evaluateAll(intersections, segments, SimulationParams(seed = 42L), base, opt, surr)
        assertEquals(9, agents.size)
        val trajs = HyderabadDatasetGenerator.generateTrajectories(42L, segments, intersections)
        val unc = UncertaintyEngine.generateReport(simEngine, SimulationParams(seed = 42L), intersections, segments, trajs)
        assertTrue(unc.bootstrapCiHigh >= unc.bootstrapCiLow)
        assertTrue(unc.baselineModelRocAuc in 0.0..1.0)
    }
}
