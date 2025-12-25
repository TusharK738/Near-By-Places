package com.nearbyplacesapp.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.nearbyplacesapp.model.Place

class LocationRepository(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    /**
     * Asynchronously get nearby places. Result is delivered to the provided callback.
     * If location permission is not granted, callback receives a failure with message "permission_denied".
     * If location services are disabled, returns failure with message "location_disabled".
     */
    fun getNearbyPlaces(callback: (Result<List<Place>>) -> Unit) {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        if (fine != PackageManager.PERMISSION_GRANTED) {
            callback(Result.failure(Exception("permission_denied")))
            return
        }

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val gpsEnabled = lm?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
        val netEnabled = lm?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
        if (!gpsEnabled && !netEnabled) {
            callback(Result.failure(Exception("location_disabled")))
            return
        }

        val basePlaces = listOf(
            Place("Cafe", 28.6139, 77.2090, 0.0),
            Place("Hospital", 28.6120, 77.2100, 0.0),
            Place("Mall", 28.6145, 77.2080, 0.0)
        )

        fusedClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    val computed = basePlaces.map { p ->
                        val dist = distanceMeters(location.latitude, location.longitude, p.latitude, p.longitude) / 1000.0
                        p.copy(distance = dist, isMock = false)
                    }
                    callback(Result.success(computed))
                } else {
                    // fallback: return base places with mock distances
                    val fallback = basePlaces.mapIndexed { i, p -> p.copy(distance = (i + 1) * 0.5, isMock = true) }
                    callback(Result.success(fallback))
                }
            }
            .addOnFailureListener { e ->
                // On failures (e.g., location services hiccup), return mock fallback rather than failing
                val fallback = basePlaces.mapIndexed { i, p -> p.copy(distance = (i + 1) * 0.5, isMock = true) }
                callback(Result.success(fallback))
            }
    }

    private fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val results = FloatArray(1)
        android.location.Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0].toDouble()
    }
}