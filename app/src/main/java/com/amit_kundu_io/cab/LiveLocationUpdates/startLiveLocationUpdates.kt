/**
 * startLiveLocationUpdates.kt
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

package com.amit_kundu_io.cab.LiveLocationUpdates

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@SuppressLint("MissingPermission")
fun startLiveLocationUpdates(
    context: Context,
    scope: CoroutineScope,
    onResult: (Address?, Location?) -> Unit
): LocationCallback {
    val client = LocationServices.getFusedLocationProviderClient(context)
    val geocoder = Geocoder(context, Locale.getDefault())

    // Request continuous high-accuracy updates
    val request = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        2000L // update every 2 seconds
    )
        .setMinUpdateIntervalMillis(1000L) // minimum 1s between updates
        .setMaxUpdates(Int.MAX_VALUE)      // effectively unlimited
        .build()


    val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation
            if (location != null) {
                scope.launch(Dispatchers.IO) {
                    val address = try {
                        geocoder.getFromLocation(location.latitude, location.longitude, 1)
                            ?.firstOrNull()
                    } catch (e: Exception) {
                        null
                    }
                    withContext(Dispatchers.Main) {
                        onResult(address, location)
                    }
                }
            }
        }
    }

    client.requestLocationUpdates(request, callback, Looper.getMainLooper())
    return callback // return so you can stop later
}

@SuppressLint("MissingPermission")
fun stopLiveLocationUpdates(
    context: Context,
    callback: LocationCallback
) {
    val client = LocationServices.getFusedLocationProviderClient(context)
    client.removeLocationUpdates(callback)
}
