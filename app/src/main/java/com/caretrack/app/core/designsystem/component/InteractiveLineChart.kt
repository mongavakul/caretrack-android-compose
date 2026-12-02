package com.caretrack.app.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.caretrack.app.core.designsystem.theme.CareTrackSpacing
import kotlin.math.abs
import kotlin.math.roundToInt

@Immutable
data class LineChartPoint(
    val id: Long,
    val label: String,
    val fullTimestamp: String,
    val primaryValue: Float,
    val secondaryValue: Float? = null,
    val formattedValue: String
)

/**
 * Interactive single- or dual-series line chart built with Compose Canvas.
 * Supports tap and drag scrubbing to inspect individual readings.
 */
@Composable
fun InteractiveLineChart(
    points: List<LineChartPoint>,
    primaryColor: Color,
    primaryLabel: String,
    modifier: Modifier = Modifier,
    secondaryColor: Color? = null,
    secondaryLabel: String? = null
) {
    if (points.isEmpty()) return

    var selectedIndex by remember(points) { mutableStateOf(points.lastIndex) }
    val selectedPoint = points.getOrNull(selectedIndex) ?: points.last()

    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surface

    val allValues = buildList {
        points.forEach { point ->
            add(point.primaryValue)
            point.secondaryValue?.let { add(it) }
        }
    }
    val rawMin = allValues.minOrNull() ?: 0f
    val rawMax = allValues.maxOrNull() ?: 100f
    val paddingRange = ((rawMax - rawMin) * 0.2f).coerceAtLeast(4f)
    val minValue = (rawMin - paddingRange).coerceAtLeast(0f)
    val maxValue = rawMax + paddingRange
    val valueRange = (maxValue - minValue).coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth()) {
        // Selected point readout pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                .padding(horizontal = CareTrackSpacing.sm, vertical = CareTrackSpacing.xs),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = selectedPoint.fullTimestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
                Text(
                    text = selectedPoint.formattedValue,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(CareTrackSpacing.sm)) {
                LegendChip(color = primaryColor, label = primaryLabel)
                if (secondaryColor != null && secondaryLabel != null) {
                    LegendChip(color = secondaryColor, label = secondaryLabel)
                }
            }
        }

        Spacer(modifier = Modifier.height(CareTrackSpacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Y-axis min/mid/max labels
            Column(
                modifier = Modifier
                    .height(180.dp)
                    .padding(end = CareTrackSpacing.xs),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = maxValue.roundToInt().toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
                Text(
                    text = ((maxValue + minValue) / 2f).roundToInt().toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
                Text(
                    text = minValue.roundToInt().toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(180.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            selectedIndex = findNearestIndex(offset.x, size.width.toFloat(), points.size)
                        }
                    }
                    .pointerInput(points) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            selectedIndex = findNearestIndex(
                                change.position.x,
                                size.width.toFloat(),
                                points.size
                            )
                        }
                    }
            ) {
                val horizontalPadding = 14.dp.toPx()
                val verticalPadding = 12.dp.toPx()
                val chartWidth = (size.width - horizontalPadding * 2).coerceAtLeast(1f)
                val chartHeight = (size.height - verticalPadding * 2).coerceAtLeast(1f)

                // Dashed grid lines (top, mid, bottom)
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                listOf(0f, 0.5f, 1f).forEach { fraction ->
                    val y = verticalPadding + chartHeight * fraction
                    drawLine(
                        color = gridColor,
                        start = Offset(horizontalPadding, y),
                        end = Offset(size.width - horizontalPadding, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                }

                fun xForIndex(index: Int): Float {
                    return if (points.size == 1) {
                        horizontalPadding + chartWidth / 2f
                    } else {
                        horizontalPadding + (index.toFloat() / (points.size - 1)) * chartWidth
                    }
                }

                fun yForValue(value: Float): Float {
                    val normalized = ((value - minValue) / valueRange).coerceIn(0f, 1f)
                    return verticalPadding + chartHeight * (1f - normalized)
                }

                val primaryOffsets = points.mapIndexed { index, pt ->
                    Offset(xForIndex(index), yForValue(pt.primaryValue))
                }

                // Gradient area fill under primary curve
                if (primaryOffsets.size >= 2) {
                    val areaPath = Path().apply {
                        moveTo(primaryOffsets.first().x, verticalPadding + chartHeight)
                        primaryOffsets.forEach { offset -> lineTo(offset.x, offset.y) }
                        lineTo(primaryOffsets.last().x, verticalPadding + chartHeight)
                        close()
                    }
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.24f),
                                primaryColor.copy(alpha = 0.02f)
                            ),
                            startY = verticalPadding,
                            endY = verticalPadding + chartHeight
                        )
                    )
                }

                // Vertical guide line for selected point
                val selectedOffset = primaryOffsets[selectedIndex]
                drawLine(
                    color = primaryColor.copy(alpha = 0.35f),
                    start = Offset(selectedOffset.x, verticalPadding),
                    end = Offset(selectedOffset.x, verticalPadding + chartHeight),
                    strokeWidth = 1.5.dp.toPx()
                )

                // Secondary series (e.g., Diastolic Blood Pressure)
                if (secondaryColor != null && points.any { it.secondaryValue != null }) {
                    val secondaryOffsets = points.mapIndexedNotNull { index, pt ->
                        pt.secondaryValue?.let { Offset(xForIndex(index), yForValue(it)) }
                    }
                    if (secondaryOffsets.size >= 2) {
                        val secPath = Path().apply {
                            moveTo(secondaryOffsets.first().x, secondaryOffsets.first().y)
                            secondaryOffsets.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = secPath,
                            color = secondaryColor,
                            style = Stroke(
                                width = 2.5.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                    secondaryOffsets.forEachIndexed { idx, ptOffset ->
                        val isSelected = idx == selectedIndex
                        drawCircle(
                            color = if (isSelected) secondaryColor else surfaceColor,
                            radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
                            center = ptOffset
                        )
                        drawCircle(
                            color = secondaryColor,
                            radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
                            center = ptOffset,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                // Primary line
                if (primaryOffsets.size >= 2) {
                    val linePath = Path().apply {
                        moveTo(primaryOffsets.first().x, primaryOffsets.first().y)
                        primaryOffsets.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = linePath,
                        color = primaryColor,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                // Primary data points
                primaryOffsets.forEachIndexed { index, ptOffset ->
                    val isSelected = index == selectedIndex
                    if (isSelected) {
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.22f),
                            radius = 10.dp.toPx(),
                            center = ptOffset
                        )
                    }
                    drawCircle(
                        color = if (isSelected) primaryColor else surfaceColor,
                        radius = if (isSelected) 5.5.dp.toPx() else 4.dp.toPx(),
                        center = ptOffset
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = if (isSelected) 5.5.dp.toPx() else 4.dp.toPx(),
                        center = ptOffset,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }

        // X-axis first / mid / last labels
        if (points.size >= 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 28.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = points.first().label,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
                if (points.size >= 3) {
                    Text(
                        text = points[points.size / 2].label,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor
                    )
                }
                Text(
                    text = points.last().label,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
            }
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun findNearestIndex(touchX: Float, width: Float, count: Int): Int {
    if (count <= 1) return 0
    val padding = 24f
    val usable = (width - padding * 2).coerceAtLeast(1f)
    var bestIndex = 0
    var bestDist = Float.MAX_VALUE
    for (i in 0 until count) {
        val x = padding + (i.toFloat() / (count - 1)) * usable
        val dist = abs(touchX - x)
        if (dist < bestDist) {
            bestDist = dist
            bestIndex = i
        }
    }
    return bestIndex
}
