package com.nearbyplacesapp.nativemodule

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.facebook.react.bridge.*
import com.facebook.react.modules.core.PermissionAwareActivity
import com.facebook.react.modules.core.PermissionListener
import com.nearbyplacesapp.model.Place
import com.nearbyplacesapp.viewmodel.LocationViewModel

class LocationModule(
    reactContext: ReactApplicationContext
) : ReactContextBaseJavaModule(reactContext) {

    private val application = reactContext.applicationContext as Application
    private val viewModel = LocationViewModel(application)

    private var pendingPromise: Promise? = null
    private val REQUEST_CODE = 4521

    override fun getName(): String = "LocationModule"

    @ReactMethod
    fun getNearbyPlaces(promise: Promise) {
        // If permission already granted, fetch directly
        val fine = ContextCompat.checkSelfPermission(reactApplicationContext, Manifest.permission.ACCESS_FINE_LOCATION)
        if (fine == PackageManager.PERMISSION_GRANTED) {
            fetchPlaces(promise)
            return
        }

        // Request permission natively via PermissionAwareActivity
        val activity = reactApplicationContext.currentActivity
        if (activity is PermissionAwareActivity) {
            // store promise and request
            pendingPromise = promise
            activity.requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), REQUEST_CODE, object : PermissionListener {
                override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray): Boolean {
                    if (requestCode != REQUEST_CODE) return false
                    val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
                    val p = pendingPromise
                    pendingPromise = null
                    if (granted) {
                        p?.let { fetchPlaces(it) }
                    } else {
                        p?.reject("ERR_LOCATION", "permission_denied")
                    }
                    return true
                }
            })
            return
        }

        // If we cannot request permission from native side, reject
        promise.reject("ERR_LOCATION", "permission_denied")
    }

    private fun fetchPlaces(promise: Promise) {
        viewModel.loadPlaces { result ->
            if (result.isFailure) {
                val ex = result.exceptionOrNull()
                val msg = ex?.message ?: "unknown_error"
                promise.reject("ERR_LOCATION", msg)
                return@loadPlaces
            }

            val places = result.getOrNull() ?: emptyList()
            val array = Arguments.createArray()

            for (place: Place in places) {
                val map = Arguments.createMap()
                map.putString("name", place.name)
                map.putDouble("latitude", place.latitude)
                map.putDouble("longitude", place.longitude)
                map.putDouble("distance", place.distance)
                map.putBoolean("isMock", place.isMock)
                array.pushMap(map)
            }

            promise.resolve(array)
        }
    }
}