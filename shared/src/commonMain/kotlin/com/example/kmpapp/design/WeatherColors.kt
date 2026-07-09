package com.example.kmpapp.design

import androidx.compose.ui.graphics.Color

data class WeatherColors(
    /**
     * Color Tokens - Brand
     */
    val orange : Color = Color(0xFFE8702A),
    val orangeUnselected : Color = Color(0xAFE8702A),
    val yellow : Color = Color(0xFFF5A623),
    val yellowUnselected : Color = Color(0xAFF5A623),
    val green : Color = Color(0xFF2D9E6A),
    val greenUnselected : Color = Color(0xAF2D9E6A),
    val red : Color = Color(0xFFD63E3E),
    val redUnselected : Color = Color(0xAFD63E3E),

    /**
     * V2 (in use)
     */
    val white : Color = Color(0xFFFFFFFF),
    val lightBlue : Color = Color(0xFFADD8E6),
    val lightGrey : Color = Color(0xFF808080),
    val steelBlue : Color = Color(0xFF4682B4),
    val slateBlue : Color = Color(0xFFB0C4DE),
)