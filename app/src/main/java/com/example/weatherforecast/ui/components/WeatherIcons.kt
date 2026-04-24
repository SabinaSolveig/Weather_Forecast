package com.example.weatherforecast.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

object WeatherColors {
    val sunny = hexToColor(0xFFFFB74D)
    val partlyCloudy = hexToColor(0xFF90A4AE)
    val cloudy = hexToColor(0xFF78909C)
    val foggy = hexToColor(0xFFBDBDBD)
    val drizzle = hexToColor(0xFF64B5F6)
    val rain = hexToColor(0xFF1E88E5)
    val freezingRain = hexToColor(0xFF64B5F6)
    val snow = hexToColor(0xFF90CAF9)
    val snowGrains = hexToColor(0xFFB0BEC5)
    val snowGrainsCloud = hexToColor(0xFFCFD8DC)
    val showers = hexToColor(0xFF455A64)
    val showersCloud = hexToColor(0xFF37474F)
    val showersRain = hexToColor(0xFF64B5F6)
    val snowfall = hexToColor(0xFFE3F2FD)
    val snowCloud = hexToColor(0xFFB0BEC5)
    val thunderstorm = hexToColor(0xFF212121)
    val lightning = hexToColor(0xFFFFD600)
    val unknown = hexToColor(0xFF607D8B)
    val mapDot = hexToColor(0xFFFF5252)
}
object GradientColors {
    val sunny = Pair(hexToColor(0xFFFF9800), hexToColor(0xFFFFB74D))
    val partlyCloudy = Pair(hexToColor(0xFF90A4AE), hexToColor(0xFFB0BEC5))
    val cloudy = Pair(hexToColor(0xFF607D8B), hexToColor(0xFF78909C))
    val foggy = Pair(hexToColor(0xFF9E9E9E), hexToColor(0xFFBDBDBD))
    val drizzle = Pair(hexToColor(0xFF42A5F5), hexToColor(0xFF64B5F6))
    val rain = Pair(hexToColor(0xFF1565C0), hexToColor(0xFF1E88E5))
    val snow = Pair(hexToColor(0xFF90CAF9), hexToColor(0xFFB3E5FC))
    val showers = Pair(hexToColor(0xFF263238), hexToColor(0xFF37474F))
    val snowfall = Pair(hexToColor(0xFFE3F2FD), hexToColor(0xFFF5F5F5))
    val thunderstorm = Pair(hexToColor(0xFF000000), hexToColor(0xFF212121))
    val default = Pair(hexToColor(0xFF546E7A), hexToColor(0xFF607D8B))
    val defaultHeader = Pair(hexToColor(0xFF2196F3), hexToColor(0xFF64B5F6))
}


@Composable
fun WeatherIcon(
    weatherCode: Int,
    modifier: Modifier = Modifier.size(64.dp),
    tint: Color = MaterialTheme.colorScheme.primary,
    strokeWidth: Float = 2f
) {
    Canvas(modifier = modifier) {
        when (weatherCode) {
            0 -> drawSunny(tint, strokeWidth)
            1 -> drawPartlyCloudy(tint, strokeWidth)
            2, 3 -> drawCloudy(tint, strokeWidth)
            45, 48 -> drawFoggy(tint, strokeWidth)
            51, 53, 55, 56, 57 -> drawDrizzle(tint, strokeWidth)
            61, 63, 65 -> drawRain(tint, strokeWidth)
            66, 67 -> drawFreezingRain(tint, strokeWidth)
            71, 73, 75 -> drawSnow(tint, strokeWidth)
            77 -> drawSnowGrains(tint, strokeWidth)
            80, 81, 82 -> drawShowers(tint, strokeWidth)
            85, 86 -> drawSnowfall(tint, strokeWidth)
            95, 96, 99 -> drawThunderstorm(tint, strokeWidth)
            else -> drawUnknown(tint, strokeWidth)
        }
    }
}

private fun DrawScope.drawSunny(color: Color, strokeWidth: Float) {
    val centerX = size.width / 2
    val centerY = size.height / 2
    val radius = size.width * 0.25f

    for (i in 0 until 8) {
        val angle = Math.toRadians(i * 45.0)
        val startX = centerX + radius * 1.3f * Math.cos(angle).toFloat()
        val startY = centerY + radius * 1.3f * Math.sin(angle).toFloat()
        val endX = centerX + radius * 1.7f * Math.cos(angle).toFloat()
        val endY = centerY + radius * 1.7f * Math.sin(angle).toFloat()
        drawLine(color = color, start = Offset(startX, startY), end = Offset(endX, endY), strokeWidth = strokeWidth * 1.5f)
    }
    drawCircle(color = color, radius = radius, center = Offset(centerX, centerY))
}

