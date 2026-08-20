package com.example.expensetracker.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetracker.domain.model.CategoryTotal

/**
 * Simple donut chart drawn with Canvas — no external charting library required.
 */
@Composable
fun CategoryPieChart(
    data: List<CategoryTotal>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(220.dp)) {
            val strokeWidth = 34.dp.toPx()
            var startAngle = -90f
            val diameter = size.minDimension - strokeWidth
            val topLeft = androidx.compose.ui.geometry.Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f
            )
            val arcSize = androidx.compose.ui.geometry.Size(diameter, diameter)

            if (data.isEmpty()) {
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Butt),
                    topLeft = topLeft,
                    size = arcSize
                )
            } else {
                data.forEach { item ->
                    val color = runCatching { Color(android.graphics.Color.parseColor(item.category.colorHex)) }
                        .getOrDefault(Color.Gray)
                    val sweep = (item.percentage / 100f) * 360f
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Butt),
                        topLeft = topLeft,
                        size = arcSize
                    )
                    startAngle += sweep
                }
            }
        }
        Text(
            text = if (data.isEmpty()) "No data" else "${data.size} ${if (data.size == 1) "category" else "categories"}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
