package com.example.kmpapp.base

import androidx.compose.ui.graphics.Color
import com.example.kmpapp.design.WeatherColors
import com.example.kmpapp.models.WeatherDaily
import com.example.kmpapp.models.WeatherHourly
import com.example.kmpapp.models.WeatherForecastModel
import kmpapp.shared.generated.resources.Res
import kmpapp.shared.generated.resources.clear_day
import kmpapp.shared.generated.resources.clear_night
import kmpapp.shared.generated.resources.drizzle
import kmpapp.shared.generated.resources.fog
import kmpapp.shared.generated.resources.overcast
import kmpapp.shared.generated.resources.partly_cloudy_day
import kmpapp.shared.generated.resources.partly_cloudy_night
import kmpapp.shared.generated.resources.rain
import kmpapp.shared.generated.resources.sleet
import kmpapp.shared.generated.resources.snow
import kmpapp.shared.generated.resources.takei
import kmpapp.shared.generated.resources.thunderstorms
import kmpapp.shared.generated.resources.thunderstorms_snow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToInt

fun Int.tempToF() = (this * 9 / 5) + 32

fun Int.tempToC() = (this * 1.8) - 32

fun Int.mmToIn() = (this * 25.4).roundToInt()

fun Int.inToMM() = (this/25.4).roundToInt()

fun Double.kphToMph() = this * 0.6213711922

fun Int.toCardinalDirection(): String {
    val directions = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    val index = ((this + 22.5) / 45).toInt() % 8
    return directions[index]
}

fun Int.weatherCodeString() = when (this) {
    0 -> "Clear sky"
    1 -> "Mainly clear"
    2 -> "Partly cloudy"
    3 -> "Overcast"
    45 -> "Fog"
    48 -> "Depositing rime fog"
    51 -> "Light drizzle"
    53 -> "Moderate drizzle"
    55 -> "Dense drizzle"
    56 -> "Light freezing rain"
    57 -> "Dense freezing rain"
    61 -> "Slight rain"
    63 -> "Moderate rain"
    65 -> "Heavy rain"
    66 -> "Light freezing rain"
    67 -> "Heavy freezing rain"
    71 -> "Slight snow fall"
    73 -> "Moderate snow fall"
    75 -> "Heavy snowfall"
    77 -> "Snow grains"
    80 -> "Light rain showers"
    81 -> "Moderate rain showers"
    82 -> "Violent rain showers"
    85 -> "Slight snow showers"
    86 -> "Heavy snow showers"
    95 -> "Thunderstorm"
    96 -> "Thunderstorm with slight hail"
    99 -> "Thunderstorm with heavy hail"
    else -> "Unknown"
}

fun Int.weatherCodeIcon(isDay: Boolean) = when (this) {
    0 -> if (isDay) Res.drawable.clear_day else Res.drawable.clear_night
    1, 2 -> if (isDay) Res.drawable.partly_cloudy_day else Res.drawable.partly_cloudy_night
    3 -> Res.drawable.overcast
    45, 48 -> Res.drawable.fog
    51, 53, 55 -> Res.drawable.drizzle
    56, 57 -> Res.drawable.sleet
    61, 63, 65 -> Res.drawable.rain
    66, 67 -> Res.drawable.sleet
    71, 73, 75 -> Res.drawable.snow
    77 -> Res.drawable.snow
    80, 81, 82 -> Res.drawable.rain
    85, 86 -> Res.drawable.snow
    95 -> Res.drawable.thunderstorms
    96, 99 -> Res.drawable.thunderstorms_snow
    else -> Res.drawable.takei
}

fun Int.weatherCodeColor(colors: WeatherColors) = when(this) {
    0, 1, 2 -> colors.lightBlue
    3, 45, 48 -> colors.lightGrey
    51, 53, 55, 56, 57, 66, 67, 80, 81, 82 -> colors.steelBlue
    71, 73, 77, 85, 86 -> colors.slateBlue
    95, 96, 99 -> colors.red
    else -> colors.yellow
}

enum class WeatherEnum(name : String) {
  LOW("Low"),
  MODERATE("Moderate"),
  HIGH("High"),
  EXTREME("Ext")
}

fun Int.parseColor(colors: WeatherColors) : Map<String, Color> {
    var weather = mutableMapOf(WeatherEnum.LOW.name to colors.greenUnselected, WeatherEnum.MODERATE.name to colors.yellowUnselected,
        WeatherEnum.HIGH.name to colors.orangeUnselected, WeatherEnum.EXTREME.name to colors.redUnselected)
    when (this) {
        0, 1, 2 -> weather[WeatherEnum.LOW.name] = colors.green
        3, 4, 5 -> weather[WeatherEnum.MODERATE.name] = colors.yellow
        6, 7 -> weather[WeatherEnum.HIGH.name] = colors.orange
        else -> weather[WeatherEnum.EXTREME.name] = colors.red
    }

    return weather
}


fun LocalDateTime.parseReadable(): String {
    val amPm = if (hour < 12) "am" else "pm"
    return "$time$amPm"
}

fun WeatherHourly.combine(sunrise : String, sunset : String) =
     this.weatherCode.indices.map { time ->
         val dateTime = LocalDateTime.parse(this.time[time]).toInstant(TimeZone.UTC).toLocalDateTime(TimeZone.currentSystemDefault()).time.toString()
         val sunriseTime = LocalDateTime.parse(sunrise).toInstant(TimeZone.UTC).toLocalDateTime(TimeZone.currentSystemDefault()).time
         val sunsetTime = LocalDateTime.parse(sunset).toInstant(TimeZone.UTC).toLocalDateTime(TimeZone.currentSystemDefault()).time
         val currentTime = LocalDateTime.parse(this.time[time]).toInstant(TimeZone.UTC).toLocalDateTime(TimeZone.currentSystemDefault()).time

         val isDay = currentTime in sunriseTime..sunsetTime
        WeatherForecastModel(
            dateTime = dateTime,
            temperature = this.temperature[time].roundToInt().tempToF(),
            weatherCode =  this.weatherCode[time],
            precipitationProbability = this.precipitationProbability[time],
            isDay = isDay
        )
    }


fun WeatherDaily.combine() =
     this.weatherCode.indices.map { date->
        val dateData = LocalDate.parse(this.weatherDates[date])
        val dateTime = dateData.dateReadable()
        val dateName = dateData.dayOfWeek.name.substring(0, 3).lowercase().replaceFirstChar { it.uppercase() }
        val precipitation = if(this.precipitationProbability[date] > 0) this.precipitationProbability[date] else -1
        WeatherForecastModel(
            dateTime = dateTime,
            dayString = dateName,
            weatherCode = this.weatherCode[date],
            lowTemperature = this.lowTempEachDay[date].roundToInt().tempToF(),
            highTemperature = this.highTempEachDay[date].roundToInt().tempToF(),
            precipitationProbability = precipitation
        )
    }

fun LocalDate.dateReadable() = "${month.number.toString().padStart(2, '0')}/${day.toString().padStart(2, '0')}"
