package com.example.kmpapp.design

import androidx.compose.ui.graphics.Color

data class WeatherColors(
    /**
     * Color Tokens - Brand
     */
    val navy: Color = Color(0xFF1A2B4A),
    val teal : Color = Color(0xFF1B7C8A),
    val tealLite : Color = Color(0xFFE6F4F6),
    val tealMid : Color = Color(0xFFD0EDF1),
    val orange : Color = Color(0xFFE8702A),
    val orangeElt : Color = Color(0xFFFDF0E8),
    /**
     * Color Tokens - Semantic
     */
    val redLt : Color = Color(0xFFFFF0F0),
    val redBorder : Color = Color(0xFFFFB3B3),
    val warning : Color = Color(0xFFF5A623),
    val warnBg : Color = Color(0xFFFFF3E6),
    val warnBorder : Color = Color(0xFFFFCFA0),
    val success : Color = Color(0xFF2D9E6A),
    val successBg : Color = Color(0xFFE8F8EF),
    val rainBlue : Color = Color(0xFF4A9EED),
    val rainBg : Color = Color(0xFFEBF5FF),
    /**
     * Color Tokens - Neutral
     */
    val surface : Color = Color(0xFFF7F8FA),
    val surface2 : Color = Color(0xFFEADF2),
    val border : Color = Color(0xFFC8CDD8),
    val textMain : Color = Color(0xFF1C2333),
    val tertiary : Color = Color(0xFF3D4552),
    val secondary : Color = Color(0xFF8A9293),

    /**
     * V2 (in use)
     */
    val white : Color = Color(0xFFFFFFFF),
    val lightBlue : Color = Color(0xFFADD8E6),
    val lightGrey : Color = Color(0xFF808080),
    val steelBlue : Color = Color(0xFF4682B4),
    val slateBlue : Color = Color(0xFFB0C4DE),
    val alertRed : Color = Color(0xFFD63E3E)
)