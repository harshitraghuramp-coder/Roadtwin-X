package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.AnimalCrossingReportEntity
import com.example.data.local.CitizenReportEntity
import com.example.data.local.GovernmentProjectEntity
import com.example.data.model.GisGpsState
import com.example.data.model.GisLayerMode
import com.example.data.model.GisOverlayKey
import com.example.data.model.GisRouteCorridor
import org.json.JSONArray
import org.json.JSONObject

object GisMapJsonSerializer {

    fun serializeCorridor(corridor: GisRouteCorridor): String {
        val root = JSONObject()
        root.put("id", corridor.id)
        root.put("highwayCode", corridor.highwayCode)
        root.put("startName", corridor.startName)
        root.put("endName", corridor.endName)
        root.put("isFallbackGeometry", corridor.isFallbackGeometry)
        root.put("start", JSONObject().put("lat", corridor.start.lat).put("lon", corridor.start.lon))
        root.put("end", JSONObject().put("lat", corridor.end.lat).put("lon", corridor.end.lon))

        val polyArr = JSONArray()
        val stride = maxOf(1, corridor.polyline.size / 360)
        var i = 0
        while (i < corridor.polyline.size) {
            val pt = corridor.polyline[i]
            polyArr.put(JSONObject().put("lat", pt.lat).put("lon", pt.lon))
            i += stride
        }
        corridor.polyline.lastOrNull()?.let { last ->
            polyArr.put(JSONObject().put("lat", last.lat).put("lon", last.lon))
        }
        root.put("polyline", polyArr)

        // Alternative routes (unselected only so selected route renders as primary risk corridor)
        val altArr = JSONArray()
        corridor.alternativeRoutes.forEachIndexed { idx, alt ->
            if (idx == corridor.selectedRouteIndex) return@forEachIndexed
            val aCoords = JSONArray()
            val aStride = maxOf(1, alt.polyline.size / 180)
            var j = 0
            while (j < alt.polyline.size) {
                val pt = alt.polyline[j]
                aCoords.put(JSONObject().put("lat", pt.lat).put("lon", pt.lon))
                j += aStride
            }
            altArr.put(
                JSONObject()
                    .put("index", idx)
                    .put("label", alt.label)
                    .put("coords", aCoords)
            )
        }
        root.put("alternatives", altArr)

        val segArr = JSONArray()
        corridor.segments.forEach { seg ->
            val sObj = JSONObject()
            sObj.put("id", seg.id)
            sObj.put("roadName", seg.roadName)
            sObj.put("lengthMeters", seg.lengthMeters)
            sObj.put("postedSpeedKmh", seg.postedSpeedKmh)
            sObj.put("relativeRiskScore", seg.relativeRiskScore)
            sObj.put("speedRiskIndex", seg.speedRiskIndex)
            sObj.put("severity", seg.severity.name)
            sObj.put("centerLat", seg.center.lat)
            sObj.put("centerLon", seg.center.lon)
            sObj.put("defCount", seg.deficiencies.size)
            sObj.put("defText", seg.deficiencies.joinToString("; "))
            sObj.put("recText", seg.recommendedInterventions.joinToString("; "))
            val cArr = JSONArray()
            seg.coordinates.forEach { pt ->
                cArr.put(JSONObject().put("lat", pt.lat).put("lon", pt.lon))
            }
            sObj.put("coords", cArr)
            segArr.put(sObj)
        }
        root.put("segments", segArr)

        val infraArr = JSONArray()
        corridor.infraFeatures.forEach { f ->
            infraArr.put(
                JSONObject()
                    .put("id", f.id)
                    .put("kind", f.kind.name)
                    .put("name", f.name)
                    .put("lat", f.lat)
                    .put("lon", f.lon)
                    .put("tagsSummary", f.tagsSummary)
            )
        }
        root.put("infra", infraArr)

        val hsArr = JSONArray()
        corridor.referenceHotspots.forEach { h ->
            hsArr.put(
                JSONObject()
                    .put("id", h.id)
                    .put("label", h.label)
                    .put("lat", h.lat)
                    .put("lon", h.lon)
                    .put("contextSummary", h.contextSummary)
                    .put("sourceCitation", h.sourceCitation)
            )
        }
        root.put("hotspots", hsArr)
        return root.toString()
    }

