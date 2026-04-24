package com.example.weatherforecast.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.weatherforecast.R
import com.example.weatherforecast.domain.model.DayForecast
import com.example.weatherforecast.domain.model.HourlyForecast
import com.example.weatherforecast.ui.components.*
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.material3.HorizontalDivider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(
    dayForecast: DayForecast,
    cityName: String,
    onBack: () -> Unit,
    showBackButton: Boolean = true
) {
    val gradientColors = getWeatherGradientColors(dayForecast.weatherCode)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(formatDate(dayForecast.date), fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.padding_default)),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.detail_card_corner_radius)),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = dimensionResource(R.dimen.detail_card_elevation)
                    )
                ) {
                    AnimatedGradientBackground(weatherCode = dayForecast.weatherCode) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.detail_header_height))
                                .clip(RoundedCornerShape(dimensionResource(R.dimen.detail_card_corner_radius)))
                        ) {
                            when {
                                dayForecast.weatherCode in 60..69 -> RainEffect()
                                dayForecast.weatherCode in 70..79 -> SnowEffect()
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(dimensionResource(R.dimen.padding_large)),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                WeatherIcon(
                                    weatherCode = dayForecast.weatherCode,
                                    modifier = Modifier.size(dimensionResource(R.dimen.detail_weather_icon)),
                                    tint = Color.White,
                                    strokeWidth = dimensionResource(R.dimen.icon_stroke).value
                                )
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                                Text(
                                    dayForecast.weatherDescription,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_default)))
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        PulsatingTemperature(
                                            temperature = stringResource(
                                                R.string.temp_format,
                                                dayForecast.maxTemp
                                            )
                                        )
                                        Text(
                                            stringResource(R.string.max_temp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_large)))
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            stringResource(R.string.temp_format, dayForecast.minTemp),
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                        Text(
                                            stringResource(R.string.min_temp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                                Text(
                                    cityName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }


            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(R.dimen.padding_default),
                            vertical = dimensionResource(R.dimen.padding_medium)
                        ),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.section_corner_radius)),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = dimensionResource(R.dimen.section_elevation)
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_default))) {
                        TemperatureChart(hourlyData = dayForecast.hourlyData)
                    }
                }
            }


            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(R.dimen.padding_default),
                            vertical = dimensionResource(R.dimen.padding_medium)
                        ),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.section_corner_radius)),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = dimensionResource(R.dimen.section_elevation)
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_default))) {
                        Text(
                            stringResource(R.string.day_statistics),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_medium))
                        )
                        DayStatistics(hourlyData = dayForecast.hourlyData)
                    }
                }
            }


            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = dimensionResource(R.dimen.padding_default),
                            end = dimensionResource(R.dimen.padding_default),
                            top = dimensionResource(R.dimen.padding_medium),
                            bottom = dimensionResource(R.dimen.padding_medium)
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.hourly_forecast),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        stringResource(R.string.hourly_count, dayForecast.hourlyData.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }


            if (dayForecast.hourlyData.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.padding_default)),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Text(
                            stringResource(R.string.no_hourly_data),
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                        )
                    }
                }
            } else {
                items(dayForecast.hourlyData) { hour ->
                    HourlyDetailCard(hour)
                }
            }
        }
    }
}

