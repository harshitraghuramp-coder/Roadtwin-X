package com.example.domain.engine

import com.example.data.local.PostInterventionRecordEntity
import com.example.data.model.PostInterventionSummary
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Evaluates pre/post-intervention predictions against available observations, computes RMSE,
 * bias, and distribution drift, and enforces human approval prior to recalibration.
 */
object PostInterventionLearningEngine {

    fun defaultSyntheticRecords(): List<PostInterventionRecordEntity> = listOf(
        PostInterventionRecordEntity(
            id = "PI-01",
            interventionTitle = "Kothur Village Gateway (Synthetic Eval)",
            corridorName = "NH-44 Kothur",
            preRisk = 78.4,
            postRisk = 65.8,
            predictedReductionPct = 18.5,
            observedReductionPct = 16.1,
            sampleDays = 45,
            dataQualityLabel = "Synthetic Demo Observation",
            modelVersion = "baseline",
            approvedForRecalibration = false
        ),
        PostInterventionRecordEntity(
            id = "PI-02",
            interventionTitle = "Radar Speed Feedback Signs (Synthetic Eval)",
            corridorName = "NH-44 Rural Stretch",
            preRisk = 69.2,
            postRisk = 60.5,
            predictedReductionPct = 14.0,
            observedReductionPct = 12.6,
            sampleDays = 60,
            dataQualityLabel = "Synthetic Demo Observation",
            modelVersion = "baseline",
            approvedForRecalibration = false
        ),
        PostInterventionRecordEntity(
            id = "PI-03",
            interventionTitle = "Agri-Access Solar LED Lighting (Synthetic Eval)",
            corridorName = "Balanagar Approach",
            preRisk = 74.1,
            postRisk = 67.3,
            predictedReductionPct = 12.4,
            observedReductionPct = 9.2,
            sampleDays = 30,
            dataQualityLabel = "Synthetic Demo Observation",
            modelVersion = "baseline",
            approvedForRecalibration = false
        )
    )

    fun summarize(records: List<PostInterventionRecordEntity>): PostInterventionSummary {
        if (records.isEmpty()) {
            return PostInterventionSummary(
                modelVersion = "baseline",
                recordCount = 0,
                meanPredictedReductionPct = 0.0,
                meanObservedReductionPct = 0.0,
                rmsePct = 0.0,
                biasPct = 0.0,
                driftScore = 0.0,
                driftStatus = "No Data",
                recalibrationNeeded = false,
                recommendation = "Log pre/post-intervention records to monitor prediction accuracy and drift."
            )
        }

        val meanPred = records.map { it.predictedReductionPct }.average()
        val meanObs = records.map { it.observedReductionPct }.average()
        val rmse = sqrt(records.map {
            val e = it.predictedReductionPct - it.observedReductionPct
            e * e
        }.average())
        val bias = meanPred - meanObs
        val drift = (rmse / 8.0 + abs(bias) / 10.0).coerceIn(0.0, 1.0)
        val status = when {
            drift >= 0.55 -> "High Drift"
            drift >= 0.30 -> "Moderate Drift"
            else -> "Well Calibrated"
        }
        val recal = drift >= 0.30
        val rec = if (recal) {
            "Predicted vs observed gap (${"%.1f".format(bias)} pts bias) suggests conservative recalibration. Human engineer approval required before updating model weights."
        } else {
            "Model predictions track synthetic/logged observations closely. Continue periodic monitoring."
        }

        return PostInterventionSummary(
            modelVersion = records.first().modelVersion,
            recordCount = records.size,
            meanPredictedReductionPct = meanPred,
            meanObservedReductionPct = meanObs,
            rmsePct = rmse,
            biasPct = bias,
            driftScore = drift,
            driftStatus = status,
            recalibrationNeeded = recal,
            recommendation = rec
        )
    }
}
