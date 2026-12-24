package com.example.domain.engine

import com.example.data.model.FederatedNodeStatus
import com.example.data.model.FederatedRoundResult
import kotlin.math.exp
import kotlin.math.ln
import kotlin.random.Random

/**
 * Lightweight, genuine in-process Federated Averaging (FedAvg) simulation across
 * 4 independent synthetic Indian highway authority nodes.
 * Raw local datasets NEVER leave their node; only logistic model weights are averaged.
 *
 * Explicitly labeled synthetic demonstration — NOT production-grade DP/SMPC security.
 */
object FederatedLearningEngine {

    private data class OrgNode(
        val id: String,
        val org: String,
        val region: String,
        val heavyMixPct: Double,
        val xData: List<DoubleArray>,
        val yData: IntArray,
        var weights: DoubleArray
    )

    fun runFederatedRounds(rounds: Int = 6, seed: Long = 42L): List<FederatedRoundResult> {
        val rng = Random(seed + 303L)
        val specs = listOf(
            Triple("ND-TS", "Telangana Hwy Authority (Sim)", "NH-44 South"),
            Triple("ND-MH", "Maharashtra PWD (Sim)", "NH-48 / SH-10"),
            Triple("ND-AP", "Andhra Pradesh R&B (Sim)", "NH-16 Coastal"),
            Triple("ND-UP", "UP Rural Expressways (Sim)", "NH-27 Fog Belt")
        )
        // True latent risk weights (intercept, speedVar, heavyMix, poorLight, weather)
        val trueW = doubleArrayOf(-1.1, 1.45, 0.95, 1.15, 0.85)
        val nodes = specs.mapIndexed { idx, (id, org, reg) ->
            val nSamples = 90 + idx * 15
            val heavyBias = 0.25 + idx * 0.14
            val xs = List(nSamples) {
                doubleArrayOf(
                    1.0,
                    rng.nextDouble(-1.2, 1.4),
                    rng.nextDouble(-1.0, 1.2) + heavyBias * 0.4,
                    rng.nextDouble(-1.0, 1.3),
                    rng.nextDouble(-0.8, 1.4) + (if (idx == 3) 0.55 else 0.0)
                )
            }
            val ys = IntArray(nSamples) { i ->
                val z = dot(trueW, xs[i]) + rng.nextDouble(-0.55, 0.55)
                if (sigmoid(z) >= 0.5) 1 else 0
            }
            OrgNode(id, org, reg, heavyBias * 100.0, xs, ys, DoubleArray(5) { 0.0 })
        }

        val globalW = DoubleArray(5) { 0.0 }
        val results = mutableListOf<FederatedRoundResult>()
        val allX = nodes.flatMap { it.xData }
        val allY = nodes.flatMap { it.yData.toList() }.toIntArray()

        for (r in 1..rounds) {
            val lr = 0.16 / (1.0 + r * 0.08)
            // Step 1: Broadcast global weights to nodes & train locally (raw data stays local)
            val totalSamples = nodes.sumOf { it.xData.size }.toDouble()
            val agg = DoubleArray(5) { 0.0 }
            nodes.forEach { node ->
                node.weights = globalW.copyOf()
                repeat(4) {
                    val grad = DoubleArray(5) { 0.0 }
                    for (i in node.xData.indices) {
                        val p = sigmoid(dot(node.weights, node.xData[i]))
                        val err = p - node.yData[i]
                        for (j in 0..4) grad[j] += err * node.xData[i][j]
                    }
                    for (j in 0..4) {
                        node.weights[j] -= lr * (grad[j] / node.xData.size + 0.02 * node.weights[j])
                    }
                }
                val share = node.xData.size / totalSamples
                for (j in 0..4) agg[j] += node.weights[j] * share
            }
            // Step 2: FedAvg server aggregation (parameters only)
            for (j in 0..4) globalW[j] = agg[j]

            val globalLoss = logLoss(globalW, allX, allY)
            val globalAuc = accuracyScore(globalW, allX, allY)
            val statuses = nodes.map { n ->
                val lAuc = accuracyScore(n.weights, n.xData, n.yData)
                val gOnLocal = accuracyScore(globalW, n.xData, n.yData)
                FederatedNodeStatus(
                    nodeId = n.id,
                    organizationName = n.org,
                    region = n.region,
                    sampleCount = n.xData.size,
                    localAuc = lAuc,
                    globalAuc = gOnLocal,
                    localLoss = logLoss(n.weights, n.xData, n.yData),
                    heavyMixSharePct = n.heavyMixPct
                )
            }
            results.add(
                FederatedRoundResult(
                    roundNumber = r,
                    globalLoss = globalLoss,
                    globalAuc = globalAuc,
                    meanLocalAuc = statuses.map { it.localAuc }.average(),
                    nodeStatuses = statuses,
                    communicationMb = r * 0.048 // 5 floats × 4 orgs per round illustrative
                )
            )
        }
        return results
    }

    private fun dot(w: DoubleArray, x: DoubleArray): Double {
        var s = 0.0
        for (i in w.indices) s += w[i] * x[i]
        return s
    }

    private fun sigmoid(z: Double): Double = 1.0 / (1.0 + exp(-z.coerceIn(-18.0, 18.0)))

    private fun logLoss(w: DoubleArray, xs: List<DoubleArray>, ys: IntArray): Double {
        var s = 0.0
        for (i in xs.indices) {
            val p = sigmoid(dot(w, xs[i])).coerceIn(1e-6, 1.0 - 1e-6)
            s += -(ys[i] * ln(p) + (1 - ys[i]) * ln(1.0 - p))
        }
        return s / xs.size.coerceAtLeast(1)
    }

    private fun accuracyScore(w: DoubleArray, xs: List<DoubleArray>, ys: IntArray): Double {
        var ok = 0
        for (i in xs.indices) {
            val pred = if (sigmoid(dot(w, xs[i])) >= 0.5) 1 else 0
            if (pred == ys[i]) ok++
        }
        return ok.toDouble() / xs.size.coerceAtLeast(1)
    }
}
