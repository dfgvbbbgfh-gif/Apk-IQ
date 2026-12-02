package com.example.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Build
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedLocation(
    val cityName: String,
    val governorateName: String,
    val latitude: Double,
    val longitude: Double
)

class LocationHelper(private val context: Context) {

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(): ResolvedLocation? {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cts = CancellationTokenSource()
        val location = suspendCancellableCoroutine<Location?> { cont ->
            cont.invokeOnCancellation { cts.cancel() }
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        cont.resume(loc)
                    } else {
                        client.lastLocation
                            .addOnSuccessListener { last -> cont.resume(last) }
                            .addOnFailureListener { cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    cont.resume(null)
                }
        } ?: return null

        val (city, gov) = reverseGeocode(location.latitude, location.longitude)
        return ResolvedLocation(
            cityName = city,
            governorateName = gov,
            latitude = location.latitude,
            longitude = location.longitude
        )
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocode(lat: Double, lon: Double): Pair<String, String> =
        withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale("ar", "IQ"))
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lon, 1) { list ->
                            val addr = list.firstOrNull()
                            val city = addr?.locality ?: addr?.subAdminArea ?: "الموقع الحالي"
                            val gov = addr?.adminArea ?: "العراق"
                            cont.resume(city to gov)
                        }
                    }
                } else {
                    val addr = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                    val city = addr?.locality ?: addr?.subAdminArea ?: "الموقع الحالي"
                    val gov = addr?.adminArea ?: "العراق"
                    city to gov
                }
            } catch (_: Exception) {
                "الموقع الحالي" to "العراق"
            }
        }
}
