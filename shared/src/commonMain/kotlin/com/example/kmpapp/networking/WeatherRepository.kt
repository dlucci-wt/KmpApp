package com.example.kmpapp.networking

import com.example.kmpapp.models.WeatherResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class WeatherRepository(private val httpClient: HttpClient) {

    suspend fun getWeather() =
        runCatching {
            httpClient.get("https://api.open-meteo.com/v1/forecast"){
                parameter("latitude", 52.52)
                parameter("longitude", 13.41)
                parameter("daily", "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max")
                parameter("hourly", "temperature_2m,weather_code,precipitation_probability,snowfall,uv_index")
                parameter("models", "gfs_seamless")
                parameter("current", "temperature_2m,apparent_temperature,weather_code,precipitation,is_day")
                parameter("past_days", "0")
                parameter("forecast_days", "7")
                parameter("forecast_hours", "24")
            }.body<WeatherResponse>()
        }

}