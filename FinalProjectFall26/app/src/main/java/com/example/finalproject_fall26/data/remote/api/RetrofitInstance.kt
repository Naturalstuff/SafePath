package com.example.finalproject_fall26.data.remote.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Reusable Retrofit configuration instance.
 *
 * Students should update the BASE_URL to point to their approved REST API
 * and create their own API service interfaces and response data classes in Milestone 1.
 */
object RetrofitInstance {
    private const val BASE_URL = "https://api.geoapify.com/" // TODO: Replace with your approved API base URL

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
val apiService: GeoapifyApiService by lazy {
    retrofit.create(GeoapifyApiService::class.java)
}
    // Example API service lazy property placeholder:
    // val apiService: MyApiService by lazy {
    //     retrofit.create(MyApiService::class.java)
    // }
}
