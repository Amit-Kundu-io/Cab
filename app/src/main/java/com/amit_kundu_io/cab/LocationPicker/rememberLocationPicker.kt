/**
 * rememberLocationPicker.kt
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

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.Autocomplete
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode


@Composable
fun rememberLocationPicker(
    onPlaceSelected: (PlaceResult) -> Unit,
    onLoading: (Boolean) -> Unit,
    onError: (String) -> Unit
): LocationPickerState {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // -------------------------
    // Autocomplete Launcher
    // -------------------------

    val autocompleteLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.let { intent ->

                    val place = Autocomplete.getPlaceFromIntent(intent)
                    val components = place.addressComponents?.asList() ?: emptyList()

                    fun get(type: String) =
                        components.find { it.types.contains(type) }

                    onPlaceSelected(
                        PlaceResult(
                            address = place.formattedAddress ?: "",
                            lat = place.location?.latitude ?: 0.0,
                            lng = place.location?.longitude ?: 0.0,
                            stateName = get("administrative_area_level_1")?.name ?: "",
                            stateCode = get("administrative_area_level_1")?.shortName ?: "",
                            countryName = get("country")?.name ?: "",
                            countryCode = get("country")?.shortName ?: ""
                        )
                    )
                }
            } else {
                onError("User canceled autocomplete")
            }
        }

    // -------------------------
    // Launch Place Picker
    // -------------------------

    fun launchPlacePicker() {
        val intent = Autocomplete.IntentBuilder(
            AutocompleteActivityMode.OVERLAY,
            listOf(
                Place.Field.FORMATTED_ADDRESS,
                Place.Field.LOCATION,
                Place.Field.ADDRESS_COMPONENTS
            )
        ).build(context)

        autocompleteLauncher.launch(intent)
    }

    // -------------------------
    // Get Current Location
    // -------------------------

    fun getCurrentLocationFlow() {
        onLoading(true)

        getCurrentLocation(context, scope) { address ->
            onLoading(false)

            if (address != null) {
                onPlaceSelected(
                    PlaceResult(
                        address = address.getAddressLine(0) ?: "",
                        lat = address.latitude,
                        lng = address.longitude,
                        stateName = address.adminArea ?: "",
                        stateCode = address.subAdminArea ?: "",
                        countryName = address.countryName ?: "",
                        countryCode = address.countryCode ?: ""
                    )
                )
            } else {
                onError("Failed to get location")
            }
        }
    }

    return LocationPickerState(
        launchPlacePicker = ::launchPlacePicker,
        getCurrentLocation = ::getCurrentLocationFlow
    )
}