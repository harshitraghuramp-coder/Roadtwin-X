package com.example.domain.engine

import com.example.data.model.Intersection
import com.example.data.model.Intervention
import com.example.data.model.VruEquityReport
import com.example.data.model.VruEquityWeights
import com.example.data.model.VruGroupScorecard

/**
 * Evaluates accessibility and fairness across 7 road-user groups without inferring
 * any personal demographic attributes from photos or tracking data.
 */
object VruEquityEngine {

    fun evaluate(
        intersections: List<Intersection>,
        appliedInterventions: List<Intervention>,
        weights: VruEquityWeights = VruEquityWeights()
    ): VruEquityReport {
        val avgCross = intersections.map { it.crossingQuality }.average().takeIf { !it.isNaN() } ?: 0.5
        val avgLight = intersections.map { it.lightingScore }.average().takeIf { !it.isNaN() } ?: 0.5
        val avgSurf = intersections.map { it.drainageScore }.average().takeIf { !it.isNaN() } ?: 0.5
        val avgRisk = intersections.map { it.baselineRisk }.average().takeIf { !it.isNaN() } ?: 60.0

        val crossBoost = appliedInterventions.sumOf { it.crossingBoost }.coerceAtMost(0.50)
        val lightBoost = appliedInterventions.sumOf { it.lightingBoost }.coerceAtMost(0.50)
        val transitBoost = appliedInterventions.sumOf { it.transitBoost }.coerceAtMost(0.50)
        val surfBoost = appliedInterventions.sumOf { it.surfaceBoost }.coerceAtMost(0.50)
        val accessBoost = (appliedInterventions.sumOf { it.pedestrianAccessGain } / 90.0).coerceAtMost(0.35)
        val safetyBoost = (appliedInterventions.sumOf { it.safetyRiskReductionPct } / 120.0).coerceAtMost(0.38)

        val wSum = (weights.accessibility + weights.crossingAvailability + weights.waitTime +
            weights.infraAccessibility + weights.transitAccess + weights.simulatedSafety).coerceAtLeast(0.01)

        fun scoreFor(
            group: String,
            baseAccess: Double,
            baseCross: Double,
            baseWaitSec: Double,
            baseInfra: Double,
            baseTransit: Double,
            need: String,
            groupMult: Double
        ): VruGroupScorecard {
            val baseSafety = (100.0 - avgRisk).coerceIn(15.0, 90.0)
            val baseWaitScore = (100.0 - baseWaitSec * 1.4).coerceIn(10.0, 95.0)
            val base = (
                weights.accessibility * baseAccess +
                    weights.crossingAvailability * baseCross +
                    weights.waitTime * baseWaitScore +
                    weights.infraAccessibility * baseInfra +
                    weights.transitAccess * baseTransit +
                    weights.simulatedSafety * baseSafety
                ) / wSum

            val newWait = (baseWaitSec * (1.0 - (crossBoost + transitBoost) * 0.42)).coerceAtLeast(8.0)
            val newWaitScore = (100.0 - newWait * 1.4).coerceIn(10.0, 98.0)
            val improved = (
                weights.accessibility * (baseAccess + accessBoost * 80.0 * groupMult).coerceAtMost(98.0) +
                    weights.crossingAvailability * (baseCross + crossBoost * 65.0 * groupMult).coerceAtMost(98.0) +
                    weights.waitTime * newWaitScore +
                    weights.infraAccessibility * (baseInfra + (lightBoost + surfBoost) * 45.0 * groupMult).coerceAtMost(98.0) +
                    weights.transitAccess * (baseTransit + transitBoost * 75.0 * groupMult).coerceAtMost(98.0) +
                    weights.simulatedSafety * (baseSafety + safetyBoost * 85.0).coerceAtMost(98.0)
                ) / wSum

            return VruGroupScorecard(
                groupName = group,
                baselineScore = base.coerceIn(0.0, 100.0),
                withInterventionsScore = improved.coerceIn(0.0, 100.0),
                delta = improved - base,
                keyNeed = need,
                waitTimeSec = newWait
            )
        }

        val cPct = avgCross * 100.0
        val lPct = avgLight * 100.0
        val sPct = avgSurf * 100.0

        val cards = listOf(
            scoreFor("Pedestrians", 48.0, cPct, 34.0, (lPct + sPct) / 2.0, 52.0, "Raised crossings & continuous shoulders", 1.1),
            scoreFor("Cyclists", 42.0, cPct * 0.88, 22.0, sPct * 0.92, 36.0, "Paved shoulders & separation from trucks", 1.05),
            scoreFor("Children (School)", 38.0, cPct * 0.82, 40.0, lPct * 0.85, 44.0, "School-zone calming & flashing beacons", 1.2),
            scoreFor("Elderly Users", 36.0, cPct * 0.80, 44.0, (lPct + sPct) / 2.0, 48.0, "Longer crossing phases & median refuges", 1.18),
            scoreFor("Persons w/ Disabilities", 31.0, cPct * 0.72, 48.0, sPct * 0.74, 42.0, "Step-free tactile ramps & curb cuts", 1.22),
            scoreFor("Rural Communities", 46.0, cPct * 0.90, 32.0, lPct * 0.84, 46.0, "Village gateways & dusk solar lighting", 1.08),
            scoreFor("Public Transit Users", 50.0, cPct * 0.94, 30.0, lPct * 0.90, 58.0, "Recessed bus bays & shaded aprons", 1.12)
        )

        val compBase = cards.map { it.baselineScore }.average()
        val compImp = cards.map { it.withInterventionsScore }.average()

        return VruEquityReport(
            compositeBaseline = compBase,
            compositeWithInterventions = compImp,
            weights = weights,
            groupScorecards = cards,
            policyTradeoffs = listOf(
                "Raised platforms & village gateways slightly add through-truck travel time (+1–3s/node) while boosting VRU crossing equity.",
                "Paved shoulder repairs improve cyclist/cart safety without imposing signal delay on highway traffic."
            ),
            recommendations = listOf(
                "Prioritize step-free raised crossings near schools, hospitals, and highway bus stops.",
                "Maintain lighting score ≥ 75% at evening rural market aprons and village approaches.",
                "Pair recessed bus bays with median pedestrian refuges for two-stage crossings."
            )
        )
    }
}
