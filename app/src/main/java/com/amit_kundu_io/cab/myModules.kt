/**
 * myModules.kt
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

package com.amit_kundu_io.cab

import android.content.Context
import android.location.Geocoder
import com.amit_kundu_io.cab.LocationProvider.LocationProvider
import com.google.android.gms.location.LocationServices
import org.koin.dsl.module
import java.util.Locale

fun myModules() = module {

    single { LocationServices.getFusedLocationProviderClient(get<Context>()) }
    single { Geocoder(get(), Locale.getDefault()) }
    single { LocationProvider(get(), get()) }

}