@Composable
fun HourlyDetailCard(hour: HourlyForecast) {
    val iconColor = getWeatherColor(hour.weatherCode)
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.padding_default),
                vertical = dimensionResource(R.dimen.padding_small)
            )
            .clickable { expanded = !expanded }
            .animateContentSize(
                animationSpec = tween(
                    durationMillis = 300,
                    easing = EaseInOutCubic
                )
            ),
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.hourly_card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (expanded) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.card_padding))) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        formatTime(hour.time),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium)))
                    Box(
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.hourly_icon_bg))
                            .clip(CircleShape)
                            .background(iconColor.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        WeatherIcon(
                            weatherCode = hour.weatherCode,
                            modifier = Modifier.size(dimensionResource(R.dimen.hourly_icon)),
                            tint = iconColor,
                            strokeWidth = dimensionResource(R.dimen.icon_stroke).value
                        )
                    }
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium)))
                    Text(
                        text = getShortWeatherDescription(hour.weatherCode),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    PulsatingTemperature(
                        temperature = stringResource(R.string.temp_format, hour.temperature)
                    )
                    if (expanded) Text(
                        stringResource(R.string.feels_like_label) + " ${hour.apparentTemperature.toInt()}°",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        WeatherDetailItem(
                            icon = {
                                ThermometerIcon(
                                    Modifier.size(dimensionResource(R.dimen.detail_icon_size)),
                                    DetailColors.feelsLike
                                )
                            },
                            label = stringResource(R.string.feels_like_label),
                            value = stringResource(R.string.temp_format, hour.apparentTemperature)
                        )
                        WeatherDetailItem(
                            icon = {
                                HumidityIcon(
                                    Modifier.size(dimensionResource(R.dimen.detail_icon_size)),
                                    DetailColors.humidity
                                )
                            },
                            label = stringResource(R.string.humidity_label),
                            value = "${hour.humidity}%"
                        )
                    }
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.detail_row_spacing)))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        WeatherDetailItem(
                            icon = {
                                WindIcon(
                                    Modifier.size(dimensionResource(R.dimen.detail_icon_size)),
                                    DetailColors.wind
                                )
                            },
                            label = stringResource(R.string.wind_label),
                            value = "${hour.windSpeed.toInt()} ${stringResource(R.string.mps_unit)}"
                        )
                        WeatherDetailItem(
                            icon = {
                                PressureIcon(
                                    Modifier.size(dimensionResource(R.dimen.detail_icon_size)),
                                    DetailColors.pressure
                                )
                            },
                            label = stringResource(R.string.pressure_label),
                            value = "${hour.pressure.toInt()} ${stringResource(R.string.hpa_unit)}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun getShortWeatherDescription(code: Int): String {
    return when (code) {
        0 -> stringResource(R.string.weather_short_clear)
        1 -> stringResource(R.string.weather_short_partly_cloudy)
        2 -> stringResource(R.string.weather_short_cloudy)
        3 -> stringResource(R.string.weather_short_overcast)
        45, 48 -> stringResource(R.string.weather_short_fog)
        51, 53, 55 -> stringResource(R.string.weather_short_drizzle)
        56, 57 -> stringResource(R.string.weather_short_freezing_drizzle)
        61 -> stringResource(R.string.weather_short_light_rain)
        63 -> stringResource(R.string.weather_short_rain)
        65 -> stringResource(R.string.weather_short_heavy_rain)
        66, 67 -> stringResource(R.string.weather_short_freezing_rain)
        71 -> stringResource(R.string.weather_short_light_snow)
        73 -> stringResource(R.string.weather_short_snow)
        75 -> stringResource(R.string.weather_short_heavy_snow)
        77 -> stringResource(R.string.weather_short_snow_grains)
        80, 81, 82 -> stringResource(R.string.weather_short_showers)
        95 -> stringResource(R.string.weather_short_thunderstorm)
        96, 99 -> stringResource(R.string.weather_short_thunderstorm_hail)
        else -> ""
    }
}

@Composable
fun WeatherDetailItem(
    icon: @Composable () -> Unit,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.detail_item_bg))
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) { icon() }
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_small)))
        Column {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun formatDate(dateString: String): String {
    return try {
        val date = java.time.LocalDate.parse(dateString)
        val formatter = java.time.format.DateTimeFormatter.ofPattern("d MMM")
        date.format(formatter)
    } catch (e: Exception) {
        dateString
    }
}

private fun formatTime(timeString: String): String {
    return try {
        timeString.substring(11, 16)
    } catch (e: Exception) {
        timeString
    }
}