package com.sta.holocron.data.remote.dto

data class PlanetaDto(
    val name: String,
    @com.google.gson.annotations.SerializedName("rotation_period") val rotationPeriod: String = "unknown",
    @com.google.gson.annotations.SerializedName("orbital_period") val orbitalPeriod: String = "unknown",
    val diameter: String = "unknown",
    val climate: String,
    val gravity: String = "unknown",
    val terrain: String = "unknown",
    @com.google.gson.annotations.SerializedName("surface_water") val surfaceWater: String = "unknown",
    val population: String,
    val residents: List<String> = emptyList(),
    val films: List<String> = emptyList(),
    val url: String,
)
