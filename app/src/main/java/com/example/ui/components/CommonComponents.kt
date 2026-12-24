package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ParetoPoint
import com.example.data.model.RiskSeverity
import com.example.data.model.color
import com.example.ui.theme.RoadTwinColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentBorder: Color? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp,
        border = BorderStroke(
            width = 1.dp,
            color = accentBorder ?: MaterialTheme.colorScheme.outline
        )
    ) {
        Box(modifier = Modifier.padding(14.dp)) {
            content()
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = RoadTwinColors.semantic.textMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun KpiTile(
    label: String,
    value: String,
    unitOrDelta: String? = null,
    accent: Color = MaterialTheme.colorScheme.primary,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = RoadTwinColors.semantic.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent.copy(alpha = 0.9f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!unitOrDelta.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = unitOrDelta,
                    style = MaterialTheme.typography.labelSmall,
                    color = RoadTwinColors.semantic.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SeverityChip(severity: RiskSeverity, labelOverride: String? = null) {
    val sem = RoadTwinColors.semantic
    val fg = severity.color(sem.positive, sem.warning, sem.high, sem.critical)
    val bg = severity.color(sem.positiveContainer, sem.warningContainer, sem.highContainer, sem.criticalContainer)
    val statusIcon = when (severity) {
        RiskSeverity.LOW -> Icons.Outlined.CheckCircle
        RiskSeverity.MODERATE -> Icons.Outlined.WarningAmber
        RiskSeverity.HIGH -> Icons.Outlined.ReportProblem
        RiskSeverity.CRITICAL -> Icons.Outlined.ErrorOutline
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .border(0.8.dp, fg.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = statusIcon,
            contentDescription = "${severity.label} severity",
            tint = fg,
            modifier = Modifier.size(11.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = (labelOverride ?: severity.label).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SyntheticDataBadge(modifier: Modifier = Modifier) {
    val sem = RoadTwinColors.semantic
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(sem.warningContainer.copy(alpha = 0.7f))
            .border(1.dp, sem.warning.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Science,
            contentDescription = null,
            tint = sem.warning,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "SYNTHETIC DEMO DATA",
            style = MaterialTheme.typography.labelSmall,
            color = sem.warning,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DecisionSupportBanner(text: String) {
    val sem = RoadTwinColors.semantic
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(sem.infoContainer.copy(alpha = 0.55f))
            .border(1.dp, sem.info.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = sem.info,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun LineSeriesChart(
    values: List<Double>,
    labels: List<String>,
    lineColor: Color,
    secondaryValues: List<Double>? = null,
    secondaryColor: Color? = null,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(155.dp)
) {
    val gridColor = RoadTwinColors.semantic.gridLine
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (values.size < 2) return@Canvas
            val all = if (secondaryValues != null) values + secondaryValues else values
            val minV = (all.minOrNull() ?: 0.0) * 0.90
            val maxV = ((all.maxOrNull() ?: 100.0) * 1.08).coerceAtLeast(minV + 1.0)
            val span = maxV - minV

            // Horizontal reference lines
            for (g in 0..3) {
                val y = size.height * (g / 3f)
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            }

            fun drawLineSet(pts: List<Double>, color: Color, fill: Boolean) {
                val path = Path()
                val fillPath = Path()
                val stepX = size.width / (pts.size - 1).coerceAtLeast(1)
                pts.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = size.height - ((v - minV) / span).toFloat().coerceIn(0f, 1f) * size.height
                    if (idx == 0) {
                        path.moveTo(x, y)
                        fillPath.moveTo(x, size.height)
                        fillPath.lineTo(x, y)
                    } else {
                        path.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                    if (idx == pts.lastIndex) {
                        fillPath.lineTo(x, size.height)
                        fillPath.close()
                    }
                }
                if (fill) {
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0.02f))
                        )
                    )
                }
                drawPath(path, color = color, style = Stroke(width = 3.2f, cap = StrokeCap.Round))
                pts.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = size.height - ((v - minV) / span).toFloat().coerceIn(0f, 1f) * size.height
                    drawCircle(color = color, radius = 4f, center = Offset(x, y))
                }
            }

            if (secondaryValues != null && secondaryColor != null && secondaryValues.size >= 2) {
                drawLineSet(secondaryValues, secondaryColor, false)
            }
            drawLineSet(values, lineColor, true)
        }
        if (labels.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val step = (labels.size / 4).coerceAtLeast(1)
                labels.filterIndexed { i, _ -> i % step == 0 || i == labels.lastIndex }.take(5).forEach {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = RoadTwinColors.semantic.textMuted
                    )
                }
            }
        }
    }
}

@Composable
fun HorizontalBarList(
    items: List<Pair<String, Double>>,
    barColor: Color,
    suffix: String = "%",
    maxValue: Double? = null
) {
    val maxV = (maxValue ?: items.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (label, value) ->
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${"%.1f".format(value)}$suffix",
                        style = MaterialTheme.typography.labelMedium,
                        color = barColor
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((value / maxV).toFloat().coerceIn(0.03f, 1f))
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(barColor)
                    )
                }
            }
        }
    }
}

