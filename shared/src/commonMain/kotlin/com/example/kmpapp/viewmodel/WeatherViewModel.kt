package com.example.kmpapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kmpapp.base.LocationService
import com.example.kmpapp.models.LocationInformation
import com.example.kmpapp.models.WeatherResponse
import com.example.kmpapp.networking.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class WeatherState {
    object Loading : WeatherState()
    data class Success(val weather : WeatherResponse, val locationInformation: LocationInformation) : WeatherState()
    data class Error(val message : String) : WeatherState()
}

class WeatherViewModel(private val weatherRepository: WeatherRepository,
    private val locationService: LocationService) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherState>(WeatherState.Loading)
    val uiState = _uiState.asStateFlow()

    fun getWeather() = viewModelScope.launch {
        _uiState.value = WeatherState.Loading

        val location = getLocation()

        _uiState.value = weatherRepository.getWeather(latitude = location.latitude, longitude = location.longitude).fold(
            onSuccess = { WeatherState.Success(it, location)},
            onFailure = { WeatherState.Error(it.message ?: "Unknown error")}
        )
    }
    private suspend fun getLocation() = locationService.getCurrentLocation()

}