/**
 * getCurrentLocation.kt
 *
 * Author      : Amit Kundu
 * Created On  : 03/05/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.cab.LocationPicker

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Looper
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import com.google.android.gms.location.*
import kotlinx.coroutines.*


@SuppressLint("MissingPermission")
fun getCurrentLocation(
    context: Context,
    scope: CoroutineScope,
    onResult: (Address?) -> Unit
) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    val geocoder = Geocoder(context, Locale.getDefault())

    // Try cached location first (fast)
    client.lastLocation.addOnSuccessListener { location ->
        if (location != null && location.accuracy <= 50f) {
            // Cached location is precise enough
            fetchAddress(scope, geocoder, location.latitude, location.longitude, onResult)
        } else {
            // Cached is missing or coarse → request live GPS
            requestLiveLocation(client, scope, geocoder, onResult)
        }
    }.addOnFailureListener {
        // Fallback → request live GPS
        requestLiveLocation(client, scope, geocoder, onResult)
    }
}

@SuppressLint("MissingPermission")
fun requestLiveLocation(
    client: FusedLocationProviderClient,
    scope: CoroutineScope,
    geocoder: Geocoder,
    onResult: (Address?) -> Unit
) {
    val request = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY, // force GPS
        2000L // update every 2 seconds
    ).setMinUpdateIntervalMillis(1000L)
        .setMaxUpdates(Int.MAX_VALUE) // keep updating until we stop manually
        .build()

    var updateCount = 0
    val maxUpdates = 3

    val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation
            if (location != null && location.accuracy <= 100f) {
                fetchAddress(scope, geocoder, location.latitude, location.longitude, onResult)
            } else {
                onResult(null)
            }

            updateCount++
            if (updateCount >= maxUpdates) {
                // Stop after 3 updates
                client.removeLocationUpdates(this)
            }
        }
    }

    client.requestLocationUpdates(request, callback, Looper.getMainLooper())
}


