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
import com.example.finalproject_fall26.data.model.SafePlace
import kotlinx.coroutines.flow.update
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
    val errorMessage: String? = null,
    val isLoadingSavedPlaces: Boolean = true,
    val savedPlaces: List<SafePlace> = emptyList(),
    val savedPlacesError: String? = null
)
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
   // _uiState.value = SafePlaceUiState(isLoading = true)
    _uiState.update {
        current ->
        current.copy(isLoading = true,
            errorMessage = null)
    }
    try {
        val response = repository.getNearbyHospitals(latitude = latitude, longitude = longitude)
       Log.d("SafePathAPI", "Received ${response.features.size} hospitals")
        response.features.forEach {place -> Log.d("SafePathAPI", "Hospital: ${place.properties.name}")}
       // _uiState.value = SafePlaceUiState(places = response.features)
        _uiState.update {current ->
            current.copy(isLoading = false,
                places = response.features)
        }
    } catch (error: Exception) {
        Log.e("SafePathAPI", "API request failed", error)
       // _uiState.value = SafePlaceUiState(errorMessage = error.message ?: "Unable to load nearby hospitals.")
      _uiState.update{
          current ->
          current.copy(
              isLoading = false,
              errorMessage= error.message ?: "Unable to load nearby Hospitals"
          )
      }
    }
}
}
    //the repository reuses the current Firebase user, then it reads that users
    // saved places and copy () updates the saved list while preserving the nearby list.
    fun loadSavedPlaces(){
        viewModelScope.launch{
            _uiState.update{
                it.copy(isLoadingSavedPlaces = true, savedPlacesError = null)
            }
            val signIn = repository.ensureAnonymousUser()
            if (signIn.isFailure){
                _uiState.update{
                    it.copy(isLoadingSavedPlaces = false,savedPlacesError = "Unable to sign in to load saved places")
                }
                return@launch
            }
            repository.getSavedPlaces() .onSuccess {
                places ->
                _uiState.update {
                    it.copy(isLoadingSavedPlaces= false, savedPlaces  = places)
                }
            } .onFailure {
                _uiState.update {
                    it.copy(isLoadingSavedPlaces= false, savedPlacesError = "Unable to load saved places")
                }
            }
        }}
        //This reuses my Milestone 2 Firestore and gives the details screen
        // a result it can use to show Saved
        fun saveSelectedPlace(place: SafePlace, onResult: (Result<Unit>) -> Unit) {
            viewModelScope.launch {
                if (place.id.isBlank()) {
                    onResult(Result.failure(IllegalArgumentException("This place has no ID.")))
                    return@launch
                }

                val signIn = repository.ensureAnonymousUser()
                val signInError = signIn.exceptionOrNull()
                if (signInError != null) {
                    onResult(Result.failure(signInError))
                    return@launch
                }

                onResult(repository.savePlace(place))
            }

    }

    // TODO: Add methods to invoke repository calls and update _uiState.
}
