package com.example.domain.engine

import com.example.data.model.Intersection
import com.example.data.model.SimulationMetrics
import com.example.data.model.V2xConfig
import com.example.data.model.V2xNotification
import com.example.data.model.V2xSimulationResult
import com.example.data.model.WeatherCondition
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Purely virtual Vehicle-to-Everything (V2V / V2I) simulation layer.
 * Never connects to or controls real vehicles or roadside infrastructure.
 */
object VirtualV2xEngine {

    fun simulate(
        config: V2xConfig,
        baseline: SimulationMetrics,
        intersections: List<Intersection>,
        weather: WeatherCondition,
        seed: Long = 42L
    ): V2xSimulationResult {
        val rng = Random(seed + 700L)
        val rsuCount = max(2, ((baseline.highwayLengthKm * 1000.0) / config.rsuSpacingMeters.coerceAtLeast(300)).roundToInt())

        val latencyPenalty = ((config.packetLatencyMs - 40).coerceAtLeast(0) / 260.0).coerceIn(0.0, 0.55)
        val effectiveCoverage = if (config.enabled) {
            (config.connectedVehiclePct / 100.0) * (config.reliabilityPct / 100.0) * (1.0 - latencyPenalty * 0.5)
        } else 0.0

        // Bounded, conservative relative simulated improvement from cooperative warnings
        val riskRedFactor = (effectiveCoverage * 0.24).coerceIn(0.0, 0.22)
        val conflictRedFactor = (effectiveCoverage * 0.30).coerceIn(0.0, 0.27)
        val v2xRisk = (baseline.relativeSafetyRisk * (1.0 - riskRedFactor)).coerceIn(18.0, 96.0)
        val v2xConflicts = (baseline.simulatedConflicts * (1.0 - conflictRedFactor)).roundToInt().coerceAtLeast(1)
        val delayDelta = if (config.enabled) -(effectiveCoverage * 2.8) else 0.0
        val warningLeadSec = if (config.enabled) (3.8 * (1.0 - latencyPenalty * 0.65)).coerceIn(0.8, 5.2) else 0.0

        val notes = intersections.take(5).flatMapIndexed { idx, node ->
            val delivered1 = config.enabled && rng.nextDouble() * 100.0 <= config.reliabilityPct
            val delivered2 = config.enabled && rng.nextDouble() * 100.0 <= config.reliabilityPct
            listOf(
                V2xNotification(
                    id = "V2X-${idx * 2 + 1}",
                    type = if (idx % 2 == 0) "V2I" else "VRU",
                    message = if (idx % 2 == 0) {
                        "RSU-${idx + 1}: Advisory speed transition ahead (${node.zoneType}, ${node.postedSpeedKmh} km/h)"
                    } else {
                        "RSU-${idx + 1}: Active pedestrian/bus-stop crossing alert near ${node.name.take(18)}"
                    },
                    latencyMs = (config.packetLatencyMs + rng.nextInt(-12, 24)).coerceAtLeast(12),
                    delivered = delivered1,
                    locationLabel = node.name
                ),
                V2xNotification(
                    id = "V2X-${idx * 2 + 2}",
                    type = if (weather != WeatherCondition.CLEAR) "WEATHER" else "V2V",
                    message = if (weather != WeatherCondition.CLEAR) {
                        "ENV ALERT: ${weather.label} — reduced sight distance on ${node.district}"
                    } else {
                        "V2V BSM: Slow agricultural/heavy vehicle ahead (ΔV ~${"%.0f".format(node.speedStdDevKmh * 1.4)} km/h)"
                    },
                    latencyMs = (config.packetLatencyMs + rng.nextInt(-8, 32)).coerceAtLeast(15),
                    delivered = delivered2,
                    locationLabel = node.name
                )
            )
        }

        val deliveredPct = if (config.enabled && notes.isNotEmpty()) {
            notes.count { it.delivered } * 100.0 / notes.size
        } else 0.0

        return V2xSimulationResult(
            config = config,
            baselineRisk = baseline.relativeSafetyRisk,
            v2xRisk = v2xRisk,
            baselineConflicts = baseline.simulatedConflicts,
            v2xConflicts = v2xConflicts,
            avgDelayDeltaSec = delayDelta,
            messageDeliveryRatePct = deliveredPct,
            effectiveWarningLeadSec = warningLeadSec,
            rsuCount = rsuCount,
            sampleNotifications = notes
        )
    }
}
