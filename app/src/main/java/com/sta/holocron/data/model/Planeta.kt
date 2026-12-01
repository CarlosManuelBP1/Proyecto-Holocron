package com.sta.holocron.data.model

data class Planeta(
    val id: Int,
    val nombre: String,
    val clima: String?,
    val terreno: String?,
    val poblacion: String?,
    val gravedad: String?,
    val diametro: String?,
    val periodoOrbital: String?,
    val periodoRotacion: String?,
    val residentesIds: List<Int>,
    val peliculasIds: List<Int>,
)
