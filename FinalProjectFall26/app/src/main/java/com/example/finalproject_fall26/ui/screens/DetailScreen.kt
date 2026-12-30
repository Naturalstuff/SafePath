package com.example.finalproject_fall26.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finalproject_fall26.data.model.SafePlace

@Composable
fun DetailScreen(
    place: SafePlace? = null,
    onSavedPlace: ((SafePlace,(Result<Unit>) -> Unit) -> Unit)? = null,
    onBackClick:() -> Unit
) {
    var isSaving by remember(place?.id) {
        mutableStateOf(false)
    }
    var saveMessage by remember(place?.id) {
        mutableStateOf<String?>(null)
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = place?.name ?: "Place details",

                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = place?.address?.takeIf { it.isNotBlank() } ?: "Address Unavailable",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onBackClick) {
                Text("Go Back")
            }

            if (place != null && onSavedPlace != null) {

                Button(
                    enabled = !isSaving,
                    onClick = {
                        isSaving = true
                        saveMessage = null

                        onSavedPlace(place) { result ->
                            isSaving = false
                            saveMessage = if (result.isSuccess)
                                {
                                "Place saved"
                            }
                            else {
                                result.exceptionOrNull()?.message ?: "Unable to save place"
                            }

                        }
                    }

                ) {
                    Text(if (isSaving) "Saving......" else "Save Place")
                }
                saveMessage?.let{message -> Text(message)}
            }

        }

    }

}