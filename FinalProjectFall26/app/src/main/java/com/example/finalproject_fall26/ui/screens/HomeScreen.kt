package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject_fall26.viewmodel.SafePlaceViewModel
import com.example.finalproject_fall26.data.model.SafePlace

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToDetail: (SafePlace) -> Unit = {},
    onNavigateToSavedPlaces: () -> Unit = {},
    onNavigateToSafetyMap: () -> Unit = {},
    viewModel: SafePlaceViewModel = viewModel()
)

{
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "SafePath",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.errorMessage
                                ?: "Unable to load hospitals.",
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )


                        Button(
                            onClick = {
                                viewModel.loadNearbyHospitals()
                            }
                        ) {
                            Text("Try Again")
                        }
                    }
                }

                uiState.places.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {
                        Text("No nearby hospitals were found.")

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Button(
                            onClick = {
                                viewModel.loadNearbyHospitals()
                            }
                        ) {
                            Text("Search Again")
                        }
                    }

                }

                else -> {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Button(onClick = onNavigateToSavedPlaces) {
                                Text("Saved Places")
                            }
                        }
                        item{
                            Button (onClick = onNavigateToSafetyMap){
                                Text ("Safety Map")
                            }
                        }
                        item {
                            Text(
                                text = "Nearby Hospitals",
                                style =
                                    MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(
                                modifier = Modifier.height(4.dp)
                            )

                            Text(
                                text =
                                    "Results near downtown Toronto",
                                style =
                                    MaterialTheme.typography.bodyMedium
                            )
                        }

                        items(uiState.places) { place ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    onNavigateToDetail(
                                        SafePlace(
                                            id = place.properties.place_id.orEmpty(),
                                            name = place.properties.name ?: "Hospital",
                                            address = place.properties.formatted
                                                ?: place.properties.address.orEmpty(),
                                            category = "healthcare.hospital",
                                            latitude = place.properties.lat
                                                ?: place.geometry.coordinates.getOrNull(1) ?: 0.0,
                                            longitude = place.properties.lon
                                                ?: place.geometry.coordinates.getOrNull(0) ?: 0.0,
                                            distance = place.properties.distance ?: 0
                                        )
                                    )
                                }
                            )

                            {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text =
                                            place.properties.name
                                                ?: "Hospital",
                                        style =
                                            MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(
                                        modifier = Modifier.height(6.dp)
                                    )

                                    Text(
                                        text =
                                            place.properties.formatted
                                                ?: place.properties.address
                                                ?: "Address unavailable"
                                    )

                                    place.properties.distance?.let { distance ->
                                        Spacer(
                                            modifier =
                                                Modifier.height(6.dp)
                                        )

                                        Text(
                                            text =
                                                "$distance metres away",
                                            style =
                                                MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                                    item {
                                        Button(
                                            onClick = {
                                                viewModel.loadNearbyHospitals()
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Refresh Hospitals")
                                        }
                            }
                        }
                    }
                }
            }
        }}



