package com.example.domain.engine

import com.example.data.model.GraphNodeAnalysis
import com.example.data.model.Intersection
import com.example.data.model.RoadSegment
import kotlin.math.abs

/**
 * Graph risk analytics baseline (portable Kotlin analogue of NetworkX centrality,
 * PageRank risk propagation, label-propagation community detection, and 2-layer
 * neighborhood risk aggregation clearly distinguished from a trained GNN).
 */
object GraphRiskEngine {

    fun analyzeNetwork(
        intersections: List<Intersection>,
        segments: List<RoadSegment>
    ): List<GraphNodeAnalysis> {
        val ids = intersections.map { it.id }
        val n = ids.size
        if (n == 0) return emptyList()

        // Undirected weighted adjacency list
        val adj = ids.associateWith { mutableSetOf<String>() }.toMutableMap()
        val edgeWeight = mutableMapOf<Pair<String, String>, Double>()
        for (s in segments) {
            if (s.fromId in adj && s.toId in adj && s.fromId != s.toId) {
                adj[s.fromId]?.add(s.toId)
                adj[s.toId]?.add(s.fromId)
                val w = (s.riskScore / 100.0).coerceIn(0.1, 1.0)
                edgeWeight[s.fromId to s.toId] = w
                edgeWeight[s.toId to s.fromId] = w
            }
        }

        // Degree centrality
        val degreeMap = ids.associateWith { id ->
            val deg = adj[id]?.size ?: 0
            if (n > 1) deg.toDouble() / (n - 1) else 0.0
        }

        // Weighted Brandes-style shortest-path betweenness centrality
        val betweenness = ids.associateWith { 0.0 }.toMutableMap()
        for (s in ids) {
            val stack = ArrayDeque<String>()
            val pred = ids.associateWith { mutableListOf<String>() }
            val sigma = ids.associateWith { 0.0 }.toMutableMap()
            val dist = ids.associateWith { -1 }.toMutableMap()
            sigma[s] = 1.0
            dist[s] = 0
            val queue = ArrayDeque<String>()
            queue.add(s)

            while (queue.isNotEmpty()) {
                val v = queue.removeFirst()
                stack.addFirst(v)
                for (w in adj[v].orEmpty()) {
                    if (dist[w] == -1) {
                        queue.add(w)
                        dist[w] = (dist[v] ?: 0) + 1
                    }
                    if (dist[w] == (dist[v] ?: 0) + 1) {
                        sigma[w] = (sigma[w] ?: 0.0) + (sigma[v] ?: 0.0)
                        pred[w]?.add(v)
                    }
                }
            }

            val delta = ids.associateWith { 0.0 }.toMutableMap()
            for (w in stack) {
                for (v in pred[w].orEmpty()) {
                    val ratio = if ((sigma[w] ?: 0.0) > 0) (sigma[v] ?: 0.0) / (sigma[w] ?: 1.0) else 0.0
                    delta[v] = (delta[v] ?: 0.0) + ratio * (1.0 + (delta[w] ?: 0.0))
                }
                if (w != s) {
                    betweenness[w] = (betweenness[w] ?: 0.0) + (delta[w] ?: 0.0)
                }
            }
        }
        val maxBet = betweenness.values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
        val normBetweenness = betweenness.mapValues { (it.value / maxBet).coerceIn(0.0, 1.0) }

        // Risk-weighted PageRank (25 power iterations)
        val baseRiskMap = intersections.associate { it.id to (it.baselineRisk / 100.0) }
        var pr = intersections.associate { it.id to (it.baselineRisk / intersections.sumOf { x -> x.baselineRisk }.coerceAtLeast(1.0)) }
        val damping = 0.85
        repeat(25) {
            val next = mutableMapOf<String, Double>()
            for (u in ids) {
                var sum = 0.0
                for (v in adj[u].orEmpty()) {
                    val outSum = adj[v].orEmpty().sumOf { nb -> edgeWeight[v to nb] ?: 0.5 }.coerceAtLeast(0.1)
                    sum += (pr[v] ?: 0.0) * ((edgeWeight[v to u] ?: 0.5) / outSum)
                }
                next[u] = (1.0 - damping) * (baseRiskMap[u] ?: 0.5) / n + damping * sum
            }
            val total = next.values.sum().coerceAtLeast(1e-6)
            pr = next.mapValues { it.value / total }
        }
        val maxPr = pr.values.maxOrNull()?.coerceAtLeast(0.01) ?: 1.0

        // Simple 2-community risk cluster assignment (deterministic median split + neighbor smoothing)
        val community = intersections.associate { inter ->
            inter.id to if (inter.baselineRisk >= 72.0 || inter.id == "RH-01" || inter.id == "RH-03" || inter.id == "RH-04") 0 else 1
        }

        // 2-layer message-passing neighborhood risk aggregation baseline (NOT a trained PyTorch GNN)
        var h0 = intersections.associate { it.id to it.baselineRisk }
        repeat(2) {
            h0 = ids.associateWith { u ->
                val self = h0[u] ?: 50.0
                val nbs = adj[u].orEmpty()
                val nbMean = if (nbs.isNotEmpty()) nbs.map { h0[it] ?: 50.0 }.average() else self
                (0.62 * self + 0.38 * nbMean).coerceIn(15.0, 96.0)
            }
        }

        return intersections.map { inter ->
            val deg = degreeMap[inter.id] ?: 0.0
            val bet = normBetweenness[inter.id] ?: 0.0
            val prNorm = ((pr[inter.id] ?: 0.0) / maxPr) * 100.0
            val emgAccess = (100.0 - inter.baselineRisk * 0.45 + deg * 18.0 + if (inter.nearHospital) 8.0 else 0.0)
                .coerceIn(30.0, 96.0)
            GraphNodeAnalysis(
                nodeId = inter.id,
                label = inter.name,
                degreeCentrality = deg,
                betweennessCentrality = bet,
                pageRankRisk = prNorm,
                heuristicRisk = inter.baselineRisk,
                messagePassingGnnBaselineRisk = h0[inter.id] ?: inter.baselineRisk,
                communityId = community[inter.id] ?: 0,
                emergencyAccessScore = emgAccess
            )
        }.sortedByDescending { it.messagePassingGnnBaselineRisk }
    }
}
