/**
 * HomeScreen.kt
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

package com.amit_kundu_io.cab.HomeScreen


import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amit_kundu_io.cab.HomeScreen.components.GoogleMapView
import com.amit_kundu_io.cab.LocationPermission.Gps.rememberGpsState
import com.amit_kundu_io.cab.LocationPermission.rememberLocationPermissionState
import com.amit_kundu_io.cab.LocationPicker.rememberLocationPicker
import com.amit_kundu_io.cab.ui.theme.CABTheme

@Composable
fun HomeRootScreen(
    viewModel: HomeViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val gpsLauncher = rememberGpsState()
    val locationLauncher = rememberLocationPermissionState()
    val context = LocalContext.current

    LaunchedEffect(gpsLauncher.isGpsEnabled) {
        if (!gpsLauncher.isGpsEnabled) {
            gpsLauncher.requestEnableGps {}
        }
        Toast.makeText(context, "${gpsLauncher.isGpsEnabled}", Toast.LENGTH_SHORT).show()
    }
    LaunchedEffect(locationLauncher.hasForegroundPermission) {
        if (!locationLauncher.hasForegroundPermission) {
            locationLauncher.requestForegroundPermission.invoke { }
        }

    }


    if (gpsLauncher.isGpsEnabled && locationLauncher.hasForegroundPermission) {
        HomeScreen(
            state = state,
            onAction = viewModel::onAction
        )
    }


}

@Composable
private fun HomeScreen(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
) {

    val locationPicker = rememberLocationPicker(
        onPlaceSelected = {
            onAction(HomeAction.OnPlaceSelected(it))
            Log.d("PlaceSelected", "Lan ${it.lng} Lat ${it.lat}")
        },
        onLoading = {
            onAction(HomeAction.IsLoading(it))
        },
        onError = {
            onAction(HomeAction.OnError(it))
        }
    )

    LaunchedEffect(Unit) {
        locationPicker.getCurrentLocation.invoke()
        Log.d("PlaceSelected", "Launch")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (state.isLoading) {
                CircularProgressIndicator()
            } else if (!state.error.isNullOrEmpty()) {
                Text(state.error)
            } else {
                Box(modifier = Modifier.height(500.dp)) {
                    // ---------------- MAP ----------------
                    GoogleMapView(state)
                }
            }


            Text("${state.currentLocation?.address}")
        }
    }
}

@Preview
@Composable
private fun Preview() {
    CABTheme {
        HomeScreen(
            state = HomeState(),
            onAction = {}
        )
    }
}