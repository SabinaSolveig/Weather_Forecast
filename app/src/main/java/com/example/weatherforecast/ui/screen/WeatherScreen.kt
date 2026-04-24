package com.example.weatherforecast.ui.screen

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherforecast.R
import com.example.weatherforecast.domain.model.CityWeather
import com.example.weatherforecast.domain.model.DayForecast
import com.example.weatherforecast.ui.components.*
import com.example.weatherforecast.ui.viewmodel.WeatherViewModel
import com.example.weatherforecast.ui.viewmodel.WeatherUiState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel = viewModel(
        factory = WeatherViewModel.Factory(
            LocalContext.current.applicationContext as Application
        )
    ),
    onDayClick: (cityName: String, date: String, maxTemp: Double, minTemp: Double, weatherCode: Int, weatherDescription: String) -> Unit = { _, _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var cityName by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedDay by remember { mutableStateOf<DayForecast?>(null) }
    val savedCities by viewModel.savedCities.collectAsState()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp
    val isTablet = configuration.screenWidthDp >= 600

    val handleDayClick: (DayForecast) -> Unit = { day ->
        val cityWeather = (uiState as? WeatherUiState.Success)?.cityWeather
        if (cityWeather != null) {
            onDayClick(
                cityWeather.cityName,
                day.date,
                day.maxTemp,
                day.minTemp,
                day.weatherCode,
                day.weatherDescription
            )
        }
    }

    if (isLandscape || isTablet) {
        LandscapeLayout(
            uiState = uiState, savedCities = savedCities, cityName = cityName,
            selectedDay = selectedDay,
            onCityNameChange = { cityName = it },
            onSearch = { viewModel.fetchWeather(cityName) },
            onDayClick = handleDayClick,
            onBack = { selectedDay = null },
            onLoadCity = { viewModel.loadSavedCity(it) },
            onRemoveCity = { viewModel.removeCity(it) }
        )
    } else {
        PortraitLayout(
            uiState = uiState, savedCities = savedCities, cityName = cityName,
            selectedDay = selectedDay,
            onCityNameChange = { cityName = it },
            onSearch = { viewModel.fetchWeather(cityName) },
            onDayClick = handleDayClick,
            onBack = { selectedDay = null },
            onLoadCity = { viewModel.loadSavedCity(it) },
            onRemoveCity = { viewModel.removeCity(it) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortraitLayout(
    uiState: WeatherUiState, savedCities: List<String>, cityName: String,
    selectedDay: DayForecast?,
    onCityNameChange: (String) -> Unit, onSearch: () -> Unit,
    onDayClick: (DayForecast) -> Unit, onBack: () -> Unit,
    onLoadCity: (String) -> Unit, onRemoveCity: (String) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_default))
        ) {
            SavedCitiesSection(savedCities, onLoadCity, onRemoveCity)
            SearchBar(cityName, onCityNameChange, onSearch)
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_default)))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (uiState) {
                    is WeatherUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedLoadingView()
                        }
                    }
                    is WeatherUiState.Error -> ErrorView(uiState.message)
                    is WeatherUiState.Success -> WeatherListContent(
                        uiState.cityWeather,
                        onDayClick,
                        showHeader = true
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandscapeLayout(
    uiState: WeatherUiState, savedCities: List<String>, cityName: String,
    selectedDay: DayForecast?,
    onCityNameChange: (String) -> Unit, onSearch: () -> Unit,
    onDayClick: (DayForecast) -> Unit, onBack: () -> Unit,
    onLoadCity: (String) -> Unit, onRemoveCity: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_medium))
        ) {
            Surface(
                modifier = Modifier
                    .width(dimensionResource(R.dimen.landscape_left_panel))
                    .fillMaxHeight(),
                shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.card_padding))
                ) {
                    SavedCitiesSection(savedCities, onLoadCity, onRemoveCity)
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                    SearchBar(cityName, onCityNameChange, onSearch)
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
                    when (uiState) {
                        is WeatherUiState.Loading -> AnimatedLoadingView()
                        is WeatherUiState.Error -> Text(stringResource(R.string.error_message, uiState.message), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(dimensionResource(R.dimen.padding_default)))
                        is WeatherUiState.Success -> WeatherListContent(uiState.cityWeather, onDayClick, showHeader = false, selectedDay = selectedDay)
                    }
                }
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_medium)))
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        WeatherIcon(weatherCode = 0, modifier = Modifier.size(dimensionResource(R.dimen.weather_icon_size)), tint = WeatherColors.partlyCloudy)
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_default)))
                        Text(stringResource(R.string.select_day_hint), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}


