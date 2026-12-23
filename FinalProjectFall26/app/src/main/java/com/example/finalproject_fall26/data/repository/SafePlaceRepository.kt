package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.BuildConfig
import com.example.finalproject_fall26.data.remote.api.RetrofitInstance
import com.example.finalproject_fall26.data.remote.model.GeoapifyResponse
import com.example.finalproject_fall26.data.model.SafePlace
import com.example.finalproject_fall26.data.remote.api.GeoapifyApiService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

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
class SafePlaceRepository (
    // TODO: Implement API requests and Firestore operations for your approved project.
    private val api: GeoapifyApiService = RetrofitInstance.apiService,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()) {
    suspend fun ensureAnonymousUser():
            Result<String> {
        return try {
            val current = auth.currentUser
            val user = if (current != null) {
                current
            } else {
                auth.signInAnonymously().await().user
            }
            val uid = user?.uid ?: error("Firebase did not return a users ID")
            Result.success(uid)
        } catch (error: Exception) {
            Result.failure(error)
            //What this does is Reuses the current anonymous user when one already exits
            //Otherwise asks Firebase top create an anonymous user
            //return the users unique ID
            //Returns the error safely if authentication fails
        }
    }

    private fun savedPlacesCollection() =
        firestore.collection("users").document(
            auth.currentUser?.uid
                ?: error("User is not signed in")
        ).collection("savedPlaces")
    //Each anonymous user can have their own saved hospital

    //This is the Firestone write fun
    suspend fun savePlace(place: SafePlace): Result<Unit> {
        return try {
            savedPlacesCollection().document(place.id).set(place).await()
            Result.success(Unit)

        } catch
            (error: Exception) {
            Result.failure(error)
        }
    }
    //This writes one safePlace to users/userId/savedPlaces/placeId.
//Using place.id as the document ID prevents the same hospital from being saved repeatedly as separate document.

   //This is the firestone read function
    suspend fun getSavedPlaces():
            Result<List<SafePlace>>{
        return try{
            val snapshot = savedPlacesCollection() .get() .await()
            val places = snapshot.toObjects (SafePlace::class.java)
            Result.success(places)
        }
        catch (error: Exception){
            Result.failure(error)
        }

    }
       //This reads all documents in the current user's savedPlaces collection
    //Converts each firestore document back into a SafePlace
    //Returns either the list or the error

// This deletes only the selected document from the sign in users saved places
suspend fun deletePlace(placeId: String):
        Result<Unit> {
    return try{
        savedPlacesCollection()
            .document()
            .delete()
            .await()
        Result.success(Unit)
    }
    catch (error: Exception) {
        Result.failure(error)
    }

}
    //This describes how the data moves through the app
    // Bridge : Large Geoapify response - simple SafePlace - Firestore
    //Geoapify returns a large nested response (json). The repository extract only
    // the fields my application needs
    //and maps each results into a simpler SafePlace object. The same SafePlace model is then
    //used by the UI and stored in Firestore.
    suspend fun getNearbyPlaces(
        category: String,
        latitude: Double,
        longitude: Double
    ): Result<List<SafePlace>> {
        return try {
            val filter = "circle:$longitude,$latitude,5000"
            val bias = "proximity:$longitude,$latitude"

            val response = api.getNearbyPlaces(
                categories = category,
                filter = filter,
                bias = bias,
                apiKey = BuildConfig.GEOAPIFY_API_KEY
            )

            val places = response.features.mapNotNull { feature ->
                val coordinates = feature.geometry.coordinates
                val name = feature.properties.name

                if (name == null || coordinates.size < 2) {
                    null
                } else {
                    SafePlace(
                        id = feature.properties.place_id.orEmpty(),
                        name = name,
                        address = feature.properties.formatted.orEmpty(),
                        category = category,
                        longitude = coordinates[0],
                        latitude = coordinates[1],
                        distance = feature.properties.distance ?: 0
                    )
                }
            }

            Result.success(places)
        } catch (error: Exception) {
            Result.failure(error)
        }
    }
    suspend fun getNearbyHospitals(
        latitude: Double,
        longitude: Double,
        radiusMetres: Int = 5000
    ): GeoapifyResponse {
        val filter = "circle:$longitude,$latitude,$radiusMetres"
        val bias = "proximity:$longitude,$latitude"
        return RetrofitInstance.apiService.getNearbyPlaces(
            "healthcare.hospital",
            filter = filter,
            bias = bias,
            apiKey = BuildConfig.GEOAPIFY_API_KEY
        )
    }

}
