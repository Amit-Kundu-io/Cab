/**
 * rememberLocationPermissionState.kt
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

package com.amit_kundu_io.cab.LocationPermission

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
 fun rememberLocationPermissionState(): LocationPermissionState {

    val context = LocalContext.current
    val activity = context as Activity
    val lifecycleOwner = LocalLifecycleOwner.current

    // -------------------------
    // Permission Check
    // -------------------------

    fun checkForegroundPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    fun checkBackgroundPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    var hasForegroundPermission by remember {
        mutableStateOf(checkForegroundPermission())
    }

    var hasBackgroundPermission by remember {
        mutableStateOf(checkBackgroundPermission())
    }

    // Lifecycle Update

    DisposableEffect(lifecycleOwner) {

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasForegroundPermission = checkForegroundPermission()
                hasBackgroundPermission = checkBackgroundPermission()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Callback Holders

    var foregroundCallback by remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    var backgroundCallback by remember { mutableStateOf<((Boolean) -> Unit)?>(null) }

    // Launchers

    val foregroundLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val granted = checkForegroundPermission()
        hasForegroundPermission = granted
        foregroundCallback?.invoke(granted)
    }

    val backgroundLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasBackgroundPermission = granted
        backgroundCallback?.invoke(granted)
    }

    val shouldShowRationale =
        ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.ACCESS_FINE_LOCATION
        )


    // Request Functions

    fun requestForegroundPermission(onResult: (Boolean) -> Unit) {
        foregroundCallback = onResult
        foregroundLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    fun requestBackgroundPermission(onResult: (Boolean) -> Unit) {

        backgroundCallback = onResult

        if (!hasForegroundPermission) {
            onResult(false)
            return
        }

        // Android 10+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            // If already granted
            if (checkBackgroundPermission()) {
                onResult(true)
                return
            }

            // Try normal background request first
            backgroundLauncher.launch(
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            )

        } else {
            // Below Android 10
            onResult(true)
        }
    }

    // Return State

    return LocationPermissionState(
        hasForegroundPermission = hasForegroundPermission,
        hasBackgroundPermission = hasBackgroundPermission,
        shouldShowRationale = shouldShowRationale,
        requestForegroundPermission = ::requestForegroundPermission,
        requestBackgroundPermission = ::requestBackgroundPermission
    )
}