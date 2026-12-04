package com.sta.holocron.ui.personajes

import com.sta.holocron.data.model.DetallePersonaje
import com.sta.holocron.data.model.PaginaPersonajes
import com.sta.holocron.data.model.Pelicula
import com.sta.holocron.data.model.Personaje
import com.sta.holocron.data.repository.StarWarsDataSource

class FakeRepository(
    resultadosPaginas: List<Result<PaginaPersonajes>> = listOf(
        Result.success(PaginaPersonajes(emptyList(), hayMas = false)),
    ),
    var resultadoBusqueda: Result<List<Personaje>> = Result.success(emptyList()),
) : StarWarsDataSource {
    private val resultadosPaginasPendientes = resultadosPaginas.toMutableList()
    private var ultimoResultadoPagina = resultadosPaginas.last()

    var solicitudesPersonajes = 0
        private set

    override suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> {
        solicitudesPersonajes += 1
        if (resultadosPaginasPendientes.isNotEmpty()) {
            ultimoResultadoPagina = resultadosPaginasPendientes.removeAt(0)
        }
        return ultimoResultadoPagina
    }

    override suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> =
        resultadoBusqueda

    override suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> =
        Result.failure(UnsupportedOperationException("Detalle no configurado en FakeRepository"))

    override suspend fun obtenerPeliculas(ids: Set<Int>?): Result<List<Pelicula>> =
        Result.failure(UnsupportedOperationException("Películas no configuradas en FakeRepository"))
}
