/**
 * PlaceResult.kt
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

data class PlaceResult(
    val address: String,
    val lat: Double,
    val lng: Double,
    val stateName: String,
    val stateCode: String,
    val countryName: String,
    val countryCode: String
)
