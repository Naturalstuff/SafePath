package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.finalproject_fall26.viewmodel.SafePlaceViewModel
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator

@Composable
fun SavedPlacesScreen(
    viewModel: SafePlaceViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.loadSavedPlaces()
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text("Go Back")
        }
        Text("Saved Places", style = MaterialTheme.typography.headlineSmall)

        val error = state.savedPlacesError
        when {
            state.isLoadingSavedPlaces -> CircularProgressIndicator()
        error != null ->
            Text(error, color = MaterialTheme.colorScheme.error)
            state.savedPlaces.isEmpty() ->
                Text("no saved places yet")
            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(state.savedPlaces) { place ->
                Column {
                    Text(place.name, style = MaterialTheme.typography.titleMedium)
                    Text(place.address)
                }
            }
        }
    }
}}}