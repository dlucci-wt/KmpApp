package com.example.kmpapp.networking

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.Serializable

@Serializable
data class ReverseGeocodeResponse(
    val city: String = "",
    val locality: String = "",
    val principalSubdivision: String = ""
)

class ReverseGeocoder(private val client: HttpClient) {

    suspend fun lookup(latitude: Double, longitude: Double): Pair<String, String> = try {
        val response: ReverseGeocodeResponse = client.get(
            "https://api.bigdatacloud.net/data/reverse-geocode-client"
        ) {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            parameter("localityLanguage", "en")
        }.body()

        val city = response.city.ifEmpty { response.locality }.ifEmpty { "n/a" }
        val region = response.principalSubdivision.ifEmpty { "n/a" }
        city to region
    } catch (e: Exception) {
        "n/a" to "n/a"        // fail soft — a nameless town shouldn't kill a weather fetch
    }
}