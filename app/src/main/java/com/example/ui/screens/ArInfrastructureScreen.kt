package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.ArSceneConfig
import com.example.ui.components.DecisionSupportBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import org.json.JSONObject

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ArInfrastructureScreen() {
    var cfg by remember { mutableStateOf(ArSceneConfig()) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(cfg, webViewRef) {
        val json = JSONObject()
            .put("afterMode", cfg.afterMode)
            .put("showGateway", cfg.showGateway)
            .put("showSpeedFeedback", cfg.showSpeedFeedback)
            .put("showCrossing", cfg.showCrossing)
            .put("showLighting", cfg.showLighting)
            .put("showBusShelter", cfg.showBusShelter)
            .put("showRumbleStrips", cfg.showRumbleStrips)
            .put("lightingCondition", cfg.lightingCondition)
            .put("cameraPreset", cfg.cameraPreset)
            .toString()
        webViewRef?.evaluateJavascript("window.rtxApplyArConfig(${JSONObject.quote(json)});", null)
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("AR / 3D Infrastructure Studio", "Before-and-after rural highway 3D fallback preview", Icons.Outlined.ViewInAr)
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(265.dp)
                    .clip(RoundedCornerShape(14.dp)),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        webViewClient = WebViewClient()
                        loadUrl("file:///android_asset/ar_infra_preview.html")
                        webViewRef = this
                    }
                }
            )
        }
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (cfg.afterMode) "Mode: Proposed AFTER" else "Mode: Baseline BEFORE", style = MaterialTheme.typography.titleSmall)
                        Switch(checked = cfg.afterMode, onCheckedChange = { cfg = cfg.copy(afterMode = it) })
                    }
                    Text("Camera Viewpoint", style = MaterialTheme.typography.labelSmall)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("DRIVER", "OVERHEAD", "SIDE", "GATE").forEach { cam ->
                            FilterChip(selected = cfg.cameraPreset == cam, onClick = { cfg = cfg.copy(cameraPreset = cam) }, label = { Text(cam, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    Text("Visibility Condition", style = MaterialTheme.typography.labelSmall)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("DAY", "DUSK", "FOG").forEach { l ->
                            FilterChip(selected = cfg.lightingCondition == l, onClick = { cfg = cfg.copy(lightingCondition = l) }, label = { Text(l, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    Text("Proposed Infrastructure Elements", style = MaterialTheme.typography.labelSmall)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = cfg.showGateway, onClick = { cfg = cfg.copy(showGateway = !cfg.showGateway) }, label = { Text("Village Gate", style = MaterialTheme.typography.labelSmall) })
                        FilterChip(selected = cfg.showSpeedFeedback, onClick = { cfg = cfg.copy(showSpeedFeedback = !cfg.showSpeedFeedback) }, label = { Text("Radar Sign", style = MaterialTheme.typography.labelSmall) })
                        FilterChip(selected = cfg.showCrossing, onClick = { cfg = cfg.copy(showCrossing = !cfg.showCrossing) }, label = { Text("Raised Zebra", style = MaterialTheme.typography.labelSmall) })
                        FilterChip(selected = cfg.showLighting, onClick = { cfg = cfg.copy(showLighting = !cfg.showLighting) }, label = { Text("Solar LEDs", style = MaterialTheme.typography.labelSmall) })
                        FilterChip(selected = cfg.showBusShelter, onClick = { cfg = cfg.copy(showBusShelter = !cfg.showBusShelter) }, label = { Text("Bus Shelter", style = MaterialTheme.typography.labelSmall) })
                        FilterChip(selected = cfg.showRumbleStrips, onClick = { cfg = cfg.copy(showRumbleStrips = !cfg.showRumbleStrips) }, label = { Text("Rumble Strips", style = MaterialTheme.typography.labelSmall) })
                    }
                }
            }
        }
        item {
            DecisionSupportBanner("Interactive 3D fallback scene rendered inside WebView for devices without ARCore/WebXR hardware. Drag to orbit and compare visibility.")
        }
    }
}
