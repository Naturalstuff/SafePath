package com.example.finalproject_fall26.data.remote.model

data class GeoapifyResponse(
    val features: List<PlaceFeature> = emptyList())
data class PlaceFeature(
    val properties: PlaceProperties,
    val geometry: PlaceGeometry)
data class PlaceProperties(
    val name: String? = null,
    val formatted: String? = null,
    val address: String? = null,
    val categories: List<String> = emptyList(),
    val distance: Int? = null,
    val place_id: String? = null,
    val lat: Double? = null,
    val lon: Double? = null)
data class PlaceGeometry(
    val coordinates: List<Double> = emptyList())