@Composable
fun SavedCitiesSection(savedCities: List<String>, onLoadCity: (String) -> Unit, onRemoveCity: (String) -> Unit) {
    if (savedCities.isNotEmpty()) {
        Text(
            stringResource(R.string.saved_cities),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_medium))
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            savedCities.forEach { city -> SavedCityChip(city, onLoadCity, onRemoveCity) }
        }
    }
}

@Composable
fun SearchBar(cityName: String, onCityNameChange: (String) -> Unit, onSearch: () -> Unit, compact: Boolean = false) {
    OutlinedTextField(
        value = cityName, onValueChange = onCityNameChange,
        placeholder = { Text(stringResource(R.string.city_hint)) },
        modifier = Modifier.fillMaxWidth(), singleLine = true,
        trailingIcon = {
            IconButton(onClick = onSearch, enabled = cityName.isNotBlank()) {
                Icon(Icons.Default.Search, contentDescription = null)
            }
        }
    )
}

@Composable
fun WeatherListContent(cityWeather: CityWeather, onDayClick: (DayForecast) -> Unit, showHeader: Boolean = true, selectedDay: DayForecast? = null) {
    LazyColumn {
        if (showHeader) item { WeatherHeader(cityWeather) }
        items(cityWeather.days) { day ->
            val index = cityWeather.days.indexOf(day)
            AnimatedListItem(visible = true, delay = index * 100) {
                DayCard(day = day, onClick = { onDayClick(day) }, isSelected = day == selectedDay)
            }
        }
    }
}

@Composable
fun WeatherHeader(cityWeather: CityWeather) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = dimensionResource(R.dimen.padding_default)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.header_corner_radius)),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        val colors = if (cityWeather.days.isNotEmpty()) getWeatherGradientColors(cityWeather.days.first().weatherCode) else GradientColors.defaultHeader
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.header_height))
                .clip(RoundedCornerShape(dimensionResource(R.dimen.header_corner_radius)))
                .background(Brush.verticalGradient(listOf(colors.first, colors.second)))
        ) {
            Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))) {
                Text(cityWeather.cityName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                if (!cityWeather.country.isNullOrBlank()) Text(cityWeather.country, style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.9f))
            }
        }
    }
}

@Composable
fun DayCard(day: DayForecast, onClick: () -> Unit, isSelected: Boolean = false) {
    val iconColor = getWeatherColor(day.weatherCode)
    val density = LocalDensity.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.card_spacing))
            .clickable { onClick() },
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation_selected)),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.card_padding)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.day_icon_size))
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                WeatherIcon(weatherCode = day.weatherCode, modifier = Modifier.size(dimensionResource(R.dimen.day_weather_icon)), tint = iconColor)
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.card_padding)))
            Column(modifier = Modifier.weight(1f)) {
                Text(formatDate(day.date), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(day.weatherDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.temp_format, day.maxTemp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = with(density) { dimensionResource(R.dimen.text_size_subtitle).toSp() }
                )
                Text(
                    text = stringResource(R.string.temp_format, day.minTemp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = with(density) { dimensionResource(R.dimen.text_size_body).toSp() }
                )
            }
        }
    }
}

@Composable
fun SavedCityChip(cityName: String, onClick: (String) -> Unit, onRemove: (String) -> Unit) {
    val density = LocalDensity.current

    InputChip(
        selected = false, onClick = { onClick(cityName) },
        label = { Text(cityName, fontSize = with(density) { dimensionResource(R.dimen.text_size_body).toSp() }, maxLines = 1) },
        trailingIcon = {
            IconButton(onClick = { onRemove(cityName) }, modifier = Modifier.size(dimensionResource(R.dimen.chip_icon_size))) {
                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.chip_close_icon)))
            }
        },
        shape = RoundedCornerShape(dimensionResource(R.dimen.chip_corner_radius)),
        colors = InputChipDefaults.inputChipColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    )
}

@Composable
fun ErrorView(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier
                .padding(dimensionResource(R.dimen.padding_large))
                .animateContentSize(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.error_card_corner_radius)),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.error_card_elevation)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ErrorIcon(Modifier.size(dimensionResource(R.dimen.error_icon_size)), MaterialTheme.colorScheme.error, dimensionResource(R.dimen.error_icon_stroke).value)
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_default)))
                Text(stringResource(R.string.error_message, message), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

private fun formatDate(dateString: String): String {
    return try {
        val date = java.time.LocalDate.parse(dateString)
        val formatter = java.time.format.DateTimeFormatter.ofPattern("d MMM")
        date.format(formatter)
    } catch (e: Exception) { dateString }
}