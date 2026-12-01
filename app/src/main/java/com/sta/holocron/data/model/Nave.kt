package com.sta.holocron.data.model

data class Nave(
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
    val hiperimpulsor: String?,
    val mglt: String?,
    val pilotosIds: List<Int>,
    val peliculasIds: List<Int>,
)
