package com.example.weatherforecast.ui.components

import androidx.compose.ui.graphics.Color

fun hexToColor(hex: Long): Color {
    return Color(
        red = ((hex shr 16) and 0xFF) / 255f,
        green = ((hex shr 8) and 0xFF) / 255f,
        blue = (hex and 0xFF) / 255f,
        alpha = ((hex shr 24) and 0xFF) / 255f
    )
}

object ChartColors {
    val lineHot = hexToColor(0xFFFF5252)
    val lineCold = hexToColor(0xFF448AFF)
    val gradientHot = hexToColor(0x4DFF5252)
    val gradientCold = hexToColor(0x0D448AFF)
    val pointCurrent = hexToColor(0xFFFFFFFF)
    val pointNormal = hexToColor(0xFFFF5252)
    val gridLine = hexToColor(0x4D000000)
    val textCurrent = hexToColor(0xFFFF5252)
    val textNormal = hexToColor(0xFF888888)
}

object StatColors {
    val max = hexToColor(0xFFFF5252)
    val min = hexToColor(0xFF448AFF)
    val avg = hexToColor(0xFF66BB6A)
    val wind = hexToColor(0xFF78909C)
}

object DetailColors {
    val feelsLike = hexToColor(0xFFFF7043)
    val humidity = hexToColor(0xFF42A5F5)
    val wind = hexToColor(0xFF78909C)
    val pressure = hexToColor(0xFF66BB6A)
}