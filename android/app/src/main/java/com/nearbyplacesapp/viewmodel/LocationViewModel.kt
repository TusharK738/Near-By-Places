package com.nearbyplacesapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.nearbyplacesapp.model.Place
import com.nearbyplacesapp.repository.LocationRepository

class LocationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LocationRepository(application.applicationContext)

    fun loadPlaces(callback: (Result<List<Place>>) -> Unit) {
        repository.getNearbyPlaces(callback)
    }
}