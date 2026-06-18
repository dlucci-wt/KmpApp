package com.example.kmpapp.design

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp



fun buildWeatherTypography(inter : FontFamily) = WeatherTypography(
    temperatureDisplay = TextStyle(
        fontFamily = inter,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-3.0).sp,
        fontSize = 72.sp
    ),
    appTitle = TextStyle(
        fontFamily = inter,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
        fontSize = 26.sp
    ),
    screenTitle = TextStyle(
        fontFamily = inter,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),
    conditionLabel = TextStyle(
        fontFamily = inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
    ),
    statLabel = TextStyle(
        fontFamily = inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 1.sp
    ),
    dayLabels = TextStyle(
        fontFamily = inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 9.sp,
        lineHeight = 1.2.sp
    )
)

data class WeatherTypography(
    val temperatureDisplay : TextStyle = TextStyle(),
    val appTitle : TextStyle = TextStyle(),
    val screenTitle : TextStyle = TextStyle(),
    val conditionLabel : TextStyle = TextStyle(),
    val statLabel : TextStyle = TextStyle(),
    val dayLabels : TextStyle = TextStyle()

)