    fun serializeExtraMarkers(
        citizenReports: List<CitizenReportEntity>,
        animalReports: List<AnimalCrossingReportEntity>,
        govProjects: List<GovernmentProjectEntity>,
        corridor: GisRouteCorridor?
    ): String {
        val arr = JSONArray()
        citizenReports.take(60).forEach { r ->
            arr.put(
                JSONObject()
                    .put("kind", "CITIZEN")
                    .put("name", "${r.category} (${r.status})")
                    .put("lat", r.lat)
                    .put("lon", r.lon)
                    .put("detail", r.translatedEnglish.ifBlank { r.originalText })
                    .put("tag", "CITIZEN")
            )
        }
        animalReports.take(60).forEach { a ->
            arr.put(
                JSONObject()
                    .put("kind", "ANIMAL")
                    .put("name", "${a.species} crossing (${a.severity})")
                    .put("lat", a.lat)
                    .put("lon", a.lon)
                    .put("detail", "${a.description} • Season: ${a.seasonNote}")
                    .put("tag", if (a.verified) "VERIFIED" else "CITIZEN")
            )
        }
        val completed = govProjects.filter {
            it.statusName.contains("COMPLETED", ignoreCase = true) ||
                it.statusName.contains("MONITOR", ignoreCase = true)
        }
        val segs = corridor?.segments.orEmpty()
        completed.forEachIndexed { idx, p ->
            val anchor = segs.getOrNull(idx % segs.size.coerceAtLeast(1))?.center ?: return@forEachIndexed
            arr.put(
                JSONObject()
                    .put("kind", "COMPLETED")
                    .put("name", "Completed: ${p.title}")
                    .put("lat", anchor.lat + 0.002 * ((idx % 3) - 1))
                    .put("lon", anchor.lon + 0.002 * ((idx % 2) * 2 - 1))
                    .put("detail", "${p.department} • ₹${"%.1f".format(p.budgetLakhs)}L • Status: ${p.statusName}")
                    .put("tag", "VERIFIED")
            )
        }
        return arr.toString()
    }

    fun serializeOverlays(enabled: Set<GisOverlayKey>): String {
        val obj = JSONObject()
        GisOverlayKey.entries.forEach { key ->
            obj.put(key.name, key in enabled)
        }
        return obj.toString()
    }
}

