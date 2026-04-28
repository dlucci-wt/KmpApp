package com.example.kmpapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.kmpapp.viewmodel.WeatherState
import com.example.kmpapp.viewmodel.WeatherViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    viewModel : WeatherViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val weatherData by viewModel.uiState.collectAsState()

    Scaffold(snackbarHost = { SnackbarHost(hostState = snackbarHostState) }) { _ ->
        LaunchedEffect(Unit) {
            viewModel.getWeather()
        }
        when(weatherData) {
            is WeatherState.Error -> LaunchedEffect(weatherData) { snackbarHostState.showSnackbar((weatherData as WeatherState.Error).message) }
            WeatherState.Loading -> LoadingWeather()
            is WeatherState.Success -> HomeWeather(weather = weatherData as WeatherState.Success)
        }
    }
}

@Composable
fun HomeWeather(
    modifier: Modifier = Modifier,
    weather : WeatherState.Success
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = weather.weather.currentWeather.temperature.toString())
    }
}

@Composable
fun LoadingWeather() {
    Box(modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
