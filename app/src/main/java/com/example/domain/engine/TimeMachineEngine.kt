package com.example.domain.engine

import com.example.data.local.TwinSnapshotEntity
import com.example.data.model.SimulationMetrics
import com.example.data.model.SimulationParams
import com.example.data.model.TimeMachineComparison
import java.util.UUID

/**
 * Helper for creating reproducible Digital Twin snapshots and side-by-side comparisons.
 */
object TimeMachineEngine {

    fun captureSnapshot(
        name: String,
        bookmarkLabel: String,
        corridorLabel: String,
        params: SimulationParams,
        metrics: SimulationMetrics,
        equityIndex: Double,
        notes: String
    ): TwinSnapshotEntity {
        return TwinSnapshotEntity(
            id = "SNP-${UUID.randomUUID().toString().take(8)}",
            name = name.ifBlank { "Snapshot (${params.weather.label})" },
            bookmarkLabel = bookmarkLabel.ifBlank { "Saved" },
            corridorLabel = corridorLabel,
            seed = params.seed,
            weatherName = params.weather.name,
            appliedInterventionsCsv = params.appliedInterventionIds.sorted().joinToString(","),
            relativeRisk = metrics.relativeSafetyRisk,
            speedRiskIndex = metrics.speedRiskIndex,
            simulatedConflicts = metrics.simulatedConflicts,
            equityIndex = equityIndex,
            avgDelaySec = metrics.avgVehicleDelaySec,
            notes = notes
        )
    }

    fun compare(a: TwinSnapshotEntity, b: TwinSnapshotEntity): TimeMachineComparison {
        val rDelta = b.relativeRisk - a.relativeRisk
        val srDelta = b.speedRiskIndex - a.speedRiskIndex
        val cDelta = b.simulatedConflicts - a.simulatedConflicts
        val eqDelta = b.equityIndex - a.equityIndex
        val note = when {
            rDelta < -2.0 -> "Scenario '${b.name}' lowers relative risk by ${"%.1f".format(-rDelta)} pts vs '${a.name}' (equity ${if (eqDelta >= 0) "+" else ""}${"%.1f".format(eqDelta)})."
            rDelta > 2.0 -> "Scenario '${b.name}' increases relative risk by +${"%.1f".format(rDelta)} pts vs '${a.name}'."
            else -> "Scenarios show comparable aggregate relative risk (Δ=${"%.1f".format(rDelta)} pts)."
        }
        return TimeMachineComparison(
            snapshotAName = a.name,
            snapshotBName = b.name,
            riskDelta = rDelta,
            speedRiskDelta = srDelta,
            conflictsDelta = cDelta,
            equityDelta = eqDelta,
            notes = note
        )
    }
}
