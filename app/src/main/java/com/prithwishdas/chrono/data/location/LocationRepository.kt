package com.prithwishdas.chrono.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await

class LocationRepository(context: Context) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? {
        val request = CurrentLocationRequest.Builder()
            .setDurationMillis(10_000)
            .setMaxUpdateAgeMillis(10 * 60 * 1000L)
            .build()

        return fusedLocationClient.getCurrentLocation(request, null).await()
    }
}