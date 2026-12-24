package com.example.domain.engine

import com.example.data.model.AgentFinding
import com.example.data.model.CausalEstimate
import com.example.data.model.CounterfactualComparison
import com.example.data.model.DataProvenance
import com.example.data.model.EvidenceChainReport
import com.example.data.model.EvidenceLink
import com.example.data.model.EvidenceNode
import com.example.data.model.GisRouteCorridor
import com.example.data.model.OptimizationResult
import com.example.data.model.SimulationMetrics
import com.example.data.model.UncertaintyReport
import com.example.data.model.VruEquityReport

/**
 * Builds a complete, clickable traceability knowledge graph linking every recommendation
 * back to its real source dataset, model engine version, causal assumptions, simulation
 * configuration, agent evaluation, and quantified uncertainty.
 * Zero fabricated citations or fake confidence scores.
 */
object EvidenceChainEngine {

    fun buildChain(
        corridor: GisRouteCorridor?,
        metrics: SimulationMetrics?,
        causal: CausalEstimate?,
        counterfactual: CounterfactualComparison?,
        agents: List<AgentFinding>,
        optimization: OptimizationResult?,
        equity: VruEquityReport?,
        uncertainty: UncertaintyReport?,
        seed: Long
    ): EvidenceChainReport {
        val hasRealGis = corridor != null && !corridor.isFallbackGeometry
        val hasLiveWx = corridor?.weather?.isLive == true
        val dataProv = if (hasRealGis) DataProvenance.REAL_OSM_INFRA else DataProvenance.SIMULATED_TRAFFIC

        val nodes = listOf(
            EvidenceNode(
                id = "EV-DATA-1",
                label = if (hasRealGis) "OSM/OSRM\n${corridor?.highwayCode}" else "Synthetic\nNH-44 Twin",
                layer = "DATA",
                x = 0.12f,
                y = 0.22f,
                detail = if (hasRealGis) {
                    "Route: ${corridor?.corridorTitle} (${"%.1f".format(corridor?.totalDistanceKm ?: 0.0)} km). Source: ${corridor?.routeSource}. Infra: ${corridor?.infraSource} (${corridor?.infraFeatures?.size ?: 0} features)."
                } else {
                    "Deterministic 18.6 km synthetic rural highway baseline (5 nodes, 20 segments, seed=$seed). Load a real corridor in GIS Map to upgrade."
                },
                provenance = dataProv,
                versionOrDate = if (hasRealGis) "Retrieved session" else "Seed $seed"
            ),
            EvidenceNode(
                id = "EV-DATA-2",
                label = if (hasLiveWx) "Open-Meteo\nLive Weather" else "Weather\nAssumption",
                layer = "DATA",
                x = 0.12f,
                y = 0.72f,
                detail = if (hasLiveWx) {
                    "Observed ${corridor?.weather?.conditionLabel}, ${corridor?.weather?.temperatureC}°C, wind ${corridor?.weather?.windSpeedKmh} km/h, precip ${corridor?.weather?.precipitationMm}mm at ${corridor?.weather?.observedAtIso}."
                } else {
                    "Scenario-based weather condition selected in simulation controls (no live API sample linked)."
                },
                provenance = if (hasLiveWx) DataProvenance.LIVE_WEATHER else DataProvenance.SIMULATED_TRAFFIC,
                versionOrDate = corridor?.weather?.observedAtIso?.take(16) ?: "Scenario"
            ),
            EvidenceNode(
                id = "EV-CAUSAL",
                label = "Causal DAG",
                layer = "CAUSAL",
                x = 0.36f,
                y = 0.28f,
                detail = causal?.let {
                    "Backdoor ATE(${it.treatmentId} → ${it.outcomeId}) = ${"%.2f".format(it.backdoorAteEstimate)} [CI ${"%.2f".format(it.ciLow)}, ${"%.2f".format(it.ciHigh)}], adjusted=${it.adjustedSet.joinToString()}. Note: ${it.warningNote}"
                } ?: "Causal estimate pending.",
                provenance = DataProvenance.AI_ESTIMATED_RISK,
                versionOrDate = "CausalInferenceEngine"
            ),
            EvidenceNode(
                id = "EV-SIM",
                label = "Paired Twin\nSimulation",
                layer = "SIM",
                x = 0.38f,
                y = 0.68f,
                detail = buildString {
                    metrics?.let {
                        append("Baseline speedRisk=${"%.1f".format(it.speedRiskIndex)}, conflicts=${it.simulatedConflicts}, delay=${"%.1f".format(it.avgVehicleDelaySec)}s. ")
                    }
                    counterfactual?.let {
                        append("Counterfactual Δ=${"%.1f".format(it.riskDeltaMean)} [95% CI ${"%.1f".format(it.riskDeltaCiLow)}, ${"%.1f".format(it.riskDeltaCiHigh)}], seeds=${it.seedsUsed.joinToString()}.")
                    }
                }.ifBlank { "Simulation metrics pending." },
                provenance = DataProvenance.SIMULATED_TRAFFIC,
                versionOrDate = "Seed $seed • 7 agent classes"
            ),
            EvidenceNode(
                id = "EV-AGENTS",
                label = "Multi-Agent\n(${agents.size} roles)",
                layer = "AGENT",
                x = 0.64f,
                y = 0.28f,
                detail = agents.take(4).joinToString(" | ") { "${it.agentName}: ${"%.0f".format(it.objectiveScore)}/100" }
                    .ifBlank { "Multi-agent evaluation pending." },
                provenance = DataProvenance.AI_ESTIMATED_RISK,
                versionOrDate = "MultiAgentEngine"
            ),
            EvidenceNode(
                id = "EV-EQUITY",
                label = "VRU Equity\n& Drift",
                layer = "MODEL",
                x = 0.64f,
                y = 0.72f,
                detail = "VRU Equity: ${"%.1f".format(equity?.compositeBaseline ?: 0.0)} → ${"%.1f".format(equity?.compositeWithInterventions ?: 0.0)}. Bootstrap CI ±${"%.1f".format(uncertainty?.bootstrapStdDev ?: 0.0)}, completeness=${"%.0f".format(uncertainty?.dataCompletenessPct ?: 0.0)}%.",
                provenance = DataProvenance.AI_ESTIMATED_RISK,
                versionOrDate = "VruEquityEngine"
            ),
            EvidenceNode(
                id = "EV-REC",
                label = "Advisory\nPortfolio",
                layer = "RECOMMENDATION",
                x = 0.89f,
                y = 0.50f,
                detail = optimization?.recommended?.let {
                    "₹${"%.1f".format(it.totalCostLakhs)}L portfolio (${it.selectedInterventions.size} items): ${it.selectedInterventions.joinToString { iv -> iv.id }}. Requires qualified engineering review & human sign-off."
                } ?: "Optimization pending.",
                provenance = DataProvenance.AI_ESTIMATED_RISK,
                versionOrDate = "Human-Review Required"
            )
        )

        val links = listOf(
            EvidenceLink("EV-DATA-1", "EV-CAUSAL", "feeds geometry & exposure"),
            EvidenceLink("EV-DATA-1", "EV-SIM", "defines road network"),
            EvidenceLink("EV-DATA-2", "EV-SIM", "sets weather friction"),
            EvidenceLink("EV-DATA-2", "EV-CAUSAL", "modifies visibility"),
            EvidenceLink("EV-CAUSAL", "EV-AGENTS", "explains mechanisms"),
            EvidenceLink("EV-SIM", "EV-AGENTS", "supplies conflicts/delay"),
            EvidenceLink("EV-SIM", "EV-EQUITY", "supplies wait/access"),
            EvidenceLink("EV-AGENTS", "EV-REC", "weighs trade-offs"),
            EvidenceLink("EV-EQUITY", "EV-REC", "guards VRU fairness")
        )

        val completeness = (
            (if (hasRealGis) 35.0 else 20.0) +
                (if (hasLiveWx) 15.0 else 8.0) +
                (if (causal != null) 15.0 else 0.0) +
                (if (counterfactual != null) 15.0 else 0.0) +
                (if (agents.isNotEmpty()) 10.0 else 0.0) +
                (if (uncertainty != null) 10.0 else 0.0)
            ).coerceIn(0.0, 100.0)

        val grade = when {
            completeness >= 90 -> "A (Full Traceability + Live GIS/WX)"
            completeness >= 75 -> "B (Strong Synthetic + Partial Live)"
            else -> "C (Baseline Synthetic Only)"
        }

        return EvidenceChainReport(
            nodes = nodes,
            links = links,
            completenessPct = completeness,
            qualityGrade = grade,
            assumptionsSummary = listOf(
                "No real-world crash-reduction claims: all deltas represent relative simulated indicators.",
                "Causal graph encodes researcher assumptions subject to hidden confounding (see Γ sensitivity).",
                "INR cost estimates are illustrative planning figures — verify with state PWD/NHAI SoR.",
                "Human engineering inspection required prior to any physical deployment."
            )
        )
    }
}
