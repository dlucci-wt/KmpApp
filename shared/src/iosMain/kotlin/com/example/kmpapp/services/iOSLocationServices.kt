package com.example.kmpapp.services

import androidx.compose.runtime.Composable
import com.example.kmpapp.base.LocationService
import com.example.kmpapp.models.LocationInformation


class iOSLocationServices() : LocationService {
    @Composable
    override fun requestPermission(onResult: (Boolean) -> Unit) {
        TODO("Not yet implemented")
    }

    override suspend fun getCurrentLocation(): LocationInformation {
        TODO("Not yet implemented")
    }
}