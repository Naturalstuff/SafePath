package com.example.finalproject_fall26.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject_fall26.data.remote.model.PlaceFeature
import com.example.finalproject_fall26.data.repository.SafePlaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log

/**
 * Example ViewModel structure.
 *
 * Responsibilities of a ViewModel:
 * - Hold and manage UI-related state in a lifecycle-conscious way (surviving configuration changes like rotation).
 * - Communicate with Repositories to fetch data from REST APIs and Firebase Firestore asynchronously using Kotlin Coroutines.
 * - Expose UI state to Compose screens using StateFlow / SharedFlow.
 *
 * Students will create their own ViewModels for their specific project features.
 */
data class SafePlaceUiState(
    val isLoading: Boolean = false,
    val places: List<PlaceFeature> = emptyList(),
    val errorMessage: String? = null)
class SafePlaceViewModel(
    private val repository: SafePlaceRepository = SafePlaceRepository()
) : ViewModel()
{
    private val _uiState = MutableStateFlow(SafePlaceUiState())
    val uiState: StateFlow<SafePlaceUiState> = _uiState.asStateFlow()
    init{
        loadNearbyHospitals()
    }
    fun loadNearbyHospitals(
        latitude: Double = 43.6532,
        longitude: Double = -79.3832
    )
    {
viewModelScope.launch {
    _uiState.value = SafePlaceUiState(isLoading = true)
    try {
        val response = repository.getNearbyHospitals(latitude = latitude, longitude = longitude)
       Log.d("SafePathAPI", "Received ${response.features.size} hospitals")
        response.features.forEach {place -> Log.d("SafePathAPI", "Hospital: ${place.properties.name}")}
        _uiState.value = SafePlaceUiState(places = response.features)
    } catch (error: Exception) {
        Log.e("SafePathAPI", "API request failed", error)
        _uiState.value =
            SafePlaceUiState(errorMessage = error.message ?: "Unable to load nearby hospitals.")
    }
}
}

    // TODO: Add methods to invoke repository calls and update _uiState.
}
