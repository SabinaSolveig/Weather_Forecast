package com.example.weatherforecast.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp

@Composable
fun ThermometerIcon(
    modifier: Modifier = Modifier.size(16.dp),
    tint: Color = DetailColors.feelsLike
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2
        val cy = size.height * 0.6f
        val bulbRadius = size.width * 0.25f
        val stemWidth = size.width * 0.2f
        val stemHeight = size.height * 0.5f

        drawRoundRect(
            color = tint,
            topLeft = Offset(cx - stemWidth / 2, cy - stemHeight),
            size = Size(stemWidth, stemHeight),
            cornerRadius = CornerRadius(stemWidth / 2, stemWidth / 2)
        )

        drawCircle(
            color = tint,
            radius = bulbRadius,
            center = Offset(cx, cy)
        )
    }
}

@Composable
fun HumidityIcon(
    modifier: Modifier = Modifier.size(16.dp),
    tint: Color = DetailColors.humidity
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2
        val cy = size.height * 0.6f
        val radius = size.width * 0.35f

        val path = Path().apply {
            moveTo(cx, size.height * 0.1f)
            lineTo(cx - radius, cy)
            quadraticBezierTo(
                cx - radius, cy + radius,
                cx, cy + radius * 1.3f
            )
            quadraticBezierTo(
                cx + radius, cy + radius,
                cx + radius, cy
            )
            close()
        }

        drawPath(path = path, color = tint)
    }
}

@Composable
fun WindIcon(
    modifier: Modifier = Modifier.size(16.dp),
    tint: Color = DetailColors.wind
) {
    Canvas(modifier = modifier) {
        val y1 = size.height * 0.3f
        val y2 = size.height * 0.5f
        val y3 = size.height * 0.7f

        drawLine(
            color = tint,
            start = Offset(size.width * 0.1f, y1),
            end = Offset(size.width * 0.9f, y1),
            strokeWidth = 2f
        )

        drawLine(
            color = tint,
            start = Offset(size.width * 0.2f, y2),
            end = Offset(size.width * 0.8f, y2),
            strokeWidth = 2f
        )

        drawLine(
            color = tint,
            start = Offset(size.width * 0.15f, y3),
            end = Offset(size.width * 0.7f, y3),
            strokeWidth = 2f
        )
    }
}

@Composable
fun PressureIcon(
    modifier: Modifier = Modifier.size(16.dp),
    tint: Color = DetailColors.pressure
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2
        val topY = size.height * 0.2f
        val bottomY = size.height * 0.8f

        val path = Path().apply {
            moveTo(cx, bottomY)
            lineTo(size.width * 0.2f, size.height * 0.5f)
            lineTo(size.width * 0.4f, size.height * 0.5f)
            lineTo(size.width * 0.4f, topY)
            lineTo(size.width * 0.6f, topY)
            lineTo(size.width * 0.6f, size.height * 0.5f)
            lineTo(size.width * 0.8f, size.height * 0.5f)
            close()
        }

        drawPath(path = path, color = tint)
    }
}