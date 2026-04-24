package com.example.weatherforecast.ui.components

import android.graphics.Paint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.copy
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weatherforecast.R
import com.example.weatherforecast.domain.model.HourlyForecast
import java.time.LocalTime

@Composable
fun TemperatureChart(
    hourlyData: List<HourlyForecast>,
    modifier: Modifier = Modifier
) {
    if (hourlyData.isEmpty()) return

    val maxTemp = hourlyData.maxOf { it.temperature }
    val minTemp = hourlyData.minOf { it.temperature }
    val tempRange = (maxTemp - minTemp).coerceAtLeast(1.0)
    val currentIndex = findCurrentHourIndex(hourlyData)

    var animationProgress by remember { mutableStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = animationProgress,
        animationSpec = tween(durationMillis = 1500),
        label = "chart_animation"
    )

    LaunchedEffect(hourlyData) {
        animationProgress = 1f
    }

    val pointSpacing = 48f
    val chartWidth = pointSpacing * hourlyData.size + 80f
    val nowLabel = stringResource(R.string.now_label)

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.temp_format, maxTemp),
                style = MaterialTheme.typography.bodySmall,
                color = ChartColors.lineHot,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.chart_title),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.temp_format, minTemp),
                style = MaterialTheme.typography.bodySmall,
                color = ChartColors.lineCold,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            Canvas(
                modifier = Modifier
                    .width(chartWidth.dp)
                    .height(dimensionResource(R.dimen.chart_height))
                    .padding(horizontal = dimensionResource(R.dimen.padding_default))
            ) {
                val width = size.width
                val height = size.height
                val paddingLeft = 40f
                val paddingRight = 40f
                val paddingTop = 30f
                val paddingBottom = 30f

                val gridSteps = 4
                for (i in 0..gridSteps) {
                    val y = paddingTop + (height - paddingTop - paddingBottom) * i / gridSteps
                    val temp = maxTemp - (tempRange * i / gridSteps)

                    drawLine(
                        color = ChartColors.gridLine,
                        start = Offset(paddingLeft, y),
                        end = Offset(width - paddingRight, y),
                        strokeWidth = 1f
                    )

                    drawContext.canvas.nativeCanvas.drawText(
                        "${temp.toInt()}°",
                        8f,
                        y + 5f,
                        Paint().apply {
                            color = android.graphics.Color.GRAY
                            textSize = 24f
                            textAlign = Paint.Align.LEFT
                            isAntiAlias = true
                        }
                    )
                }

                val points = mutableListOf<Pair<Offset, Int>>()
                val step = (width - paddingLeft - paddingRight) / (hourlyData.size - 1).coerceAtLeast(1)

                hourlyData.forEachIndexed { index, hour ->
                    val x = paddingLeft + step * index
                    val normalizedTemp = ((hour.temperature - minTemp) / tempRange).toFloat()
                    val y = paddingTop + (height - paddingTop - paddingBottom) * (1 - normalizedTemp)
                    points.add(Pair(Offset(x, y), index))
                }

                if (points.size >= 2) {
                    val gradientPath = Path().apply {
                        moveTo(points.first().first.x, height - paddingBottom)
                        points.forEach { point ->
                            lineTo(point.first.x, point.first.y)
                        }
                        lineTo(points.last().first.x, height - paddingBottom)
                        close()
                    }

                    drawPath(
                        path = gradientPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ChartColors.gradientHot,
                                ChartColors.gradientCold
                            ),
                            startY = paddingTop,
                            endY = height - paddingBottom
                        )
                    )
                }

                if (points.size >= 2) {
                    val animatedEndIndex = (points.size * animatedProgress).toInt()
                        .coerceAtMost(points.size - 1)

                    for (i in 0 until animatedEndIndex) {
                        drawLine(
                            color = ChartColors.lineHot,
                            start = points[i].first,
                            end = points[i + 1].first,
                            strokeWidth = 3f * animatedProgress
                        )
                    }

                    points.forEachIndexed { index, (point, _) ->
                        val isCurrentHour = index == currentIndex
                        val showLabel = index % 3 == 0 || index == 0 || index == hourlyData.lastIndex
                        val pointAlpha = if (index <= (points.size * animatedProgress).toInt()) 1f else 0f

                        if (pointAlpha > 0f) {
                            // Точка на графике
                            if (isCurrentHour) {
                                drawCircle(
                                    color = ChartColors.lineHot.copy(alpha = 0.2f),
                                    radius = 14f,
                                    center = point
                                )
                                drawCircle(
                                    color = ChartColors.lineHot.copy(alpha = 0.4f),
                                    radius = 10f,
                                    center = point
                                )
                                drawCircle(
                                    color = ChartColors.pointCurrent,
                                    radius = 6f,
                                    center = point
                                )
                                drawCircle(
                                    color = ChartColors.lineHot,
                                    radius = 4f,
                                    center = point
                                )
                            } else {
                                drawCircle(
                                    color = ChartColors.pointNormal,
                                    radius = 5f,
                                    center = point,
                                    alpha = pointAlpha
                                )
                                drawCircle(
                                    color = ChartColors.pointCurrent,
                                    radius = 2.5f,
                                    center = point,
                                    alpha = pointAlpha
                                )
                            }

                            if (showLabel) {
                                val hourText = formatHourLabel(
                                    timeString = hourlyData[index].time,
                                    isFirst = index == 0,
                                    isLast = index == hourlyData.lastIndex,
                                    nowLabel = nowLabel
                                )

                                drawLine(
                                    color = ChartColors.gridLine,
                                    start = Offset(point.x, height - paddingBottom),
                                    end = Offset(point.x, height - paddingBottom + 8f),
                                    strokeWidth = 1f
                                )

                                drawContext.canvas.nativeCanvas.drawText(
                                    hourText,
                                    point.x,
                                    height - paddingBottom + 24f,
                                    Paint().apply {
                                        color = if (isCurrentHour) {
                                            ChartColors.textCurrent.toArgb()
                                        } else {
                                            ChartColors.textNormal.toArgb()
                                        }
                                        textSize = if (isCurrentHour) 28f else 24f
                                        textAlign = Paint.Align.CENTER
                                        isAntiAlias = true
                                        isFakeBoldText = isCurrentHour
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_small)))
    }
}

@Composable
fun DayStatistics(
    hourlyData: List<HourlyForecast>,
    modifier: Modifier = Modifier
) {
    if (hourlyData.isEmpty()) return

    val maxTemp = hourlyData.maxOf { it.temperature }
    val minTemp = hourlyData.minOf { it.temperature }
    val avgTemp = hourlyData.map { it.temperature }.average()
    val maxWind = hourlyData.maxOf { it.windSpeed }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimensionResource(R.dimen.padding_default)),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatItem(
            label = stringResource(R.string.stat_max),
            value = stringResource(R.string.temp_format, maxTemp),
            color = StatColors.max
        )
        StatItem(
            label = stringResource(R.string.stat_min),
            value = stringResource(R.string.temp_format, minTemp),
            color = StatColors.min
        )
        StatItem(
            label = stringResource(R.string.stat_avg),
            value = stringResource(R.string.temp_format, avgTemp),
            color = StatColors.avg
        )
        StatItem(
            label = stringResource(R.string.stat_wind),
            value = "${maxWind.toInt()} ${stringResource(R.string.mps_unit)}",
            color = StatColors.wind
        )
    }
}

@Composable
fun StatItem(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

private fun findCurrentHourIndex(hourlyData: List<HourlyForecast>): Int {
    val currentHour = LocalTime.now().hour
    return hourlyData.indexOfFirst { hour ->
        try {
            hour.time.substring(11, 13).toInt() == currentHour
        } catch (e: Exception) {
            false
        }
    }.coerceAtLeast(0)
}

private fun formatHourLabel(
    timeString: String,
    isFirst: Boolean,
    isLast: Boolean,
    nowLabel: String
): String {
    return try {
        val hour = timeString.substring(11, 13).toInt()
        when {
            isFirst -> nowLabel
            else -> "${hour}:00"
        }
    } catch (e: Exception) {
        ""
    }
}