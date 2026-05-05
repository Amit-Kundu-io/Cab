/**
 * GpsState.kt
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

data class GpsState(
    val isGpsEnabled: Boolean,
    val shouldShowEnableDialog: Boolean,
    val requestEnableGps: (onResult: (Boolean) -> Unit) -> Unit
)