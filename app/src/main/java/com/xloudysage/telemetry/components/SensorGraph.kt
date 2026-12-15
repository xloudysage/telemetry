package com.xloudysage.telemetry.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.xloudysage.telemetry.collectors.SensorSample
import java.util.Locale

@Composable
fun SensorGraph(
    samples: List<SensorSample>,
    labels: List<String>,
    unit: String
) {
    if (samples.isEmpty()) {
        Text("Waiting for graph data...")
        return
    }

    val colors = listOf(
        Color(0xFFE57373),
        Color(0xFF66BB6A),
        Color(0xFF42A5F5)
    )

    val allValues = samples.flatMap { it.values }

    val minimum = allValues.minOrNull() ?: 0f
    val maximum = allValues.maxOrNull() ?: 1f

    val padding = maxOf(
        (maximum - minimum) * 0.1f,
        0.01f
    )

    val lower = minimum - padding
    val upper = maximum + padding
    val range = upper - lower

    val endTime = samples.last().timestampNanos
    val startTime = endTime - 10000000000L

    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            for (axis in labels.indices) {
                Text(
                    labels[axis],
                    color = colors[axis]
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            String.format(Locale.US, "%.2f %s", upper, unit),
            style = MaterialTheme.typography.labelSmall
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            for (line in 0..4) {
                val y = size.height * line / 4

                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            for (axis in labels.indices) {
                val path = Path()
                var first = true
                var lastPoint = Offset.Zero

                for (sample in samples) {
                    if (
                        sample.timestampNanos < startTime ||
                        axis >= sample.values.size
                    ) {
                        continue
                    }

                    val x = (
                        (sample.timestampNanos - startTime) /
                            10000000000.0
                        ).toFloat() * size.width

                    val y = size.height -
                        ((sample.values[axis] - lower) / range) *
                        size.height

                    lastPoint = Offset(x, y)

                    if (first) {
                        path.moveTo(x, y)
                        first = false
                    } else {
                        path.lineTo(x, y)
                    }
                }

                if (!first) {
                    drawPath(
                        path = path,
                        color = colors[axis],
                        style = Stroke(width = 2.dp.toPx())
                    )

                    drawCircle(
                        color = colors[axis],
                        radius = 3.dp.toPx(),
                        center = lastPoint
                    )
                }
            }
        }

        Text(
            String.format(Locale.US, "%.2f %s", lower, unit),
            style = MaterialTheme.typography.labelSmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "-10s",
                style = MaterialTheme.typography.labelSmall
            )

            Text(
                "Latest",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
