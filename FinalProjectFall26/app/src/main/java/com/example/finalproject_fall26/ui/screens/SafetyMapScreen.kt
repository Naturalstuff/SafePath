package com.example.finalproject_fall26.ui.screens



import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finalproject_fall26.viewmodel.SafePlaceViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState

@Composable
fun SafetyMapScreen(
    viewModel: SafePlaceViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(43.6532, -79.3832),
            13f
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TextButton(onClick = onBackClick) {
            Text("Go Back")
        }

        Text("Safety Map", modifier = Modifier.padding(horizontal = 16.dp))

        GoogleMap(
            modifier = Modifier.weight(1f).fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            state.places.forEach { place ->
                val latitude = place.properties.lat
                    ?: place.geometry.coordinates.getOrNull(1)
                val longitude = place.properties.lon
                    ?: place.geometry.coordinates.getOrNull(0)

                if (latitude != null && longitude != null) {
                    Marker(
                        state = rememberUpdatedMarkerState(
                            position = LatLng(latitude, longitude)
                        ),
                        title = place.properties.name ?: "Hospital"
                    )
                }
            }
        }
    }
}
