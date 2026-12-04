package com.sta.holocron.data.repository

import com.sta.holocron.data.model.DetallePersonaje
import com.sta.holocron.data.model.PaginaPersonajes
import com.sta.holocron.data.model.Pelicula
import com.sta.holocron.data.model.Personaje

interface StarWarsDataSource {
    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes>
    suspend fun buscarPersonajes(texto: String): Result<List<Personaje>>
    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje>
    suspend fun obtenerPeliculas(ids: Set<Int>? = null): Result<List<Pelicula>>
}
