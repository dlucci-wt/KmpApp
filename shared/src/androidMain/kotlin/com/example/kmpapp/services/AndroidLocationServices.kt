package com.example.kmpapp.services

import android.Manifest
import android.content.Context
import android.location.Geocoder
import android.location.LocationRequest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.kmpapp.base.LocationService
import com.example.kmpapp.models.LocationInformation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.OnTokenCanceledListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
class AndroidLocationService(val context : Context) : LocationService {

    @Composable
    override fun requestPermission(onResult: (Boolean)-> Unit) {
        val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestMultiplePermissions()) { permission ->
            onResult(permission.values.all { it })
        }
        LaunchedEffect(Unit) {
            launcher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
        }

    }
    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override suspend fun getCurrentLocation() : LocationInformation = withContext(Dispatchers.IO){
        val client = LocationServices.getFusedLocationProviderClient(context)
        val location = client.getCurrentLocation(LocationRequest.QUALITY_HIGH_ACCURACY, object : CancellationToken() {
            override fun onCanceledRequested(p0: OnTokenCanceledListener): CancellationToken = CancellationTokenSource().token

            override fun isCancellationRequested() = false
        }).await()

        val geocoder = Geocoder(context, Locale.getDefault())
        val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)


         LocationInformation(latitude = location.latitude, longitude = location.longitude, cityName = addresses?.first()?.locality ?: "n/a", localityName = addresses?.first()?.adminArea ?: "n/a")
    }
}