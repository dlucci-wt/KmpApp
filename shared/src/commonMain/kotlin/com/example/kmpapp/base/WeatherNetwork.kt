package com.example.kmpapp.base

import com.example.kmpapp.models.WeatherResponse

interface WeatherNetwork {
    /**
     * For now, we will use the default lat/long but eventually, we will modify the signature of this method to
     * take the lat/long we get from the device
     */
    fun getWeather() : WeatherResponse
}

