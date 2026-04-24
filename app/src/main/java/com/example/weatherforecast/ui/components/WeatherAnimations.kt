package com.example.weatherforecast.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.weatherforecast.R

@Composable
fun AnimatedLoadingView() {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.padding_large_80))
                .rotate(rotation)
                .scale(scale)
        ) {
            WeatherIcon(
                weatherCode = 0,
                modifier = Modifier.size(dimensionResource(R.dimen.padding_large_80)),
                tint = MaterialTheme.colorScheme.primary,
                strokeWidth = 3f
            )
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_large)))
        Text(
            text = stringResource(R.string.loading),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alpha(alpha)
        )
    }
}

@Composable
fun AnimatedListItem(
    visible: Boolean = true,
    delay: Int = 0,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = tween(
                durationMillis = 500,
                delayMillis = delay,
                easing = EaseOutCubic
            )
        ) + fadeIn(
            animationSpec = tween(
                durationMillis = 500,
                delayMillis = delay
            )
        ) + scaleIn(
            initialScale = 0.8f,
            animationSpec = tween(
                durationMillis = 500,
                delayMillis = delay,
                easing = EaseOutCubic
            )
        ),
        exit = fadeOut() + shrinkVertically()
    ) {
        content()
    }
}

@Composable
fun PulsatingTemperature(
    temperature: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Text(
        text = temperature,
        modifier = modifier.scale(scale),
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun AnimatedTemperature(
    temperature: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium
) {
    val animatedTemp by animateFloatAsState(
        targetValue = temperature.toFloat(),
        animationSpec = tween(
            durationMillis = 1000,
            easing = EaseOutCubic
        ),
        label = "temp_animation"
    )

    Text(
        text = "${String.format("%.0f", animatedTemp)}°",
        modifier = modifier,
        style = style,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun AnimatedGradientBackground(
    weatherCode: Int,
    content: @Composable () -> Unit
) {
    val gradientColors = getWeatherGradientColors(weatherCode)

    val infiniteTransition = rememberInfiniteTransition(label = "gradient")

    val animationProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradient_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        gradientColors.first,
                        gradientColors.second,
                        gradientColors.first
                    ),
                    startX = 0f,
                    endX = animationProgress * 1000f
                )
            )
    ) {
        content()
    }
}

@Composable
fun RainEffect(modifier: Modifier = Modifier) {
    val raindrops = remember { List(20) { Raindrop() } }

    Canvas(modifier = modifier) {
        raindrops.forEach { drop ->
            drawCircle(
                color = Color.White.copy(alpha = drop.alpha),
                radius = drop.size,
                center = Offset(drop.x, drop.y)
            )
        }
    }
}

private class Raindrop {
    var x: Float = Math.random().toFloat() * 1000f
    var y: Float = Math.random().toFloat() * 1000f
    var speed: Float = 5f + Math.random().toFloat() * 10f
    var size: Float = 2f + Math.random().toFloat() * 3f
    var alpha: Float = 0.1f + Math.random().toFloat() * 0.3f
}

@Composable
fun SnowEffect(modifier: Modifier = Modifier) {
    val snowflakes = remember { List(30) { Snowflake() } }

    Canvas(modifier = modifier) {
        snowflakes.forEach { flake ->
            drawCircle(
                color = Color.White.copy(alpha = flake.alpha),
                radius = flake.size,
                center = Offset(flake.x, flake.y)
            )
        }
    }
}

private class Snowflake {
    var x: Float = Math.random().toFloat() * 1000f
    var y: Float = Math.random().toFloat() * 1000f
    var speed: Float = 1f + Math.random().toFloat() * 3f
    var size: Float = 3f + Math.random().toFloat() * 5f
    var alpha: Float = 0.5f + Math.random().toFloat() * 0.5f
}