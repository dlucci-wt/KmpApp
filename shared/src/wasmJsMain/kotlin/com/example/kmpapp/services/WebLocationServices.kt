package com.example.kmpapp.services

import com.example.kmpapp.base.LocationService
import com.example.kmpapp.models.LocationInformation
import com.example.kmpapp.networking.ReverseGeocoder
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class WebLocationServices(private val geocoder: ReverseGeocoder) : LocationService {
    override suspend fun getCurrentLocation(): LocationInformation {
        val (lat, lon) = awaitPosition()
        val (city,region) = geocoder.lookup(lat, lon)
        return LocationInformation(
            latitude = lat,
            longitude = lon,
            cityName = city,
            localityName = region
        )
    }

    private suspend fun awaitPosition(): Pair<Double, Double> =
        suspendCancellableCoroutine { cont ->
            geolocation().getCurrentPosition(
                { pos -> cont.resume(pos.coords.latitude to pos.coords.longitude) },
                { err -> cont.resumeWithException(RuntimeException("Location failed (code ${err.code}): ${err.message}")) }
            )
        }
}