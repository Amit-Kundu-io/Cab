/**
 * fetchAddress.kt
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

import android.location.Address
import android.location.Geocoder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


fun fetchAddress(
    scope: CoroutineScope,
    geocoder: Geocoder,
    lat: Double,
    lng: Double,
    onResult: (Address?) -> Unit
) {
    scope.launch(Dispatchers.IO) {
        val address = try {
            geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
        } catch (e: Exception) {
            null
        }
        withContext(Dispatchers.Main) {
            onResult(address)
        }
    }
}
