package com.example.domain.engine

import com.example.data.model.CounterfactualComparison
import com.example.data.model.Intervention
import com.example.data.model.SimulationParams
import kotlin.math.sqrt

/**
 * Paired-seed counterfactual simulation engine comparing baseline vs intervention
 * configurations across multiple matched random seeds to quantify variance and CI.
 */
object CounterfactualEngine {

    fun compareScenario(
        simEngine: TrafficSimulationEngine,
        catalogue: List<Intervention>,
        scenarioName: String,
        baseParams: SimulationParams,
        interventionIds: List<String>,
        replications: Int = 5
    ): CounterfactualComparison {
        val seeds = (0 until replications.coerceIn(3, 12)).map { baseParams.seed + it * 17L }
        val selected = catalogue.filter { it.id in interventionIds }
        val totalCost = selected.sumOf { it.costLakhs }

        val paired = seeds.map { seed ->
            val b = simEngine.evaluateSummary(baseParams.copy(seed = seed, appliedInterventionIds = emptySet()))
            val cf = simEngine.evaluateSummary(baseParams.copy(seed = seed, appliedInterventionIds = interventionIds.toSet()))
            Triple(seed, b, cf)
        }

        val baseMean = averageMetrics(paired.map { it.second }, baseParams.seed)
        val cfMean = averageMetrics(paired.map { it.third }, baseParams.seed)

        val deltas = paired.map { it.third.relativeSafetyRisk - it.second.relativeSafetyRisk }
        val meanDelta = deltas.average()
        val std = if (deltas.size > 1) {
            sqrt(deltas.sumOf { (it - meanDelta) * (it - meanDelta) } / (deltas.size - 1))
        } else 2.0
        val se = std / sqrt(deltas.size.toDouble().coerceAtLeast(1.0))

        val conflictReduction = if (baseMean.simulatedConflicts > 0) {
            ((baseMean.simulatedConflicts - cfMean.simulatedConflicts).toDouble() / baseMean.simulatedConflicts) * 100.0
        } else 0.0

        val delayDelta = cfMean.avgVehicleDelaySec - baseMean.avgVehicleDelaySec
        val accessDelta = cfMean.accessibilityIndex - baseMean.accessibilityIndex

        val unintended = buildList {
            if (delayDelta > 1.2) {
                add("Elevated vehicle delay (+${"%.1f".format(delayDelta)}s) due to protected pedestrian/calming phasing.")
            }
            if (selected.any { it.category == "Pedestrian Infrastructure" || it.category == "Village Gateway" } && selected.none { it.category == "Speed Feedback" }) {
                add("Abrupt speed reduction at village gateways can cause sudden braking if not preceded by feedback signage.")
            }
            if (totalCost > 6.0) {
                add("High upfront capital outlay (₹${"%.1f".format(totalCost)}L) limits budget remaining for peripheral segments.")
            }
            if (isEmpty()) {
                add("No adverse secondary trade-offs exceeded threshold across paired replications.")
            }
        }

        val recommendation = when {
            meanDelta <= -6.0 && totalCost <= 8.0 ->
                "Strongly prioritize in next capital cycle (simulated risk Δ ${"%.1f".format(meanDelta)}, ₹${"%.1f".format(totalCost)}L illustrative)."
            meanDelta <= -3.0 ->
                "Viable targeted intervention; pair with signal tuning to protect corridor delay."
            else ->
                "Modest simulated benefit; evaluate higher-impact alternatives under budget constraints."
        }

        return CounterfactualComparison(
            scenarioName = scenarioName,
            interventionIds = interventionIds,
            seedsUsed = seeds,
            baseline = baseMean,
            counterfactual = cfMean,
            riskDeltaMean = meanDelta,
            riskDeltaCiLow = meanDelta - 1.96 * se,
            riskDeltaCiHigh = meanDelta + 1.96 * se,
            conflictReductionPct = conflictReduction,
            delayDeltaSec = delayDelta,
            accessibilityDelta = accessDelta,
            estimatedCostLakhs = totalCost,
            unintendedConsequences = unintended,
            assumptions = listOf(
                "Paired random seeds control heterogeneous rural highway arrival fluctuations.",
                "Weather condition fixed at ${baseParams.weather.label} during comparison.",
                "Simulated reductions are illustrative comparative projections, NOT guaranteed real-world crash reductions."
            ),
            recommendation = recommendation,
            pairedSeedResults = paired.map { it.first to (it.second.relativeSafetyRisk to it.third.relativeSafetyRisk) }
        )
    }

    private fun averageMetrics(list: List<com.example.data.model.SimulationMetrics>, seed: Long) =
        com.example.data.model.SimulationMetrics(
            seed = seed,
            avgVehicleDelaySec = list.map { it.avgVehicleDelaySec }.average(),
            throughputVehPerHr = list.map { it.throughputVehPerHr }.average().toInt(),
            avgQueueLength = list.map { it.avgQueueLength }.average(),
            maxQueueLength = list.maxOf { it.maxQueueLength },
            pedestrianWaitSec = list.map { it.pedestrianWaitSec }.average(),
            simulatedConflicts = list.map { it.simulatedConflicts }.average().toInt(),
            criticalConflicts = list.map { it.criticalConflicts }.average().toInt(),
            accessibilityIndex = list.map { it.accessibilityIndex }.average(),
            relativeSafetyRisk = list.map { it.relativeSafetyRisk }.average(),
            networkSafetyIndex = list.map { it.networkSafetyIndex }.average(),
            avgTtcSec = list.map { it.avgTtcSec }.average(),
            avgPetSec = list.map { it.avgPetSec }.average()
        )
}
