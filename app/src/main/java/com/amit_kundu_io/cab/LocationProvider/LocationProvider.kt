/**
 * LocationProvider.kt
 *
 * Author      : Amit Kundu
 * Created On  : 04/05/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.cab.LocationProvider

import android.annotation.SuppressLint
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LocationProvider (
    private val client: FusedLocationProviderClient,
    private val geocoder: Geocoder
) {
    @SuppressLint("MissingPermission")
    fun getCurrentLocation(scope: CoroutineScope, onResult: (Address?, Location?) -> Unit) {
        client.lastLocation.addOnSuccessListener { location ->
            if (location != null && location.accuracy <= 50f) {
                fetchAddress(scope, location, onResult)
            } else {
                requestSingleLiveLocation(scope, onResult)
            }
        }.addOnFailureListener {
            requestSingleLiveLocation(scope, onResult)
        }
    }

    @SuppressLint("MissingPermission")
    private fun requestSingleLiveLocation(scope: CoroutineScope, onResult: (Address?, Location?) -> Unit) {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            2000L
        ).setMaxUpdates(1).build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation
                if (location != null) fetchAddress(scope, location, onResult)
                client.removeLocationUpdates(this)
            }
        }
        client.requestLocationUpdates(request, callback, Looper.getMainLooper())
    }

    @SuppressLint("MissingPermission")
    fun startLiveLocationUpdates(scope: CoroutineScope, onResult: (Address?, Location?) -> Unit): LocationCallback {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            2000L
        ).setMinUpdateIntervalMillis(1000L).build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation
                if (location != null) fetchAddress(scope, location, onResult)
            }
        }
        client.requestLocationUpdates(request, callback, Looper.getMainLooper())
        return callback
    }

    fun stopLiveLocationUpdates(callback: LocationCallback) {
        client.removeLocationUpdates(callback)
    }

    private fun fetchAddress(scope: CoroutineScope, location: Location, onResult: (Address?, Location?) -> Unit) {
        scope.launch(Dispatchers.IO) {
            val address = try {
                geocoder.getFromLocation(location.latitude, location.longitude, 1)?.firstOrNull()
            } catch (e: Exception) { null }
            withContext(Dispatchers.Main) { onResult(address, location) }
        }
    }
}