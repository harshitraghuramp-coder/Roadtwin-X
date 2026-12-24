package com.example.domain.engine

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.AgentFinding
import com.example.data.model.CounterfactualComparison
import com.example.data.model.Intersection
import com.example.data.model.OptimizationResult
import com.example.data.model.RoadSegment
import com.example.data.model.SimulationMetrics
import com.example.data.model.SimulationParams
import com.example.data.model.UncertaintyReport
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates real downloadable multi-page PDF research reports (via Android PdfDocument)
 * and reproducible CSV dataset exports, shared cleanly via FileProvider.
 */
object ReportExportEngine {

    private fun reportsDir(context: Context): File {
        val dir = File(context.cacheDir, "reports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun generatePdfReport(
        context: Context,
        params: SimulationParams,
        intersections: List<Intersection>,
        segments: List<RoadSegment>,
        metrics: SimulationMetrics,
        counterfactual: CounterfactualComparison?,
        agents: List<AgentFinding>,
        optimization: OptimizationResult?,
        uncertainty: UncertaintyReport?
    ): File {
        val pdf = PdfDocument()
        val pageWidth = 595 // A4 points
        val pageHeight = 842
        val margin = 40f

        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = margin + 10f

        val titlePaint = Paint().apply {
            color = Color.rgb(10, 20, 36)
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(2, 132, 199)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 10f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 8.5f
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - margin - 24f) {
                canvas.drawText("RoadTwin-X Report  |  Page $pageNum  |  Safer Speeds on Rural Roads & Highways", margin, pageHeight - 20f, mutedPaint)
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = margin + 10f
            }
        }

        fun drawWrapped(text: String, paint: Paint = bodyPaint, step: Float = 13.5f) {
            val maxChars = 84
            val words = text.split(" ")
            var line = StringBuilder()
            for (w in words) {
                if (line.length + w.length + 1 > maxChars) {
                    ensureSpace(step)
                    canvas.drawText(line.toString(), margin, y, paint)
                    y += step
                    line = StringBuilder(w)
                } else {
                    if (line.isNotEmpty()) line.append(" ")
                    line.append(w)
                }
            }
            if (line.isNotEmpty()) {
                ensureSpace(step)
                canvas.drawText(line.toString(), margin, y, paint)
                y += step
            }
        }

        fun sectionHeader(title: String) {
            ensureSpace(32f)
            y += 10f
            canvas.drawLine(margin, y - 6f, pageWidth - margin, y - 6f, linePaint)
            canvas.drawText(title, margin, y + 10f, sectionPaint)
            y += 26f
        }

        // Cover Header
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        canvas.drawText("RoadTwin-X — Rural Highway Speed Governance", margin, y, titlePaint)
        y += 18f
        canvas.drawText("Generated: $stamp  |  Seed: ${params.seed}  |  Weather: ${params.weather.label}", margin, y, mutedPaint)
        y += 14f
        canvas.drawText("DATA NOTICE: Synthetic NH-44 rural highway demonstration (18.6 km) — Hackathon 2027 theme.", margin, y, mutedPaint)
        y += 18f

        sectionHeader("1. Executive Summary & Rural Highway Configuration")
        drawWrapped("Corridor monitored: ${"%.1f".format(metrics.highwayLengthKm)} km across ${intersections.size} rural nodes and ${segments.size} segments. Traffic mix includes cars, motorcycles, trucks, buses, tractors, cyclists, and pedestrians.")
        drawWrapped("Speed Risk Index: ${"%.1f".format(metrics.speedRiskIndex)}/100 | Speed Variation (SD): ${"%.1f".format(metrics.speedDispersionKmh)} km/h | Safety Index: ${"%.1f".format(metrics.networkSafetyIndex)}/100 | Delay: ${"%.1f".format(metrics.avgVehicleDelaySec)}s | Conflicts: ${metrics.simulatedConflicts}.")
        drawWrapped("Surrogate safety means — TTC: ${"%.2f".format(metrics.avgTtcSec)}s, PET: ${"%.2f".format(metrics.avgPetSec)}s.")

        sectionHeader("2. High-Risk Intersections")
        for (inter in intersections.sortedByDescending { it.baselineRisk }) {
            ensureSpace(16f)
            drawWrapped("• ${inter.id} ${inter.name}: Risk ${"%.1f".format(inter.baselineRisk)} (${inter.severity.label}) | Lighting ${(inter.lightingScore * 100).toInt()}% | Crossing ${(inter.crossingQuality * 100).toInt()}% | Deficiencies: ${inter.infrastructureDeficiencies.size}")
        }

        if (counterfactual != null) {
            sectionHeader("3. Counterfactual Scenario Comparison")
            drawWrapped("Scenario: ${counterfactual.scenarioName} | Paired seeds: ${counterfactual.seedsUsed.joinToString(", ")}")
            drawWrapped("Relative Risk: ${"%.1f".format(counterfactual.baseline.relativeSafetyRisk)} → ${"%.1f".format(counterfactual.counterfactual.relativeSafetyRisk)} (Δ ${"%.1f".format(counterfactual.riskDeltaMean)}, 95% CI [${"%.1f".format(counterfactual.riskDeltaCiLow)}, ${"%.1f".format(counterfactual.riskDeltaCiHigh)}]).")
            drawWrapped("Simulated Conflict Reduction: ${"%.1f".format(counterfactual.conflictReductionPct)}% | Delay Δ: ${"%.1f".format(counterfactual.delayDeltaSec)}s | Accessibility Δ: +${"%.1f".format(counterfactual.accessibilityDelta)} | Illustrative Cost: ₹${"%.1f".format(counterfactual.estimatedCostLakhs)}L.")
            drawWrapped("Recommendation: ${counterfactual.recommendation}")
        }

        sectionHeader("4. Multi-Agent Evaluation Synthesis (9 Agents)")
        for (ag in agents) {
            drawWrapped("• ${ag.agentName} (${"%.1f".format(ag.objectiveScore)}/100, ±${"%.1f".format(ag.uncertaintyPct)}%): ${ag.findings.firstOrNull().orEmpty()}")
        }

        if (optimization != null) {
            sectionHeader("5. Budget Optimization Portfolio (₹${"%.1f".format(optimization.budgetLakhs)}L Illustrative)")
            val rec = optimization.recommended
            drawWrapped("Method: ${rec.method} (${optimization.executionTimeMs}ms). Total Spend: ₹${"%.1f".format(rec.totalCostLakhs)}L | Remaining: ₹${"%.1f".format(rec.remainingBudgetLakhs)}L | Expected Simulated Risk Reduction: ${"%.1f".format(rec.expectedRiskReductionPct)}%.")
            for (iv in rec.selectedInterventions) {
                drawWrapped("  - ${iv.id} ${iv.title} (${iv.targetName}): ₹${"%.1f".format(iv.costLakhs)}L | -${iv.safetyRiskReductionPct}% sim risk")
            }
        }

        if (uncertainty != null) {
            sectionHeader("6. Uncertainty Assessment & Limitations")
            drawWrapped("Bootstrap Mean Risk: ${"%.1f".format(uncertainty.bootstrapMeanRisk)} (95% CI [${"%.1f".format(uncertainty.bootstrapCiLow)}, ${"%.1f".format(uncertainty.bootstrapCiHigh)}], SD=${"%.2f".format(uncertainty.bootstrapStdDev)}).")
            drawWrapped("Data Completeness: ${"%.1f".format(uncertainty.dataCompletenessPct)}% | Distribution Shift: ${uncertainty.shiftStatus} (${"%.1f".format(uncertainty.distributionShiftScore)}%).")
            drawWrapped("Logistic Baseline Holdout (synthetic labels): Precision=${"%.2f".format(uncertainty.baselineModelPrecision)}, Recall=${"%.2f".format(uncertainty.baselineModelRecall)}, F1=${"%.2f".format(uncertainty.baselineModelF1)}, ROC-AUC=${"%.2f".format(uncertainty.baselineModelRocAuc)}, Brier=${"%.3f".format(uncertainty.brierCalibrationScore)}.")
            for (lim in uncertainty.limitations) {
                drawWrapped("• $lim")
            }
        }

        sectionHeader("7. Governance Disclaimer")
        drawWrapped("RoadTwin-X is strictly an advisory decision-support platform for safer speeds on rural roads and highways. It does not directly control live vehicles, signals, or infrastructure. Posted legal limits differ from context-dependent safety considerations.")

        canvas.drawText("RoadTwin-X Report  |  Page $pageNum  |  Safer Speeds on Rural Roads & Highways", margin, pageHeight - 20f, mutedPaint)
        pdf.finishPage(page)

        val fileName = "RoadTwinX_RuralSpeed_Report_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.pdf"
        val file = File(reportsDir(context), fileName)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    fun generateCsvExport(
        context: Context,
        intersections: List<Intersection>,
        segments: List<RoadSegment>,
        optimization: OptimizationResult?
    ): File {
        val sb = StringBuilder()
        sb.appendLine("# RoadTwin-X Synthetic NH-44 Rural Highway Export (Safer Speeds on Rural Roads & Highways)")
        sb.appendLine("type,id,name,risk_score,lighting_score,surface_or_crossing,drainage_score,volume_hr,cost_lakhs_illustrative")
        for (i in intersections) {
            sb.appendLine("intersection,${i.id},\"${i.name}\",${"%.2f".format(i.baselineRisk)},${"%.2f".format(i.lightingScore)},${"%.2f".format(i.crossingQuality)},${"%.2f".format(i.drainageScore)},${i.vehicleVolumePerHr},0")
        }
        for (s in segments) {
            sb.appendLine("segment,${s.id},\"${s.name}\",${"%.2f".format(s.riskScore)},${"%.2f".format(s.lightingScore)},${"%.2f".format(s.surfaceQuality)},${"%.2f".format(s.drainageScore)},${s.baseTrafficFlow},0")
        }
        optimization?.recommended?.selectedInterventions?.forEach { iv ->
            sb.appendLine("intervention,${iv.id},\"${iv.title}\",${"%.2f".format(iv.safetyRiskReductionPct)},0,0,0,${iv.usersAffectedDaily},${"%.2f".format(iv.costLakhs)}")
        }

        val fileName = "RoadTwinX_Data_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.csv"
        val file = File(reportsDir(context), fileName)
        file.writeText(sb.toString())
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "RoadTwin-X Export: ${file.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share ${file.name}"))
    }
}
