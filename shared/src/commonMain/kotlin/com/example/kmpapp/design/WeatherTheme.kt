package com.example.kmpapp.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import kmpapp.shared.generated.resources.Inter
import kmpapp.shared.generated.resources.Res
import org.jetbrains.compose.resources.Font


val LocalWeatherColors = compositionLocalOf { WeatherColors() }
val LocalWeatherTypography = compositionLocalOf { WeatherTypography() }

val LocalWeatherDimensions = compositionLocalOf { WeatherDimensions() }

@Composable
fun WeatherTheme(
    isDarkMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val inter = FontFamily(Font(Res.font.Inter, FontWeight.Normal))

    val colors = WeatherColors() //dark theme will eventually go here.  Need to get light mode working first

    val dimens = WeatherDimensions()

    CompositionLocalProvider(
        LocalWeatherColors provides colors,
        LocalWeatherTypography provides buildWeatherTypography(inter),
        LocalWeatherDimensions provides dimens
    ) {
        MaterialTheme(content = content)
    }

}