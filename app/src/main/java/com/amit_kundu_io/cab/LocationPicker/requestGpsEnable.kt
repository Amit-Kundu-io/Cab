/**
 * requestGpsEnable.kt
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

package com.amit_kundu_io.cab.LocationPicker

import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.Priority

fun requestGpsEnable(
    activity: Activity,
    launcher: ActivityResultLauncher<IntentSenderRequest>,
) {
    val locationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY, 1000
    ).build()

    val builder = LocationSettingsRequest.Builder()
        .addLocationRequest(locationRequest)

    val client = LocationServices.getSettingsClient(activity)

    client.checkLocationSettings(builder.build())
        .addOnSuccessListener {
            //  GPS already enabled → call location

        }
        .addOnFailureListener { exception ->
            if (exception is ResolvableApiException) {
                val intentSenderRequest =
                    IntentSenderRequest.Builder(exception.resolution).build()
                launcher.launch(intentSenderRequest)
            }
        }
}