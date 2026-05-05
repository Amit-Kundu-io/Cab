/**
 * HomeViewModel.kt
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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(HomeState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                /** Load initial data here **/
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = HomeState()
        )

    private val _effect = MutableSharedFlow<MapEffect>()
    val effect = _effect.asSharedFlow()




    fun startLive(scope: CoroutineScope): LocationCallback {
//        return repo.startLiveLocationUpdates(scope) { addr, loc ->
//            _address.value = addr
//            _location.value = loc
//        }
    }

    fun stopLive(callback: LocationCallback) {
      //  repo.stopLiveLocationUpdates(callback)
    }

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.GetCurrentLocation -> {
                _state.update { it.copy(isLoading = true) }
            }

            is HomeAction.OnPlaceSelected -> {
                _state.update {
                    it.copy(
                        isLoading = false,
                        currentLocation = action.place,
                        error = null
                    )
                }
            }

            HomeAction.OpenSearch -> {
                viewModelScope.launch {
                    _effect.emit(MapEffect.OpenSearchUI)
                }
            }

            is HomeAction.OnError -> {
                onError(action.message)
            }

            is HomeAction.IsLoading -> {
                _state.update {
                    it.copy(
                        isLoading = action.isLoading,
                        error = null
                    )
                }
            }
        }
    }

            private fun onError(message: String) {
        _state.update {
            it.copy(isLoading = false, error = message)
        }
    }

}