/**
 * requestFreshLocation.kt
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
import android.location.Address
import android.location.Geocoder
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope

@SuppressLint("MissingPermission")
fun requestFreshLocation(
    fusedLocationClient: com.google.android.gms.location.FusedLocationProviderClient,
    scope: CoroutineScope,
    geocoder: Geocoder,
    onResult: (Address?) -> Unit
) {
    fusedLocationClient.getCurrentLocation(
        Priority.PRIORITY_BALANCED_POWER_ACCURACY, // faster than HIGH_ACCURACY
        null
    ).addOnSuccessListener { location ->

        if (location != null) {
            fetchAddress(scope, geocoder, location.latitude, location.longitude, onResult)
        } else {
            onResult(null)
        }

    }.addOnFailureListener {
        onResult(null)
    }
}