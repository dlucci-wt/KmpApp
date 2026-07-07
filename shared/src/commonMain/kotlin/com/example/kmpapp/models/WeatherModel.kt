package com.example.kmpapp.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

//@Serializable
//data class WeatherModel(
//    val response : WeatherResponse
//)


/**
 * In our WeatherResponse, we have a different unit response for each category.
 * Time Fields:  iso8601 format
 * Weather Codes: wmo code (need to look up how to properly parse those)
 * Temperature: Celsius
 */

@Serializable
data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    @SerialName("current_units") val currentUnits: WeatherCurrentUnits,
    @SerialName("current") val currentWeather: WeatherCurrent,
    @SerialName("hourly_units") val hourlyUnits: WeatherHourlyUnits,
    @SerialName("hourly") val hourlyForecast: WeatherHourly,
    @SerialName("daily_units") val dailyUnits: WeatherDailyUnits,
    @SerialName("daily") val sevenDayForecast: WeatherDaily
)

@Serializable
data class WeatherCurrentUnits(
    @SerialName("temperature_2m") val temperatureUnit: String,
    @SerialName("apparent_temperature") val feelsLikeTemperatureUnit: String,
    @SerialName("precipitation") val precipitationUnit: String,
    @SerialName("is_day") val isDay: String,
    @SerialName("windspeed_10m") val windspeedUnits: String,
    @SerialName("winddirection_10m") val windDirection: String
)

@Serializable
data class WeatherCurrent(
    val time: String,
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("apparent_temperature") val feelsLike: Double,
    @SerialName("weather_code") val weatherCode: Int,
    val precipitation: Double,
    @SerialName("is_day") val isDay: Int,
    @SerialName("windspeed_10m") val windspeed: String,
    @SerialName("winddirection_10m") val windDirection: String
)

@Serializable
data class WeatherHourlyUnits(
    val time: String,
    @SerialName("temperature_2m") val temperatureUnit: String,
    @SerialName("weather_code") val weatherCode: String,
    @SerialName("precipitation_probability") val precipitationProbability: String,
    @SerialName("snowfall") val snowfallTotalUnits: String,
    @SerialName("uv_index") val uvIndex: String
)

@Serializable
data class WeatherHourly(
    val time: List<String>,
    @SerialName("temperature_2m") val temperature: List<Double>,
    @SerialName("weather_code") val weatherCode: List<Int>,
    @SerialName("precipitation_probability") val precipitationProbability: List<Int>,
    val snowfall: List<Double>,
    @SerialName("uv_index") val uvIndex: List<Double>
)

@Serializable
data class WeatherDailyUnits(
    val time: String,
    @SerialName("weather_code") val weatherCode: String,
    @SerialName("temperature_2m_max") val highTempUnits: String,
    @SerialName("temperature_2m_min") val lowTempUnits: String,
    @SerialName("sunrise") val sunriseTimeFormat: String,
    @SerialName("sunset") val sunsetTimeFormat: String,
    @SerialName("uv_index_max") val uvIndexFormat: String
)

@Serializable
data class WeatherDaily(
    @SerialName("time") val weatherDates: List<String>,
    @SerialName("weather_code") val weatherCode: List<Int>,
    @SerialName("temperature_2m_max") val highTempEachDay: List<Double>,
    @SerialName("temperature_2m_min") val lowTempEachDay: List<Double>,
    @SerialName("sunrise") val sunriseEachDay: List<String>,
    @SerialName("sunset") val sunsetEachDay: List<String>,
    @SerialName("uv_index_max") val maxUvIndexEachDay: List<Double>,
    @SerialName("precipitation_probability_max") val precipitationProbability: List<Int>
)

data class WeatherForecastModel(
    val dateTime : String,
    val dayString : String = "",
    val temperature: Int = Int.MIN_VALUE,
    val lowTemperature: Int = Int.MIN_VALUE,
    val highTemperature: Int = Int.MIN_VALUE,
    val weatherCode : Int,
    val precipitationProbability: Int = -1,
    val isDay : Boolean = true
)
