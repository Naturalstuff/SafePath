package com.example.finalproject_fall26.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Query
import com.example.finalproject_fall26.data.remote.model.GeoapifyResponse


interface GeoapifyApiService{
    @GET("v2/places")
    suspend fun
            getNearbyPlaces(
        @Query("categories") categories: String,
        @Query("filter") filter: String,
        @Query("bias") bias: String,
        @Query("limit") limit: Int = 20,
        @Query("apiKey") apiKey: String
    ):
            GeoapifyResponse

}