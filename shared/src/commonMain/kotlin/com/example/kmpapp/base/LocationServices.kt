package com.example.kmpapp.base

import androidx.compose.runtime.Composable
import com.example.kmpapp.models.LocationInformation

interface LocationService {
    @Composable
    fun requestPermission(onResult: (Boolean) -> Unit)
    suspend fun getCurrentLocation() : LocationInformation
}