private fun DrawScope.drawPartlyCloudy(color: Color, strokeWidth: Float) {
    val cx = size.width * 0.55f
    val cy = size.height * 0.55f
    val r = size.width * 0.3f
    drawCircle(color = color.copy(alpha = 0.5f), radius = r * 0.6f, center = Offset(size.width * 0.3f, size.height * 0.3f))
    drawCircle(color = color, radius = r, center = Offset(cx - r * 0.4f, cy))
    drawCircle(color = color, radius = r * 0.9f, center = Offset(cx, cy - r * 0.3f))
    drawCircle(color = color, radius = r * 0.7f, center = Offset(cx + r * 0.5f, cy))
    drawCircle(color = color, radius = r * 0.5f, center = Offset(cx + r * 0.2f, cy + r * 0.4f))
    drawCircle(color = color, radius = r * 0.4f, center = Offset(cx - r * 0.3f, cy + r * 0.3f))
}

private fun DrawScope.drawCloudy(color: Color, strokeWidth: Float) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val r = size.width * 0.3f
    drawCircle(color = color, radius = r, center = Offset(cx - r * 0.4f, cy))
    drawCircle(color = color, radius = r * 1.1f, center = Offset(cx, cy - r * 0.3f))
    drawCircle(color = color, radius = r * 0.8f, center = Offset(cx + r * 0.5f, cy))
    drawCircle(color = color, radius = r * 0.6f, center = Offset(cx + r * 0.2f, cy + r * 0.4f))
    drawCircle(color = color, radius = r * 0.5f, center = Offset(cx - r * 0.2f, cy + r * 0.3f))
}

private fun DrawScope.drawFoggy(color: Color, strokeWidth: Float) {
    for (i in 0 until 4) {
        val y = size.height * (0.3f + i * 0.15f)
        drawLine(color = color, start = Offset(size.width * 0.2f, y), end = Offset(size.width * 0.8f, y), strokeWidth = strokeWidth * 2f)
    }
}

private fun DrawScope.drawDrizzle(color: Color, strokeWidth: Float) {
    drawCloudy(color, strokeWidth)
    for (i in 0 until 5) {
        val x = size.width * (0.3f + i * 0.12f)
        drawLine(color = color, start = Offset(x, size.height * 0.55f), end = Offset(x - strokeWidth, size.height * 0.8f), strokeWidth = strokeWidth)
    }
}

private fun DrawScope.drawRain(color: Color, strokeWidth: Float) {
    drawCloudy(color.copy(alpha = 0.8f), strokeWidth)
    for (i in 0 until 6) {
        val x = size.width * (0.25f + i * 0.12f)
        drawLine(color = color, start = Offset(x, size.height * 0.55f), end = Offset(x + strokeWidth, size.height * 0.85f), strokeWidth = strokeWidth * 1.5f)
    }
}

private fun DrawScope.drawFreezingRain(color: Color, strokeWidth: Float) {
    drawRain(WeatherColors.freezingRain, strokeWidth)
    for (i in 0 until 4) {
        val cx = size.width * (0.3f + i * 0.15f)
        val cy = size.height * (0.7f + i * 0.1f)
        drawLine(color = Color.White, start = Offset(cx - 3, cy), end = Offset(cx + 3, cy), strokeWidth = 1f)
        drawLine(color = Color.White, start = Offset(cx, cy - 3), end = Offset(cx, cy + 3), strokeWidth = 1f)
    }
}

private fun DrawScope.drawSnow(color: Color, strokeWidth: Float) {
    drawCloudy(WeatherColors.snowCloud, strokeWidth)
    for (i in 0 until 8) {
        val x = size.width * (0.25f + (i * 0.08f))
        val y = size.height * (0.6f + (i % 2) * 0.15f)
        drawCircle(color = Color.White, radius = 3f, center = Offset(x, y))
    }
}

private fun DrawScope.drawSnowGrains(color: Color, strokeWidth: Float) {
    drawCloudy(WeatherColors.snowGrainsCloud, strokeWidth)
    for (i in 0 until 12) {
        val x = size.width * (0.2f + (i * 0.06f))
        val y = size.height * (0.6f + (i % 3) * 0.12f)
        drawCircle(color = WeatherColors.snowGrains, radius = 1.5f, center = Offset(x, y))
    }
}

private fun DrawScope.drawShowers(color: Color, strokeWidth: Float) {
    drawCloudy(WeatherColors.showersCloud, strokeWidth)
    for (i in 0 until 8) {
        val x = size.width * (0.2f + i * 0.09f)
        val startY = size.height * 0.55f
        val endY = size.height * (0.8f + (i % 2) * 0.1f)
        drawLine(color = WeatherColors.showersRain, start = Offset(x, startY), end = Offset(x + 2, endY), strokeWidth = strokeWidth * 1.8f)
    }
}

