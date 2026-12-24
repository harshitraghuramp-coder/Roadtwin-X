package com.example.domain.engine

import com.example.data.model.CausalEdge
import com.example.data.model.CausalEstimate
import com.example.data.model.CausalNode
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Interactive DAG Causal Inference engine supporting cycle checking, ancestor/confounder
 * detection, synthetic structural-equation sampling, OLS backdoor adjustment, and
 * Rosenbaum-style sensitivity analysis.
 * Explicitly separates observational correlation from assumed structural causal estimates.
 */
object CausalInferenceEngine {

    fun hasCycle(nodes: List<CausalNode>, edges: List<CausalEdge>): Boolean {
        val active = edges.filter { it.enabled }
        val adj = nodes.associate { it.id to mutableListOf<String>() }
        for (e in active) adj[e.from]?.add(e.to)

        val state = mutableMapOf<String, Int>() // 0=unvisited, 1=visiting, 2=done
        fun dfs(u: String): Boolean {
            state[u] = 1
            for (v in adj[u].orEmpty()) {
                if (state[v] == 1) return true
                if ((state[v] ?: 0) == 0 && dfs(v)) return true
            }
            state[u] = 2
            return false
        }
        return nodes.any { (state[it.id] ?: 0) == 0 && dfs(it.id) }
    }

    fun findCommonConfounders(
        nodes: List<CausalNode>,
        edges: List<CausalEdge>,
        treatmentId: String,
        outcomeId: String
    ): List<String> {
        val active = edges.filter { it.enabled }
        val parents = mutableMapOf<String, MutableList<String>>()
        for (e in active) parents.getOrPut(e.to) { mutableListOf() }.add(e.from)

        fun ancestors(start: String): Set<String> {
            val visited = mutableSetOf<String>()
            val stack = ArrayDeque<String>()
            stack.add(start)
            while (stack.isNotEmpty()) {
                val cur = stack.removeFirst()
                for (p in parents[cur].orEmpty()) {
                    if (visited.add(p)) stack.add(p)
                }
            }
            return visited
        }

        val tAnc = ancestors(treatmentId)
        val yAnc = ancestors(outcomeId)
        return (tAnc intersect yAnc).filter { it != treatmentId && it != outcomeId }
    }

    fun estimateEffect(
        nodes: List<CausalNode>,
        edges: List<CausalEdge>,
        treatmentId: String,
        outcomeId: String,
        selectedConfounders: Set<String>,
        seed: Long = 42L,
        sampleSize: Int = 500
    ): CausalEstimate {
        val activeEdges = edges.filter { it.enabled }
        val commonConfounders = findCommonConfounders(nodes, edges, treatmentId, outcomeId)
        val effectiveAdjusted = selectedConfounders.filter { it != treatmentId && it != outcomeId }.sorted()

        // Topological ordering (fallback to node order if cycle introduced)
        val orderedIds = topologicalSort(nodes, activeEdges)
        val rng = Random(seed + 303)
        val data = mutableMapOf<String, DoubleArray>()
        for (n in nodes) data[n.id] = DoubleArray(sampleSize)

        val incoming = activeEdges.groupBy { it.to }
        for (i in 0 until sampleSize) {
            for (nid in orderedIds) {
                var value = gaussian(rng) * 0.65
                for (e in incoming[nid].orEmpty()) {
                    value += (data[e.from]?.get(i) ?: 0.0) * e.weight
                }
                data[nid]?.set(i, value)
            }
        }

        val x = data[treatmentId] ?: DoubleArray(sampleSize)
        val y = data[outcomeId] ?: DoubleArray(sampleSize)
        val obsCorr = pearsonCorrelation(x, y)

        // Backdoor adjustment via Frisch-Waugh-Lovell residualized OLS
        val adjVectors = effectiveAdjusted.mapNotNull { data[it] }
        val (ate, se) = residualizedOls(x, y, adjVectors)
        val ciLow = ate - 1.96 * se
        val ciHigh = ate + 1.96 * se

        // Rosenbaum-style sensitivity analysis across hidden confounding multiplier Γ
        val sensitivity = listOf(1.0, 1.25, 1.5, 1.75, 2.0, 2.5).map { gamma ->
            val biasAllowance = (gamma - 1.0) * 0.14
            val bounded = if (ate >= 0) (ate - biasAllowance).coerceAtLeast(-0.2)
            else (ate + biasAllowance).coerceAtMost(0.2)
            gamma to bounded
        }

        val missingConfounders = commonConfounders.filter { it !in selectedConfounders }
        val assumptions = buildList {
            add("Causal sufficiency: assumes no unmeasured confounders beyond the adjustment set.")
            add("Structural linearity: OLS backdoor estimate assumes additive linear relationships.")
            add("DAG acyclicity: directed edges must represent plausible temporal precedence.")
            if (missingConfounders.isNotEmpty()) {
                add("Warning: potential backdoor confounders unadjusted -> ${missingConfounders.joinToString(", ")}")
            } else {
                add("All graph-identified common ancestors are included in the adjustment set.")
            }
        }

        return CausalEstimate(
            treatmentId = treatmentId,
            outcomeId = outcomeId,
            adjustedSet = effectiveAdjusted,
            observationalCorr = obsCorr,
            backdoorAteEstimate = ate,
            ciLow = ciLow,
            ciHigh = ciHigh,
            sensitivityGamma = sensitivity,
            confoundingDetected = commonConfounders,
            assumptions = assumptions,
            warningNote = "Estimates derived from synthetic structural equations. Correlation or DAG output does NOT scientifically prove real-world causation."
        )
    }

