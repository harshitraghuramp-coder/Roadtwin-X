package com.example.domain.engine

import android.graphics.Bitmap
import android.graphics.Color
import com.example.data.model.GisRouteCorridor
import com.example.data.model.SatelliteChangeReport
import java.util.UUID
import kotlin.math.abs

/**
 * Computes vegetation (ExG proxy), brightness, and broad land-use change indicators
 * from user-uploaded imagery (via zero-permission Photo Picker) or generates a clearly
 * labeled corridor baseline assessment tied to OSM settlement counts.
 *
 * Explicitly does NOT claim that coarse satellite imagery detects small potholes or pedestrians.
 */
object SatelliteIntelligenceEngine {

    private const val LIMITATION =
        "Sentinel-2 / coarse optical imagery (10m–30m/px) CANNOT reliably detect small road potholes, faded paint, or individual pedestrians. Field audits are required."

    fun analyzeCorridorBaseline(corridor: GisRouteCorridor?): SatelliteChangeReport {
        val villageCount = corridor?.infraFeatures?.count {
            it.kind == com.example.data.model.GisInfraKind.VILLAGE
        } ?: 3
        val schoolCount = corridor?.infraFeatures?.count {
            it.kind == com.example.data.model.GisInfraKind.SCHOOL ||
                it.kind == com.example.data.model.GisInfraKind.HOSPITAL
        } ?: 2

        val builtDelta = (4.2 + villageCount * 1.15).coerceIn(2.0, 22.0)
        val vegDelta = -(builtDelta * 0.58)
        val changeIdx = (builtDelta * 3.1 + schoolCount * 4.0).coerceIn(12.0, 88.0)

        return SatelliteChangeReport(
            id = "SAT-${UUID.randomUUID().toString().take(6)}",
            areaName = corridor?.corridorTitle ?: "NH-44 Rural Stretch (Synthetic Reference)",
            sourceLabel = "Sentinel-2 Compatible Reference Baseline (10m/px) + OSM Context",
            resolutionMeters = 10.0,
            builtUpDeltaPct = builtDelta,
            vegetationDeltaPct = vegDelta,
            brightnessMean = 124.0,
            changeIndex = changeIdx,
            zonesFlagged = buildList {
                add("$villageCount mapped village/settlement approach zone(s) showing ribbon expansion risk")
                if (schoolCount > 0) add("$schoolCount school/hospital precinct(s) recommended for speed-audit review")
                add("Broad agricultural-to-built-up shoulder edge transition warrants field inspection")
            },
            analyzedCustomImage = false,
            limitationNote = LIMITATION
        )
    }

    fun analyzeUploadedBitmap(
        fileName: String,
        bitmap: Bitmap
    ): SatelliteChangeReport {
        // Sample grid across image for fast, deterministic RGB + ExG (Excess Green) calculation
        val stepX = maxOf(1, bitmap.width / 80)
        val stepY = maxOf(1, bitmap.height / 80)
        var total = 0
        var greenDom = 0
        var builtBright = 0
        var sumLum = 0.0

        var y = 0
        while (y < bitmap.height) {
            var x = 0
            while (x < bitmap.width) {
                val px = bitmap.getPixel(x, y)
                val r = Color.red(px)
                val g = Color.green(px)
                val b = Color.blue(px)
                val exG = 2 * g - r - b
                val lum = 0.299 * r + 0.587 * g + 0.114 * b
                sumLum += lum
                if (exG > 22) greenDom++
                if (lum > 145 && abs(r - g) < 28 && abs(g - b) < 28) builtBright++
                total++
                x += stepX
            }
            y += stepY
        }
        val denom = total.coerceAtLeast(1).toDouble()
        val vegShare = (greenDom / denom) * 100.0
        val builtShare = (builtBright / denom) * 100.0
        val meanLum = sumLum / denom
        val changeIdx = (builtShare * 0.9 + (100.0 - vegShare) * 0.35).coerceIn(10.0, 95.0)

        return SatelliteChangeReport(
            id = "SAT-${UUID.randomUUID().toString().take(6)}",
            areaName = fileName,
            sourceLabel = "Uploaded Image Pixel Analysis (RGB / ExG Vegetation Proxy)",
            resolutionMeters = 10.0,
            builtUpDeltaPct = builtShare,
            vegetationDeltaPct = vegShare,
            brightnessMean = meanLum,
            changeIndex = changeIdx,
            zonesFlagged = listOf(
                "Estimated bright/built-up surface share: ${"%.1f".format(builtShare)}%",
                "Estimated vegetation cover (ExG proxy): ${"%.1f".format(vegShare)}%",
                if (builtShare > 30.0) "Elevated built-up density — review settlement speed transitions."
                else "Predominantly open/rural land cover observed."
            ),
            analyzedCustomImage = true,
            limitationNote = LIMITATION
        )
    }
}
