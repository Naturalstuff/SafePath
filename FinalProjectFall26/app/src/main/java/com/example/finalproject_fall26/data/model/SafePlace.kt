package com.example.finalproject_fall26.data.model

data class SafePlace(
    val id: String ="",
    val name: String ="",
    val address: String ="",
    val longitude: Double = 0.0,
    val latitude: Double = 0.0,
    val distance: Int =  0,
    val category: String = ""
)