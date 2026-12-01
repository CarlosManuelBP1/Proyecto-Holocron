package com.sta.holocron.data.model

data class DetallePersonaje(
    val id: Int,
    val nombre: String,
    val alturaCm: Int?,
    val masaKg: Double?,
    val anioNacimiento: String,
    val genero: String,
    val planetaNatal: String,
    val peliculas: List<String>,
    val peliculasIds: List<Int> = emptyList(),
    val planetaNatalId: Int? = null,
    val especiesIds: List<Int> = emptyList(),
    val vehiculosIds: List<Int> = emptyList(),
    val navesIds: List<Int> = emptyList(),
)
