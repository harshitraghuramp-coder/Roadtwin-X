package com.example.domain.ai

import android.util.Log
import com.example.data.model.AgentFinding
import com.example.data.model.CausalEstimate
import com.example.data.model.CounterfactualComparison
import com.example.data.model.Intersection
import com.example.data.model.OptimizationResult
import com.example.data.model.SimulationMetrics
import com.example.data.model.UncertaintyReport
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

/**
 * Grounded AI Research Assistant & Document Audit repository using Firebase AI Logic
 * (`gemini-4-hydrogen` primary with `ThinkingLevel.LOW` and automatic failover to
 * `gemini-3.5-flash-lite` with `ThinkingLevel.MINIMAL`).
 */
class GeminiAiRepository {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are the RoadTwin-X Research Assistant for a synthetic 18.6 km Indian " +
                        "rural highway corridor (NH-44 Rural Stretch: village approaches, rural junctions, " +
                        "bus stops, agri access roads, heterogeneous traffic including tractors, trucks, " +
                        "buses, motorcycles, cars, cyclists, and pedestrians). Theme: Safer Speeds on " +
                        "Rural Roads and Highways. Ground every answer ONLY in the " +
                        "supplied platform context. Never fabricate crash records, legal statutes, or " +
                        "unvalidated driving commands. Distinguish legally posted limits from context risk."
                )
            },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamGroundedAnswer(
        prompt: String,
        onChunk: (String) -> Unit
    ): String {
        return runWithFallback { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun analyzeDocumentWithGemini(
        fileName: String,
        excerpt: String
    ): String {
        val prompt = """
            Audit the following road infrastructure document excerpt ('$fileName').
            Return structured plain text covering:
            1) Document Summary
            2) Potential Safety Concerns (cite exact quotes or state insufficient evidence)
            3) Missing Information
            4) Recommended Follow-Up Assessments
            Do NOT invent citations, legal codes, or unstated facts.

            DOCUMENT EXCERPT:
            ${excerpt.take(6500)}
        """.trimIndent()

        return runWithFallback { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                chunk.text?.let { buf.append(it) }
            }
            buf.toString()
        }
    }

    /**
     * Explicit offline structured-query fallback grounded strictly in live computed platform state.
     */
    fun answerLocally(
        query: String,
        intersections: List<Intersection>,
        baseline: SimulationMetrics,
        counterfactual: CounterfactualComparison?,
        agents: List<AgentFinding>,
        optimization: OptimizationResult?,
        causal: CausalEstimate?,
        uncertainty: UncertaintyReport?
    ): String {
        val q = query.lowercase()
        return when {
            "high" in q || "risk" in q && ("node" in q || "junction" in q || "intersection" in q) || "shadnagar" in q || "kothur" in q || "balanagar" in q -> {
                val top = intersections.sortedByDescending { it.baselineRisk }.take(3)
                buildString {
                    appendLine("Top Risk Rural Highway Zones (NH-44 Synthetic 18.6 km):")
                    top.forEach {
                        appendLine("• ${it.id} ${it.name} (${it.zoneType}): Risk ${"%.1f".format(it.baselineRisk)}/100 — Posted ${it.postedSpeedKmh} vs Avg ${"%.1f".format(it.avgObservedSpeedKmh)} km/h (SD ${"%.1f".format(it.speedStdDevKmh)}).")
                        appendLine("  Key gaps: ${it.infrastructureDeficiencies.take(2).joinToString("; ")}")
                    }
                    append("\nNote: Relative synthetic indices only; advisory speed governance.")
                }
            }
            "counterfactual" in q || "compare" in q || "baseline" in q -> {
                if (counterfactual == null) {
                    "No counterfactual run recorded yet. Open Counterfactual Simulator to run a paired-seed comparison."
                } else {
                    "Counterfactual Comparison — ${counterfactual.scenarioName}\n" +
                        "• Relative Risk: ${"%.1f".format(counterfactual.baseline.relativeSafetyRisk)} → ${"%.1f".format(counterfactual.counterfactual.relativeSafetyRisk)} (Δ ${"%.1f".format(counterfactual.riskDeltaMean)}, 95% CI [${"%.1f".format(counterfactual.riskDeltaCiLow)}, ${"%.1f".format(counterfactual.riskDeltaCiHigh)}])\n" +
                        "• Conflict Reduction: ${"%.1f".format(counterfactual.conflictReductionPct)}% (simulated)\n" +
                        "• Vehicle Delay Δ: ${"%.1f".format(counterfactual.delayDeltaSec)}s | Accessibility Δ: +${"%.1f".format(counterfactual.accessibilityDelta)}\n" +
                        "• Illustrative Cost: ₹${"%.1f".format(counterfactual.estimatedCostLakhs)}L\n" +
                        "• ${counterfactual.recommendation}"
                }
            }
            "budget" in q || "portfolio" in q || "optimi" in q -> {
                val opt = optimization?.recommended
                if (opt == null) "Budget optimization not computed yet."
                else buildString {
                    appendLine("Optimal Portfolio within ₹${"%.1f".format(optimization.budgetLakhs)}L (${opt.method}):")
                    opt.selectedInterventions.forEach {
                        appendLine("• ${it.id} ${it.title} — ₹${"%.1f".format(it.costLakhs)}L (${it.targetName})")
                    }
                    appendLine("Total Spend: ₹${"%.1f".format(opt.totalCostLakhs)}L | Remaining: ₹${"%.1f".format(opt.remainingBudgetLakhs)}L")
                    append("Simulated Risk Reduction: ${"%.1f".format(opt.expectedRiskReductionPct)}% (illustrative estimate).")
                }
            }
            "agent" in q || "disagree" in q || "conflict" in q -> {
                val orch = agents.lastOrNull()
                buildString {
                    appendLine("Multi-Agent Synthesis (${agents.size} computational agents):")
                    agents.take(8).forEach {
                        appendLine("• ${it.agentName}: ${"%.1f".format(it.objectiveScore)}/100 (±${"%.1f".format(it.uncertaintyPct)}%) — ${it.conflictsWith.firstOrNull() ?: "Aligned"}")
                    }
                    if (orch != null) append("\nOrchestrator: ${orch.findings.joinToString(" ")}")
                }
            }
            "causal" in q || "assumption" in q || "dag" in q -> {
                if (causal == null) "Causal estimate unavailable."
                else "Causal DAG Estimate (${causal.treatmentId} → ${causal.outcomeId}):\n" +
                    "• Observational Correlation r = ${"%.2f".format(causal.observationalCorr)}\n" +
                    "• Backdoor-Adjusted Effect = ${"%.2f".format(causal.backdoorAteEstimate)} [${"%.2f".format(causal.ciLow)}, ${"%.2f".format(causal.ciHigh)}]\n" +
                    "• Adjusted Set: ${causal.adjustedSet.ifEmpty { listOf("None") }.joinToString(", ")}\n" +
                    "• ${causal.warningNote}"
            }
            "uncertain" in q || "reliab" in q || "valid" in q -> {
                if (uncertainty == null) "Uncertainty report unavailable."
                else "Uncertainty & Validation Summary:\n" +
                    "• Bootstrap Mean Risk: ${"%.1f".format(uncertainty.bootstrapMeanRisk)} (95% CI [${"%.1f".format(uncertainty.bootstrapCiLow)}, ${"%.1f".format(uncertainty.bootstrapCiHigh)}])\n" +
                    "• Data Completeness: ${"%.1f".format(uncertainty.dataCompletenessPct)}%\n" +
                    "• Shift Status: ${uncertainty.shiftStatus} (${"%.1f".format(uncertainty.distributionShiftScore)}%)\n" +
                    "• Baseline Logistic Holdout: F1=${"%.2f".format(uncertainty.baselineModelF1)}, ROC-AUC=${"%.2f".format(uncertainty.baselineModelRocAuc)}, Brier=${"%.3f".format(uncertainty.brierCalibrationScore)}\n" +
                    "• ${uncertainty.validationNote}"
            }
            else -> {
                "RoadTwin-X Live Rural Highway Snapshot (18.6 km, Seed=${baseline.seed}):\n" +
                    "• Speed Risk Index: ${"%.1f".format(baseline.speedRiskIndex)}/100 | Speed Variation SD: ${"%.1f".format(baseline.speedDispersionKmh)} km/h\n" +
                    "• Safety Index: ${"%.1f".format(baseline.networkSafetyIndex)}/100 | Delay: ${"%.1f".format(baseline.avgVehicleDelaySec)}s\n" +
                    "• Simulated Conflicts: ${baseline.simulatedConflicts} (${baseline.criticalConflicts} critical)\n" +
                    "• Ask about Shadnagar/Kothur/Balanagar speed risk, counterfactuals, agent trade-offs, ₹10L budget portfolio, causal DAG, or uncertainty."
            }
        }
    }
}
