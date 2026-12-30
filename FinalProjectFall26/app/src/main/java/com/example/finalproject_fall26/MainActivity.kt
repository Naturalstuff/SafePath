package com.example.finalproject_fall26

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.finalproject_fall26.data.remote.api.RetrofitInstance
import com.example.finalproject_fall26.data.repository.SafePlaceRepository
import com.example.finalproject_fall26.ui.navigation.SetupNavGraph
import com.example.finalproject_fall26.ui.theme.FinalProjectFall26Theme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import android.util.Log

class MainActivity : ComponentActivity() {
    private val repository = SafePlaceRepository (
        api = RetrofitInstance.apiService,
        auth = FirebaseAuth.getInstance(),
        firestore = FirebaseFirestore.getInstance()
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            val signInResult = repository.ensureAnonymousUser()

            if (signInResult.isFailure) {
                Log.e(
                    "SafePathFirestore",
                    "Anonymous sign-in failed",
                    signInResult.exceptionOrNull()
                )
                return@launch
            }

            val apiResult = repository.getNearbyPlaces(
                category = "healthcare.hospital",
                latitude = 43.6532,
                longitude = -79.3832
            )

            val firstHospital = apiResult
                .getOrNull()
                ?.firstOrNull()

            if (firstHospital == null) {
                Log.e(
                    "SafePathFirestore",
                    "No API hospital was available to save"
                )
                return@launch
            }

            repository.savePlace(firstHospital)
                .onSuccess {
                    Log.d(
                        "SafePathFirestore",
                        "WRITE SUCCESS: ${firstHospital.name}"
                    )
                }
                .onFailure { error ->
                    Log.e(
                        "SafePathFirestore",
                        "WRITE FAILED",
                        error
                    )
                }

            repository.getSavedPlaces()
                .onSuccess { places ->
                    Log.d(
                        "SafePathFirestore",
                        "READ SUCCESS: ${places.size} records"
                    )

                    places.forEach { place ->
                        Log.d(
                            "SafePathFirestore",
                            "${place.name} | ${place.address}"
                        )
                    }
                }
                .onFailure { error ->
                    Log.e(
                        "SafePathFirestore",
                        "READ FAILED",
                        error
                    )
                }
        }
        setContent {
            FinalProjectFall26Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SetupNavGraph(
                        modifier = Modifier.padding(innerPadding)
                    )
                }

            }
        }
    }
}


