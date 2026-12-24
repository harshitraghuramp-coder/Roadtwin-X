package com.example.domain.engine

import com.example.data.model.AgentType
import com.example.data.model.Intersection
import com.example.data.model.Intervention
import com.example.data.model.LiveSimulationSnapshot
import com.example.data.model.LiveVehicleAgent
import com.example.data.model.RoadSegment
import com.example.data.model.SignalState
import com.example.data.model.SimulationMetrics
import com.example.data.model.SimulationParams
import com.example.data.model.TimeSeriesPoint
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Deterministic discrete-time heterogeneous rural highway traffic simulation engine
 * modeling cars, motorcycles, trucks, buses, tractors, cyclists, and pedestrians.
 */
class TrafficSimulationEngine(
    private val intersections: List<Intersection>,
    private val segments: List<RoadSegment>,
    private val interventionCatalogue: List<Intervention>
) {
    private val intById = intersections.associateBy { it.id }
    private val segById = segments.associateBy { it.id }
    private val totalHighwayKm = (segments.sumOf { it.lengthMeters } / 1000.0).coerceAtLeast(1.0)

    fun evaluateSummary(params: SimulationParams): SimulationMetrics {
        val rng = Random(params.seed)
        val applied = interventionCatalogue.filter { it.id in params.appliedInterventionIds }

        val lightingBoost = applied.sumOf { it.lightingBoost }.coerceAtMost(0.65)
        val surfaceBoost = applied.sumOf { it.surfaceBoost }.coerceAtMost(0.65)
        val crossingBoost = applied.sumOf { it.crossingBoost }.coerceAtMost(0.65)
        val signalBoost = applied.sumOf { it.signalBoost }.coerceAtMost(0.55)
        val transitBoost = applied.sumOf { it.transitBoost }.coerceAtMost(0.55)
        val speedVarFactor = applied.fold(1.0) { acc, iv ->
            acc * (1.0 - (iv.speedVarianceReductionPct / 100.0) * 0.65)
        }.coerceIn(0.45, 1.0)
        val directDelayDelta = applied.sumOf { it.delayChangeSec }
        val directAccessGain = applied.sumOf { it.pedestrianAccessGain }
        val directRiskFactor = applied.fold(1.0) { acc, iv ->
            acc * (1.0 - (iv.safetyRiskReductionPct / 100.0) * 0.76)
        }.coerceIn(0.38, 1.0)

        val avgSurface = (segments.map { it.surfaceQuality }.average() + surfaceBoost * 0.35).coerceIn(0.25, 0.98)
        val avgLighting = (intersections.map { it.lightingScore }.average() + lightingBoost * 0.45).coerceIn(0.25, 0.99)
        val avgCrossing = (intersections.map { it.crossingQuality }.average() + crossingBoost * 0.50).coerceIn(0.20, 0.99)
        val avgDrainage = (intersections.map { it.drainageScore }.average() + surfaceBoost * 0.22).coerceIn(0.25, 0.98)

        val vol = params.trafficVolumeFactor
        val pedVol = params.pedestrianVolumeFactor
        val weather = params.weather
        val offsetPenalty = kotlin.math.abs(params.greenPhaseOffsetSec) * 0.28
        val effectiveFriction = (avgSurface * weather.frictionFactor).coerceIn(0.32, 1.0)
        val effectiveVis = (avgLighting * weather.visibilityFactor).coerceIn(0.28, 1.0)

        var totalDelay = 0.0
        var totalQueue = 0.0
        var maxQueue = 0
        var totalConflicts = 0
        var criticalConflicts = 0
        var totalPedWait = 0.0
        var throughputSum = 0.0

        val baseFlowPerInt = intersections.map { it.vehicleVolumePerHr }.average()
        val effectiveDemand = baseFlowPerInt * vol * (1.0 - transitBoost * 0.12)

        for (step in 0 until 30) {
            val wave = 0.85 + 0.30 * kotlin.math.sin(step * 0.42 + rng.nextDouble(-0.2, 0.2))
            val arrivals = (effectiveDemand / 60.0) * wave * (0.92 + rng.nextDouble(0.0, 0.16))
            val capacity = 56.0 * (0.85 + signalBoost * 0.32) * effectiveFriction - offsetPenalty * 0.7
            val queue = max(0.0, (arrivals - capacity * 0.74) * 1.35 + rng.nextDouble(0.8, 4.2))
            val delay = (16.5 + queue * 1.75 + offsetPenalty * 0.85 + (1.0 - effectiveFriction) * 13.5 + directDelayDelta * 0.6)
                .coerceAtLeast(8.0)
            val pedWait = (22.0 + pedVol * 8.8 - crossingBoost * 15.0 - signalBoost * 5.0 + params.greenPhaseOffsetSec * 0.3 + rng.nextDouble(-1.8, 1.8))
                .coerceAtLeast(8.5)

            val conflictLambda = (
                2.0 * vol * pedVol * weather.conflictMultiplier *
                    speedVarFactor *
                    (1.34 - avgCrossing * 0.45) *
                    (1.28 - effectiveVis * 0.38) *
                    (1.22 - effectiveFriction * 0.30) *
                    (1.12 - avgDrainage * 0.18) *
                    directRiskFactor
                ).coerceAtLeast(0.25)

            val stepConflicts = poissonLike(conflictLambda, rng)
            totalConflicts += stepConflicts
            val critShare = (0.18 + (1.0 - effectiveVis) * 0.18 + (1.0 - effectiveFriction) * 0.15).coerceIn(0.08, 0.50)
            criticalConflicts += (stepConflicts * critShare + rng.nextDouble(-0.25, 0.45)).roundToInt().coerceIn(0, stepConflicts)

            totalDelay += delay
            totalQueue += queue
            maxQueue = max(maxQueue, queue.roundToInt())
            totalPedWait += pedWait
            throughputSum += min(arrivals, capacity) * 60.0
        }

        val avgDelay = totalDelay / 30.0
        val avgQueue = totalQueue / 30.0
        val avgPedWait = totalPedWait / 30.0
        val throughput = (throughputSum / 30.0).roundToInt()

        val speedDispersion = (intersections.map { it.speedStdDevKmh }.average() * speedVarFactor * (0.94 + weather.conflictMultiplier * 0.08))
            .coerceIn(7.5, 29.0)

        val speedRisk = (
            (speedDispersion / 25.0) * 42.0 +
                (1.0 - effectiveVis) * 20.0 +
                (1.0 - effectiveFriction) * 16.0 +
                (1.0 - avgCrossing) * 16.0
            ).coerceIn(16.0, 96.0)

        val rawRisk = (
            22.0 +
                (totalConflicts / 145.0) * 34.0 +
                speedRisk * 0.32 +
                (1.0 - avgCrossing) * 10.0
            ) * (0.85 + 0.15 * directRiskFactor) + rng.nextDouble(-1.0, 1.0)

        val relRisk = rawRisk.coerceIn(14.0, 96.0)
        val accessibility = (
            46.0 + avgCrossing * 26.0 + avgLighting * 12.0 + directAccessGain * 0.45 - (avgPedWait - 20.0) * 0.35
            ).coerceIn(22.0, 97.0)

        val avgTtc = (1.30 + (100.0 - relRisk) * 0.025 + rng.nextDouble(-0.08, 0.08)).coerceIn(0.75, 4.2)
        val avgPet = (1.58 + (100.0 - relRisk) * 0.028 + rng.nextDouble(-0.10, 0.10)).coerceIn(0.85, 4.8)

        return SimulationMetrics(
            seed = params.seed,
            highwayLengthKm = totalHighwayKm,
            avgVehicleDelaySec = avgDelay,
            throughputVehPerHr = throughput,
            avgQueueLength = avgQueue,
            maxQueueLength = maxQueue,
            pedestrianWaitSec = avgPedWait,
            speedDispersionKmh = speedDispersion,
            speedRiskIndex = speedRisk,
            heavyAgriMixPct = 34.2,
            simulatedConflicts = totalConflicts,
            criticalConflicts = criticalConflicts,
            accessibilityIndex = accessibility,
            relativeSafetyRisk = relRisk,
            networkSafetyIndex = (100.0 - relRisk).coerceIn(4.0, 92.0),
            avgTtcSec = avgTtc,
            avgPetSec = avgPet
        )
    }

    fun generateTimeline(params: SimulationParams): List<TimeSeriesPoint> {
        val rng = Random(params.seed + 77)
        val summary = evaluateSummary(params)
        val labels = listOf("00s", "15s", "30s", "45s", "60s", "75s", "90s", "105s", "120s", "135s", "150s", "165s")
        return labels.mapIndexed { idx, label ->
            val wave = kotlin.math.sin(idx * 0.65) * 0.12 + rng.nextDouble(-0.05, 0.05)
            TimeSeriesPoint(
                tick = idx,
                label = label,
                riskIndex = (summary.speedRiskIndex * (1.0 + wave)).coerceIn(10.0, 98.0),
                conflicts = max(0, ((summary.simulatedConflicts / 12.0) * (1.0 + wave * 2.0)).roundToInt()),
                avgDelay = (summary.avgVehicleDelaySec * (1.0 + wave * 0.8)).coerceAtLeast(8.0),
                queueLength = (summary.avgQueueLength * (1.0 + wave * 1.1)).coerceAtLeast(1.0)
            )
        }
    }

    fun initializeLiveSnapshot(params: SimulationParams): LiveSimulationSnapshot {
        val rng = Random(params.seed + 13)
        val vehicleCount = (34 * params.trafficVolumeFactor).roundToInt().coerceIn(18, 56)
        val pedCount = (14 * params.pedestrianVolumeFactor).roundToInt().coerceIn(8, 26)
        val agents = mutableListOf<LiveVehicleAgent>()

        for (i in 0 until vehicleCount) {
            val seg = segments[rng.nextInt(segments.size)]
            val progress = rng.nextFloat()
            val roll = rng.nextFloat()
            val type = when {
                roll < 0.24f -> AgentType.CAR
                roll < 0.48f -> AgentType.MOTORCYCLE
                roll < 0.64f -> AgentType.TRUCK
                roll < 0.74f -> AgentType.BUS
                roll < 0.88f -> AgentType.TRACTOR
                else -> AgentType.CYCLIST
            }
            val laneOff = if (type == AgentType.TRACTOR || type == AgentType.CYCLIST) {
                if (i % 2 == 0) 0.015f else -0.015f
            } else {
                if (i % 2 == 0) 0.007f else -0.007f
            }
            val pos = computePos(seg, progress, laneOff)
            agents.add(
                LiveVehicleAgent(
                    id = i,
                    type = type,
                    segmentId = seg.id,
                    progress = progress,
                    laneOffset = laneOff,
                    speedFactor = (0.085f * type.speedMultiplier + rng.nextFloat() * 0.025f).coerceAtLeast(0.022f),
                    isWaiting = false,
                    x = pos.first,
                    y = pos.second,
                    headingRad = pos.third
                )
            )
        }

        for (i in 0 until pedCount) {
            val node = intersections[rng.nextInt(intersections.size)]
            val seg = segments.firstOrNull { it.fromId == node.id } ?: segments.first()
            agents.add(
                LiveVehicleAgent(
                    id = vehicleCount + i,
                    type = AgentType.PEDESTRIAN,
                    segmentId = seg.id,
                    progress = rng.nextFloat() * 0.2f,
                    laneOffset = 0.025f * if (i % 2 == 0) 1f else -1f,
                    speedFactor = 0.018f + rng.nextFloat() * 0.012f,
                    isWaiting = false,
                    x = node.x + (rng.nextFloat() - 0.5f) * 0.06f,
                    y = node.y + (rng.nextFloat() - 0.5f) * 0.06f,
                    headingRad = rng.nextFloat() * 6.28f
                )
            )
        }

        return LiveSimulationSnapshot(
            simTimeSec = 0.0,
            isRunning = false,
            vehicles = agents,
            signals = computeSignals(0.0, params.greenPhaseOffsetSec),
            activeConflictPoints = emptyList(),
            metrics = evaluateSummary(params),
            timeline = generateTimeline(params)
        )
    }

    fun stepLiveSnapshot(
        current: LiveSimulationSnapshot,
        params: SimulationParams,
        dtSec: Double
    ): LiveSimulationSnapshot {
        val nextTime = current.simTimeSec + dtSec * params.speedMultiplier
        val signals = computeSignals(nextTime, params.greenPhaseOffsetSec)
        val frictionMod = params.weather.frictionFactor.toFloat().coerceIn(0.55f, 1.0f)

        val updatedAgents = current.vehicles.map { agent ->
            val seg = segById[agent.segmentId] ?: segments.first()
            val toInt = intById[seg.toId]
            val sig = toInt?.let { signals[it.id] }
            val isApproachingRed = agent.type != AgentType.PEDESTRIAN &&
                agent.type != AgentType.CYCLIST &&
                agent.progress in 0.79f..0.92f &&
                sig != null &&
                !isSignalGreenForSegment(seg, sig)

            val newProgress: Float
            val newSegId: String
            if (isApproachingRed) {
                newProgress = agent.progress
                newSegId = agent.segmentId
            } else {
                val moved = agent.progress + agent.speedFactor * frictionMod * (dtSec * params.speedMultiplier).toFloat()
                if (moved >= 1.0f) {
                    val outgoing = segments.filter { it.fromId == seg.toId }
                    val pick = outgoing.getOrNull((agent.id + nextTime.toInt()) % outgoing.size.coerceAtLeast(1))
                        ?: segments.first()
                    newSegId = pick.id
                    newProgress = 0.02f
                } else {
                    newSegId = agent.segmentId
                    newProgress = moved
                }
            }

            val targetSeg = segById[newSegId] ?: segments.first()
            val (x, y, heading) = computePos(targetSeg, newProgress, agent.laneOffset)
            agent.copy(
                segmentId = newSegId,
                progress = newProgress,
                isWaiting = isApproachingRed,
                x = x,
                y = y,
                headingRad = heading
            )
        }

        // Detect speed-differential and VRU proximity conflicts
        val conflicts = mutableListOf<Pair<Float, Float>>()
        val slow = updatedAgents.filter { it.type == AgentType.PEDESTRIAN || it.type == AgentType.TRACTOR || it.type == AgentType.CYCLIST }
        val fast = updatedAgents.filter { (it.type == AgentType.CAR || it.type == AgentType.TRUCK || it.type == AgentType.MOTORCYCLE) && !it.isWaiting }
        for (s in slow) {
            for (f in fast) {
                if (hypot(s.x - f.x, s.y - f.y) < 0.052f) {
                    conflicts.add((s.x + f.x) / 2f to (s.y + f.y) / 2f)
                    if (conflicts.size >= 7) break
                }
            }
            if (conflicts.size >= 7) break
        }

        return current.copy(
            simTimeSec = nextTime,
            vehicles = updatedAgents,
            signals = signals,
            activeConflictPoints = conflicts
        )
    }

    private fun computeSignals(simTimeSec: Double, offsetSec: Int): Map<String, SignalState> {
        return intersections.associate { inter ->
            val cycle = (inter.signalCycleSec + offsetSec).coerceIn(55, 150)
            val t = ((simTimeSec + inter.id.hashCode().rem(19).let { kotlin.math.abs(it) }) % cycle)
            val half = cycle / 2.0
            val nsGreen = t < half
            val inCyclePhase = t % half
            val amber = inCyclePhase > (half - 4.0)
            val remaining = (half - inCyclePhase).roundToInt().coerceAtLeast(1)
            inter.id to SignalState(inter.id, nsGreen, amber, remaining)
        }
    }

    private fun isSignalGreenForSegment(seg: RoadSegment, signal: SignalState): Boolean {
        val from = intById[seg.fromId] ?: return true
        val to = intById[seg.toId] ?: return true
        val isNS = kotlin.math.abs(to.y - from.y) >= kotlin.math.abs(to.x - from.x)
        return if (isNS) signal.nsGreen else !signal.nsGreen
    }

    private fun computePos(seg: RoadSegment, progress: Float, laneOffset: Float): Triple<Float, Float, Float> {
        val from = intById[seg.fromId] ?: intersections.first()
        val to = intById[seg.toId] ?: intersections.last()
        val dx = to.x - from.x
        val dy = to.y - from.y
        val len = hypot(dx, dy).coerceAtLeast(0.001f)
        val nx = -dy / len
        val ny = dx / len
        val x = from.x + dx * progress + nx * laneOffset
        val y = from.y + dy * progress + ny * laneOffset
        val heading = atan2(dy, dx)
        return Triple(x.coerceIn(0.03f, 0.97f), y.coerceIn(0.03f, 0.97f), heading)
    }

    private fun poissonLike(lambda: Double, rng: Random): Int {
        val l = kotlin.math.exp(-lambda.coerceAtMost(20.0))
        var k = 0
        var p = 1.0
        do {
            k++
            p *= rng.nextDouble()
        } while (p > l && k < 40)
        return (k - 1).coerceAtLeast(0)
    }
}
