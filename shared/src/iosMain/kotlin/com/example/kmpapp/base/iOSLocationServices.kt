package com.example.kmpapp.base

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.CoreLocation.CLAuthorizationStatus
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusDenied
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLAuthorizationStatusRestricted
import platform.darwin.NSObject

suspend fun requestLocationAuthorization() : Boolean = withContext(Dispatchers.Main) {
    val manager = CLLocationManager()

    when(manager.authorizationStatus) {
        kCLAuthorizationStatusAuthorizedWhenInUse,
        kCLAuthorizationStatusAuthorizedAlways -> return@withContext true

        kCLAuthorizationStatusDenied,
        kCLAuthorizationStatusRestricted -> return@withContext false
    }

    val result = CompletableDeferred<Boolean>()
    val delegate = AuthorizationDelegate { status ->
        if(status != kCLAuthorizationStatusNotDetermined) {
            result.complete(
                status == kCLAuthorizationStatusAuthorizedWhenInUse ||
                status == kCLAuthorizationStatusAuthorizedAlways
            )
        }
    }

    manager.delegate = delegate
    manager.requestWhenInUseAuthorization()

    result.await()
}

private class AuthorizationDelegate(
    private val onChange: (CLAuthorizationStatus) -> Unit
) : NSObject(), CLLocationManagerDelegateProtocol {
    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        onChange(manager.authorizationStatus)
    }
}

@Composable
actual fun RequestPermission(onResult: (Boolean) -> Unit) {
    LaunchedEffect(Unit) { onResult(requestLocationAuthorization()) }
}