private class GisJsBridge(
    private val onReady: () -> Unit,
    private val onSegmentClick: (String) -> Unit,
    private val onAlternativeClick: (Int) -> Unit,
    private val onLongPress: (Double, Double) -> Unit,
    private val onCamera: (Double, Double, Double, Double, Double) -> Unit,
    private val onMeasure: (Double) -> Unit
) {
    @JavascriptInterface
    fun onMapReady() = onReady()

    @JavascriptInterface
    fun onSegmentClicked(segId: String) = onSegmentClick(segId)

    @JavascriptInterface
    fun onAlternativeRouteClicked(index: Int) = onAlternativeClick(index)

    @JavascriptInterface
    fun onMapLongPress(lat: Double, lon: Double) = onLongPress(lat, lon)

    @JavascriptInterface
    fun onCameraChanged(lat: Double, lon: Double, zoom: Double, bearing: Double, pitch: Double) =
        onCamera(lat, lon, zoom, bearing, pitch)

    @JavascriptInterface
    fun onMeasureUpdated(distanceKm: Double) = onMeasure(distanceKm)
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MapLibreGisMapView(
    corridor: GisRouteCorridor?,
    layerMode: GisLayerMode,
    enabledOverlays: Set<GisOverlayKey>,
    selectedSegmentId: String?,
    citizenReports: List<CitizenReportEntity>,
    animalReports: List<AnimalCrossingReportEntity>,
    govProjects: List<GovernmentProjectEntity>,
    gps: GisGpsState,
    followGps: Boolean,
    isFullscreen: Boolean,
    is3DView: Boolean,
    isMeasuringDistance: Boolean,
    fitTrigger: Int,
    zoomInTrigger: Int,
    zoomOutTrigger: Int,
    resetNorthTrigger: Int,
    clearMeasureTrigger: Int,
    onSegmentClicked: (String) -> Unit,
    onAlternativeRouteClicked: (Int) -> Unit,
    onMapLongPress: (Double, Double) -> Unit,
    onCameraChanged: (Double, Double, Double, Double, Double) -> Unit,
    onMeasureUpdated: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var mapReady by remember { mutableStateOf(false) }

    val corridorJson = remember(corridor?.id, corridor?.generatedAtMs, corridor?.selectedRouteIndex) {
        corridor?.let { GisMapJsonSerializer.serializeCorridor(it) }
    }
    val extraMarkersJson = remember(citizenReports, animalReports, govProjects, corridor?.id) {
        GisMapJsonSerializer.serializeExtraMarkers(citizenReports, animalReports, govProjects, corridor)
    }
    val overlayJson = remember(enabledOverlays) {
        GisMapJsonSerializer.serializeOverlays(enabledOverlays)
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    cacheMode = WebSettings.LOAD_DEFAULT
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    allowFileAccess = false
                    allowContentAccess = false
                    userAgentString = "RoadTwinX (Android; MapLibre OpenStreetMap)"
                }
                webChromeClient = WebChromeClient()
                webViewClient = WebViewClient()
                addJavascriptInterface(
                    GisJsBridge(
                        onReady = { post { mapReady = true } },
                        onSegmentClick = { id -> post { onSegmentClicked(id) } },
                        onAlternativeClick = { idx -> post { onAlternativeRouteClicked(idx) } },
                        onLongPress = { lat, lon -> post { onMapLongPress(lat, lon) } },
                        onCamera = { la, lo, z, b, p -> post { onCameraChanged(la, lo, z, b, p) } },
                        onMeasure = { km -> post { onMeasureUpdated(km) } }
                    ),
                    "AndroidBridge"
                )
                loadUrl("file:///android_asset/gis_map.html")
                webViewRef = this
            }
        }
    )

    LaunchedEffect(mapReady, layerMode) {
        if (!mapReady) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxSetBaseLayer(${JSONObject.quote(layerMode.id)});", null)
    }

    LaunchedEffect(mapReady, overlayJson) {
        if (!mapReady) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxSetOverlays(${JSONObject.quote(overlayJson)});", null)
    }

    LaunchedEffect(mapReady, corridorJson) {
        if (!mapReady || corridorJson == null) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxRenderCorridor(${JSONObject.quote(corridorJson)}, true);", null)
    }

    LaunchedEffect(mapReady, extraMarkersJson) {
        if (!mapReady) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxSetExtraMarkers(${JSONObject.quote(extraMarkersJson)});", null)
    }

    LaunchedEffect(mapReady, selectedSegmentId) {
        if (!mapReady) return@LaunchedEffect
        webViewRef?.evaluateJavascript(
            "window.rtxSelectSegment(${JSONObject.quote(selectedSegmentId ?: "")});", null
        )
    }

    LaunchedEffect(mapReady, gps.isTracking, gps.lat, gps.lon, gps.accuracyMeters, followGps) {
        if (!mapReady) return@LaunchedEffect
        val wv = webViewRef ?: return@LaunchedEffect
        val lat = gps.lat
        val lon = gps.lon
        if (gps.isTracking && lat != null && lon != null) {
            val acc = gps.accuracyMeters ?: 25f
            wv.evaluateJavascript("window.rtxSetUserLocation($lat, $lon, $acc, $followGps);", null)
        } else {
            wv.evaluateJavascript("window.rtxClearUserLocation();", null)
        }
    }

    LaunchedEffect(mapReady, is3DView) {
        if (!mapReady) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxToggle3D($is3DView);", null)
    }

    LaunchedEffect(mapReady, isMeasuringDistance) {
        if (!mapReady) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxSetMeasureMode($isMeasuringDistance);", null)
    }

    LaunchedEffect(mapReady, isFullscreen) {
        if (!mapReady) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxInvalidateSize();", null)
    }

    LaunchedEffect(mapReady, fitTrigger) {
        if (!mapReady || fitTrigger == 0) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxFitCorridor();", null)
    }

    LaunchedEffect(mapReady, zoomInTrigger) {
        if (!mapReady || zoomInTrigger == 0) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxZoomIn();", null)
    }

    LaunchedEffect(mapReady, zoomOutTrigger) {
        if (!mapReady || zoomOutTrigger == 0) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxZoomOut();", null)
    }

    LaunchedEffect(mapReady, resetNorthTrigger) {
        if (!mapReady || resetNorthTrigger == 0) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxResetNorth();", null)
    }

    LaunchedEffect(mapReady, clearMeasureTrigger) {
        if (!mapReady || clearMeasureTrigger == 0) return@LaunchedEffect
        webViewRef?.evaluateJavascript("window.rtxClearMeasure();", null)
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                removeJavascriptInterface("AndroidBridge")
                destroy()
            }
            webViewRef = null
        }
    }
}
