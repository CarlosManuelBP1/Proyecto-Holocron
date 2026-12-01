package com.sta.holocron.data.model

data class Especie(
    val id: Int,
    val nombre: String,
    val clasificacion: String?,
    val designacion: String?,
    val alturaPromedio: String?,
    val esperanzaVida: String?,
    val idioma: String?,
    val coloresPiel: String?,
    val coloresCabello: String?,
    val coloresOjos: String?,
    val planetaOrigenId: Int?,
    val personajesIds: List<Int>,
    val peliculasIds: List<Int>,
)
