/**
 * HomeAction.kt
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

import com.amit_kundu_io.cab.LocationPicker.PlaceResult

sealed interface HomeAction {
    object GetCurrentLocation : HomeAction
    object OpenSearch : HomeAction
    data class OnPlaceSelected(val place: PlaceResult) : HomeAction
    data class OnError(val message: String) : HomeAction
    data class IsLoading(val isLoading: Boolean) : HomeAction
}