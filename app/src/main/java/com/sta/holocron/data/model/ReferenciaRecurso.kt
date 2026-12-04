package com.sta.holocron.data.model

enum class TipoRecurso {
    PERSONA,
    PLANETA,
    ESPECIE,
    NAVE,
    VEHICULO,
    PELICULA,
}

data class ClaveRecurso(
    val tipo: TipoRecurso,
    val id: Int,
)

data class ReferenciaRecurso(
    val tipo: TipoRecurso,
    val id: Int,
    val nombreConocido: String? = null,
) {
    val clave: ClaveRecurso = ClaveRecurso(tipo, id)
}
