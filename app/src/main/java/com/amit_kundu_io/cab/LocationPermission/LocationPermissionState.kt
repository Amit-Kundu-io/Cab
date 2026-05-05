/**
 * LocationPermissionState.kt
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


data class LocationPermissionState(
    val hasForegroundPermission: Boolean,
    val hasBackgroundPermission: Boolean,
    val shouldShowRationale: Boolean,
    val requestForegroundPermission: (onResult: (Boolean) -> Unit) -> Unit,
    val requestBackgroundPermission: (onResult: (Boolean) -> Unit) -> Unit
)