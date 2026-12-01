package com.sta.holocron.data.model

data class Vehiculo(
    val id: Int,
    val nombre: String,
    val modelo: String?,
    val fabricante: String?,
    val clase: String?,
    val longitud: String?,
    val velocidad: String?,
    val tripulacion: String?,
    val pasajeros: String?,
    val capacidadCarga: String?,
    val coste: String?,
    val pilotosIds: List<Int>,
    val peliculasIds: List<Int>,
)
