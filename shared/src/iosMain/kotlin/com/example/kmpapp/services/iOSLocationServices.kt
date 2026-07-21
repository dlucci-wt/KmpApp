package com.example.kmpapp.services

import androidx.compose.runtime.Composable
import com.example.kmpapp.base.LocationService
import com.example.kmpapp.models.LocationInformation
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.useContents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.CoreLocation.CLAuthorizationStatus
import platform.CoreLocation.CLError
import platform.CoreLocation.CLGeocoder
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.CLPlacemark
import platform.CoreLocation.kCLLocationAccuracyHundredMeters
import platform.Foundation.NSError
import platform.darwin.NSObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.to


class iOSLocationServices() : LocationService {

    private val delegate = LocationDelegate()
    private val manager = CLLocationManager().apply {
        delegate = this@iOSLocationServices.delegate
        desiredAccuracy = kCLLocationAccuracyHundredMeters
    }

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun getCurrentLocation(): LocationInformation =
        withContext(Dispatchers.Main) {
            val location = awaitLocation()
            val (city, state) = location.reverseGeocoder()
            val (lat, long) = location.coordinate.useContents { latitude to longitude }
            LocationInformation(
                latitude = lat,
                longitude = long,
                cityName = city,
                localityName = state
            )
        }

    private suspend fun awaitLocation(): CLLocation =
        suspendCancellableCoroutine { cont ->
            delegate.onLocation = { cont.resume(it) }
            delegate.onError = {
                cont.resumeWithException(RuntimeException(it.localizedDescription))
            }
            cont.invokeOnCancellation { delegate.clear() }
            manager.requestLocation()
        }
}


private class LocationDelegate : NSObject(), CLLocationManagerDelegateProtocol {
    var onLocation: ((CLLocation) -> Unit)? = null
    var onError: ((NSError) -> Unit)? = null

    fun clear() {
        onLocation = null
        onError = null
    }

    @ObjCSignatureOverride
    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
        (didUpdateLocations.lastOrNull() as? CLLocation)?.let { location ->
            onLocation?.invoke(location)
            clear()
        }
    }

    override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
        onError?.invoke(didFailWithError)
        clear()
    }
}

private suspend fun CLLocation.reverseGeocoder(): Pair<String, String> =
    suspendCancellableCoroutine { cont ->
        CLGeocoder().reverseGeocodeLocation(this) { placemarks, error ->
            val placemark = placemarks?.firstOrNull() as? CLPlacemark
            cont.resume(
                (placemark?.locality ?: "n/a") to (placemark?.administrativeArea ?: "n/a")
            )
        }
    }