@Composable
fun VerticalBarChart(
    items: List<Pair<String, Double>>,
    barColor: Color,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(135.dp)
) {
    val maxV = (items.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)
    val gridColor = RoadTwinColors.semantic.gridLine
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (items.isEmpty()) return@Canvas
            drawLine(gridColor, Offset(0f, size.height), Offset(size.width, size.height), 1f)
            drawLine(gridColor, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), 1f)
            val slot = size.width / items.size
            val barW = slot * 0.58f
            items.forEachIndexed { idx, (_, v) ->
                val h = ((v / maxV).toFloat().coerceIn(0.04f, 1f)) * (size.height - 6f)
                val x = idx * slot + (slot - barW) / 2f
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            items.forEach { (lbl, _) ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = RoadTwinColors.semantic.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
fun ParetoScatterChart(
    points: List<ParetoPoint>,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(180.dp)
) {
    val sem = RoadTwinColors.semantic
    val optimalColor = sem.positive
    val cyan = MaterialTheme.colorScheme.primary
    val muted = sem.textMuted.copy(alpha = 0.45f)
    val grid = sem.gridLine

    Canvas(modifier = modifier.padding(6.dp)) {
        if (points.isEmpty()) return@Canvas
        val maxCost = (points.maxOfOrNull { it.costLakhs } ?: 15.0).coerceAtLeast(1.0)
        val maxBen = (points.maxOfOrNull { it.safetyBenefit } ?: 50.0).coerceAtLeast(1.0)

        for (i in 0..4) {
            val y = size.height * i / 4f
            val x = size.width * i / 4f
            drawLine(grid, Offset(0f, y), Offset(size.width, y), 1f)
            drawLine(grid, Offset(x, 0f), Offset(x, size.height), 1f)
        }

        val frontier = points.filter { it.isOptimal }.sortedBy { it.costLakhs }
        if (frontier.size >= 2) {
            val path = Path()
            frontier.forEachIndexed { idx, p ->
                val px = (p.costLakhs / maxCost).toFloat().coerceIn(0.03f, 0.97f) * size.width
                val py = size.height - (p.safetyBenefit / maxBen).toFloat().coerceIn(0.03f, 0.95f) * size.height
                if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            drawPath(path, color = optimalColor.copy(alpha = 0.7f), style = Stroke(width = 2.5f))
        }

        points.forEach { p ->
            val px = (p.costLakhs / maxCost).toFloat().coerceIn(0.03f, 0.97f) * size.width
            val py = size.height - (p.safetyBenefit / maxBen).toFloat().coerceIn(0.03f, 0.95f) * size.height
            when {
                p.label == "Optimal" -> {
                    drawCircle(cyan.copy(alpha = 0.25f), radius = 18f, center = Offset(px, py))
                    drawCircle(cyan, radius = 9f, center = Offset(px, py))
                }
                p.isOptimal -> drawCircle(optimalColor, radius = 6f, center = Offset(px, py))
                else -> drawCircle(muted, radius = 4f, center = Offset(px, py))
            }
        }
    }
}

@Composable
fun RadarCriteriaChart(
    labels: List<String>,
    seriesA: List<Double>,
    seriesAColor: Color,
    seriesB: List<Double>? = null,
    seriesBColor: Color? = null,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(190.dp)
) {
    val grid = RoadTwinColors.semantic.gridLine
    Canvas(modifier = modifier) {
        val n = labels.size
        if (n < 3) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = (size.minDimension / 2f) * 0.78f

        for (ring in 1..4) {
            val r = radius * ring / 4f
            val p = Path()
            for (i in 0 until n) {
                val angle = -Math.PI / 2 + i * 2 * Math.PI / n
                val x = cx + (cos(angle) * r).toFloat()
                val y = cy + (sin(angle) * r).toFloat()
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
            drawPath(p, color = grid, style = Stroke(1f))
        }
        for (i in 0 until n) {
            val angle = -Math.PI / 2 + i * 2 * Math.PI / n
            drawLine(grid, Offset(cx, cy), Offset(cx + (cos(angle) * radius).toFloat(), cy + (sin(angle) * radius).toFloat()), 1f)
        }

        fun drawPoly(vals: List<Double>, color: Color) {
            val p = Path()
            for (i in 0 until n) {
                val v = (vals.getOrElse(i) { 50.0 } / 100.0).coerceIn(0.05, 1.0)
                val angle = -Math.PI / 2 + i * 2 * Math.PI / n
                val x = cx + (cos(angle) * radius * v).toFloat()
                val y = cy + (sin(angle) * radius * v).toFloat()
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
            drawPath(p, color = color.copy(alpha = 0.22f))
            drawPath(p, color = color, style = Stroke(2.8f))
        }

        if (seriesB != null && seriesBColor != null) drawPoly(seriesB, seriesBColor)
        drawPoly(seriesA, seriesAColor)
    }
}
