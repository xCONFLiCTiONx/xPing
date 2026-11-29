package com.xping.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xping.app.ui.theme.ChartGradientBottom
import com.xping.app.ui.theme.ChartGradientTop
import com.xping.app.ui.theme.ChartLineColor
import com.xping.app.ui.theme.CyanAccent
import com.xping.app.ui.theme.DarkBorder
import com.xping.app.ui.theme.DarkSurface
import com.xping.app.ui.theme.EmeraldSuccess
import com.xping.app.ui.theme.RoseError
import com.xping.app.ui.theme.TextMuted
import com.xping.app.ui.theme.TextSecondary

@Composable
fun LiveLatencyChart(
    latencyHistory: List<Float>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(DarkSurface, RoundedCornerShape(16.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REAL-TIME LATENCY GRAPH",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                if (latencyHistory.isNotEmpty()) {
                    val maxVal = latencyHistory.maxOrNull() ?: 0f
                    val minVal = latencyHistory.minOrNull() ?: 0f
                    Text(
                        text = "Range: ${minVal.toInt()}-${maxVal.toInt()} ms",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (latencyHistory.size < 2) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Waiting for ping packets...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 4.dp)
                ) {
                    val width = size.width
                    val height = size.height

                    val points = latencyHistory.takeLast(40)
                    val maxLatency = (points.maxOrNull() ?: 100f).coerceAtLeast(50f) * 1.15f
                    val minLatency = 0f

                    val stepX = width / (points.size - 1).coerceAtLeast(1)

                    // Draw Horizontal Grid Lines
                    val gridLines = 3
                    val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    for (i in 1..gridLines) {
                        val y = height * i / (gridLines + 1)
                        drawLine(
                            color = DarkBorder,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1f,
                            pathEffect = dashPathEffect
                        )
                    }

                    // Build Chart Path
                    val strokePath = Path()
                    val fillPath = Path()

                    points.forEachIndexed { index, value ->
                        val x = index * stepX
                        val normalizedY = 1f - ((value - minLatency) / (maxLatency - minLatency)).coerceIn(0f, 1f)
                        val y = normalizedY * height

                        if (index == 0) {
                            strokePath.moveTo(x, y)
                            fillPath.moveTo(x, height)
                            fillPath.lineTo(x, y)
                        } else {
                            val prevX = (index - 1) * stepX
                            val prevValue = points[index - 1]
                            val prevNormalizedY = 1f - ((prevValue - minLatency) / (maxLatency - minLatency)).coerceIn(0f, 1f)
                            val prevY = prevNormalizedY * height

                            val controlX1 = prevX + (x - prevX) / 2f
                            val controlY1 = prevY
                            val controlX2 = prevX + (x - prevX) / 2f
                            val controlY2 = y

                            strokePath.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
                            fillPath.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
                        }
                    }

                    fillPath.lineTo((points.size - 1) * stepX, height)
                    fillPath.close()

                    // Draw Gradient Area under Curve
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(ChartGradientTop, ChartGradientBottom),
                            startY = 0f,
                            endY = height
                        )
                    )

                    // Draw Line Path
                    drawPath(
                        path = strokePath,
                        color = ChartLineColor,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // Draw Last Data Point Pulse Dot
                    val lastX = (points.size - 1) * stepX
                    val lastValue = points.last()
                    val lastNormalizedY = 1f - ((lastValue - minLatency) / (maxLatency - minLatency)).coerceIn(0f, 1f)
                    val lastY = lastNormalizedY * height

                    val dotColor = when {
                        lastValue <= 0 -> RoseError
                        lastValue < 50 -> EmeraldSuccess
                        lastValue < 150 -> CyanAccent
                        else -> RoseError
                    }

                    drawCircle(
                        color = dotColor.copy(alpha = 0.3f),
                        radius = 8.dp.toPx(),
                        center = Offset(lastX, lastY)
                    )
                    drawCircle(
                        color = dotColor,
                        radius = 4.dp.toPx(),
                        center = Offset(lastX, lastY)
                    )
                }
            }
        }
    }
}
