package com.sta.holocron.data.model

data class PaginaRecursos<T>(
    val elementos: List<T>,
    val hayMas: Boolean,
)
