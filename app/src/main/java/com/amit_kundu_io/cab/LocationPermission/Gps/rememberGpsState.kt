/**
 * rememberGpsState.kt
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

package com.amit_kundu_io.cab.LocationPermission.Gps


import android.app.Activity
import android.content.*
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*

@Composable
fun rememberGpsState(): GpsState {

    val context = LocalContext.current
    val activity = context as Activity

    val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    //  STATE

    var isGpsEnabled by remember {
        mutableStateOf(
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        )
    }

    var shouldShowEnableDialog by remember { mutableStateOf(false) }

    var callback by remember { mutableStateOf<(Boolean) -> Unit>({}) }


    //  LIVE OBSERVER

    DisposableEffect(Unit) {

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                isGpsEnabled =
                    locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            }
        }

        context.registerReceiver(
            receiver,
            IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION)
        )

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    // GPS LAUNCHER

    val launcher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) { result ->

            val enabled = result.resultCode == Activity.RESULT_OK
            isGpsEnabled = enabled
            shouldShowEnableDialog = false

            callback(enabled)
        }

    //REQUEST FUNCTION

    fun requestEnableGps(onResult: (Boolean) -> Unit) {

        callback = onResult

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            1000
        ).build()

        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(request)

        val client = LocationServices.getSettingsClient(activity)

        client.checkLocationSettings(builder.build())
            .addOnSuccessListener {
                isGpsEnabled = true
                onResult(true)
            }
            .addOnFailureListener { exception ->
                if (exception is ResolvableApiException) {
                    shouldShowEnableDialog = true

                    val intent =
                        IntentSenderRequest.Builder(exception.resolution).build()
                    launcher.launch(intent)
                } else {
                    shouldShowEnableDialog = false
                    onResult(false)
                }
            }
    }

    // RETURN STATE

    return GpsState(
        isGpsEnabled = isGpsEnabled,
        shouldShowEnableDialog = shouldShowEnableDialog,
        requestEnableGps = ::requestEnableGps
    )
}