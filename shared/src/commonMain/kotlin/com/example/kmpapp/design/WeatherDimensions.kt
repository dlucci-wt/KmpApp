package com.example.kmpapp.design

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class WeatherDimensions(
    /**
     * Spacing for padding, margin, gaps
     */
    val spacing1 : Dp = 4.dp,
    val spacingPoint5 : Dp= 5.dp,
    val spacing2 : Dp = 8.dp,
    val spacing3 : Dp = 12.dp,
    val spacing4 : Dp = 16.dp,
    val spacing5 : Dp = 20.dp,
    val spacing6 : Dp = 24.dp,
    val spacing8 : Dp = 32.dp,
    val spacing10 : Dp = 40.dp,
    val spacing12 : Dp = 48.dp,
    val spacing16 : Dp = 64.dp,
    /**
     * Border Radius
     */
    val none : Dp = 0.dp,
    val xsm : Dp = 2.dp,
    val sm : Dp = 4.dp,
    val md : Dp = 8.dp,
    val lg : Dp = 12.dp,
    val xl : Dp = 16.dp,
    val xxl : Dp = 24.dp,
    val full : Dp = 9999.dp,
    /**
     * Sizing
     */
    val buttonHeight : Dp = 40.dp,
    val chipHeight : Dp = 32.dp,
    val iconSm : Dp = 20.dp,
    val iconMd : Dp = 24.dp,
    val iconLg : Dp = 32.dp,
    val hourCardWidth : Dp = 62.dp,
    val hourCardHeight : Dp = 96.dp,
    val statCardHeight : Dp = 162.dp,
    val statCardWidth : Dp = 80.dp,
    val pageMargin : Dp = 16.dp
)

