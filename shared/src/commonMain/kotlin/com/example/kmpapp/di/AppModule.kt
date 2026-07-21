package com.example.kmpapp.di

import com.example.kmpapp.networking.ReverseGeocoder
import com.example.kmpapp.networking.WeatherRepository
import com.example.kmpapp.viewmodel.WeatherViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { createHttpClient() }
    single { WeatherRepository(get()) }
    viewModel { WeatherViewModel(get(), get()) }
    single { ReverseGeocoder(get()) }
}

fun  createHttpClient() = HttpClient() {
    install(ContentNegotiation){
        json(json = Json{
            ignoreUnknownKeys = true
            isLenient = true
        })
    }
}