    private fun topologicalSort(nodes: List<CausalNode>, edges: List<CausalEdge>): List<String> {
        val indeg = nodes.associate { it.id to 0 }.toMutableMap()
        val adj = nodes.associate { it.id to mutableListOf<String>() }
        for (e in edges) {
            if (e.from in adj && e.to in indeg) {
                adj[e.from]?.add(e.to)
                indeg[e.to] = (indeg[e.to] ?: 0) + 1
            }
        }
        val queue = ArrayDeque(indeg.filterValues { it == 0 }.keys)
        val result = mutableListOf<String>()
        while (queue.isNotEmpty()) {
            val u = queue.removeFirst()
            result.add(u)
            for (v in adj[u].orEmpty()) {
                indeg[v] = (indeg[v] ?: 1) - 1
                if (indeg[v] == 0) queue.add(v)
            }
        }
        return if (result.size == nodes.size) result else nodes.map { it.id }
    }

    private fun pearsonCorrelation(x: DoubleArray, y: DoubleArray): Double {
        val n = x.size
        if (n < 2) return 0.0
        val mx = x.average()
        val my = y.average()
        var num = 0.0
        var dx2 = 0.0
        var dy2 = 0.0
        for (i in 0 until n) {
            val dx = x[i] - mx
            val dy = y[i] - my
            num += dx * dy
            dx2 += dx * dx
            dy2 += dy * dy
        }
        val denom = sqrt(dx2 * dy2)
        return if (denom < 1e-9) 0.0 else (num / denom).coerceIn(-1.0, 1.0)
    }

    /** Computes coefficient of x on y controlling for Z using iterative orthogonalization. */
    private fun residualizedOls(
        x: DoubleArray,
        y: DoubleArray,
        controls: List<DoubleArray>
    ): Pair<Double, Double> {
        val n = x.size
        val rx = x.copyOf()
        val ry = y.copyOf()

        // Center
        val mx = rx.average(); val my = ry.average()
        for (i in 0 until n) { rx[i] -= mx; ry[i] -= my }

        // Residualize against each control iteratively (coordinate projection)
        val orthControls = controls.map { arr ->
            val m = arr.average()
            DoubleArray(n) { arr[it] - m }
        }
        repeat(3) {
            for (z in orthControls) {
                val zz = z.sumOf { it * it }
                if (zz < 1e-9) continue
                val xz = (0 until n).sumOf { rx[it] * z[it] } / zz
                val yz = (0 until n).sumOf { ry[it] * z[it] } / zz
                for (i in 0 until n) {
                    rx[i] -= xz * z[i]
                    ry[i] -= yz * z[i]
                }
            }
        }

        val xx = rx.sumOf { it * it }
        if (xx < 1e-9) return 0.0 to 0.1
        val beta = (0 until n).sumOf { rx[it] * ry[it] } / xx
        val rss = (0 until n).sumOf {
            val e = ry[it] - beta * rx[it]
            e * e
        }
        val df = (n - controls.size - 2).coerceAtLeast(1)
        val se = sqrt((rss / df) / xx)
        return beta to se.coerceAtLeast(0.01)
    }

    private fun gaussian(rng: Random): Double {
        val u1 = rng.nextDouble(1e-7, 1.0)
        val u2 = rng.nextDouble(0.0, 1.0)
        return sqrt(-2.0 * kotlin.math.ln(u1)) * kotlin.math.cos(2.0 * Math.PI * u2)
    }
}
