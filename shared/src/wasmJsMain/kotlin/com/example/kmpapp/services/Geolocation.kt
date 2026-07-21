@file:OptIn(ExperimentalWasmJsInterop::class)

package com.example.kmpapp.services


external interface GeolocationCoordinates : JsAny {
    val latitude: Double
    val longitude: Double
}

external interface GeolocationPosition : JsAny {
    val coords: GeolocationCoordinates
}

external interface GeolocationPositionError : JsAny {
    val code: Int          // 1 = denied, 2 = unavailable, 3 = timeout
    val message: String
}

external interface Geolocation : JsAny {
    fun getCurrentPosition(
        success: (GeolocationPosition) -> Unit,
        error: (GeolocationPositionError) -> Unit
    )
}

 fun geolocation(): Geolocation = js("navigator.geolocation")