private fun DrawScope.drawSnowfall(color: Color, strokeWidth: Float) {
    drawSnow(color, strokeWidth)
    for (i in 0 until 6) {
        val x = size.width * (0.15f + i * 0.12f)
        val y = size.height * (0.75f + (i % 2) * 0.1f)
        drawCircle(color = Color.White, radius = 4f, center = Offset(x, y))
    }
}

private fun DrawScope.drawThunderstorm(color: Color, strokeWidth: Float) {
    drawCloudy(WeatherColors.thunderstorm, strokeWidth * 1.2f)
    val path = Path().apply {
        moveTo(size.width * 0.5f, size.height * 0.5f)
        lineTo(size.width * 0.35f, size.height * 0.75f)
        lineTo(size.width * 0.45f, size.height * 0.75f)
        lineTo(size.width * 0.35f, size.height * 0.95f)
        lineTo(size.width * 0.6f, size.height * 0.55f)
        lineTo(size.width * 0.5f, size.height * 0.55f)
        close()
    }
    drawPath(path = path, color = WeatherColors.lightning)
}

private fun DrawScope.drawUnknown(color: Color, strokeWidth: Float) {
    val cx = size.width / 2
    val cy = size.height / 2
    drawCircle(color = color, radius = size.width * 0.4f, center = Offset(cx, cy), style = Stroke(width = strokeWidth))
    drawLine(color = color, start = Offset(cx - 5, cy - 8), end = Offset(cx - 5, cy - 2), strokeWidth = 3f)
    drawCircle(color = color, radius = 2f, center = Offset(cx - 5, cy + 5))
}

fun getWeatherColor(weatherCode: Int): Color {
    return when (weatherCode) {
        0 -> WeatherColors.sunny
        1 -> WeatherColors.partlyCloudy
        2, 3 -> WeatherColors.cloudy
        45, 48 -> WeatherColors.foggy
        51, 53, 55, 56, 57 -> WeatherColors.drizzle
        61, 63, 65, 66, 67 -> WeatherColors.rain
        71, 73, 75, 77 -> WeatherColors.snow
        80, 81, 82 -> WeatherColors.showers
        85, 86 -> WeatherColors.snowfall
        95, 96, 99 -> WeatherColors.thunderstorm
        else -> WeatherColors.unknown
    }
}

fun getWeatherGradientColors(weatherCode: Int): Pair<Color, Color> {
    return when (weatherCode) {
        0 -> GradientColors.sunny
        1 -> GradientColors.partlyCloudy
        2, 3 -> GradientColors.cloudy
        45, 48 -> GradientColors.foggy
        51, 53, 55, 56, 57 -> GradientColors.drizzle
        61, 63, 65, 66, 67 -> GradientColors.rain
        71, 73, 75, 77 -> GradientColors.snow
        80, 81, 82 -> GradientColors.showers
        85, 86 -> GradientColors.snowfall
        95, 96, 99 -> GradientColors.thunderstorm
        else -> GradientColors.default
    }
}

@Composable
fun ErrorIcon(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.error,
    strokeWidth: Float = 2f
) {
    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = size.width * 0.35f
        drawCircle(color = tint, radius = radius, center = Offset(centerX, centerY), style = Stroke(width = strokeWidth * 2f))
        val lineHeight = radius * 0.8f
        val dotRadius = strokeWidth * 1.5f
        drawLine(color = tint, start = Offset(centerX, centerY - lineHeight * 0.6f), end = Offset(centerX, centerY - lineHeight * 0.1f), strokeWidth = strokeWidth * 2f)
        drawCircle(color = tint, radius = dotRadius, center = Offset(centerX, centerY + lineHeight * 0.3f))
    }
}

@Composable
fun MapIcon(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val path = Path().apply {
            moveTo(width * 0.15f, height * 0.2f)
            lineTo(width * 0.45f, height * 0.1f)
            lineTo(width * 0.85f, height * 0.2f)
            lineTo(width * 0.85f, height * 0.8f)
            lineTo(width * 0.55f, height * 0.9f)
            lineTo(width * 0.15f, height * 0.8f)
            close()
        }
        drawPath(path = path, color = tint, style = Stroke(width = 2.5f))
        drawLine(color = tint, start = Offset(width * 0.5f, height * 0.15f), end = Offset(width * 0.5f, height * 0.85f), strokeWidth = 1.5f)
        drawCircle(color = WeatherColors.mapDot, radius = width * 0.06f, center = Offset(width * 0.55f, height * 0.5f))
        drawCircle(color = WeatherColors.mapDot.copy(alpha = 0.3f), radius = width * 0.1f, center = Offset(width * 0.55f, height * 0.5f))
    }
}