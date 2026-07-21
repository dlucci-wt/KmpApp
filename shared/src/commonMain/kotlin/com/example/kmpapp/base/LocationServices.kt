package com.example.kmpapp.base

import androidx.compose.runtime.Composable
import com.example.kmpapp.models.LocationInformation

interface LocationService {
    suspend fun getCurrentLocation() : LocationInformation
}

@Composable
expect fun RequestPermission(onResult : (Boolean) -> Unit)