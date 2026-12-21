package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.BuildConfig
import com.example.finalproject_fall26.data.remote.api.RetrofitInstance
import com.example.finalproject_fall26.data.remote.model.GeoapifyResponse

/**
 * Example Repository structure.
 *
 * Repositories act as a single source of truth for data in the application, coordinating
 * between remote data sources (Retrofit REST API) and local/cloud databases (Firebase Firestore).
 *
 * Students will implement their own repository methods during Milestones 1 and 2:
 *
 * 1. API Requests (Milestone 1):
 *    - Use RetrofitInstance to make network calls to your approved REST API.
 *    - Example: val response = RetrofitInstance.apiService.getData()
 *
 * 2. Firestore Write Operations (Milestone 2):
 *    - Use FirebaseFirestore to save data to Firestore.
 *    - Example: FirebaseFirestore.getInstance().collection("items").add(itemData)
 *
 * 3. Firestore Read Operations (Milestone 2):
 *    - Use FirebaseFirestore to query or listen to data from Firestore.
 *    - Example: FirebaseFirestore.getInstance().collection("items").get()
 */
class SafePlaceRepository {
    // TODO: Implement API requests and Firestore operations for your approved project.
    suspend fun getNearbyHospitals(latitude: Double, longitude: Double,radiusMetres: Int = 5000): GeoapifyResponse {
val filter = "circle:$longitude,$latitude,$radiusMetres"
val bias = "proximity:$longitude,$latitude"
return RetrofitInstance.apiService.getNearbyPlaces( "healthcare.hospital",
filter = filter,
    bias= bias,
    apiKey = BuildConfig.GEOAPIFY_API_KEY)
    }
}
