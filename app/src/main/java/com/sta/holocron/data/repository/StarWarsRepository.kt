package com.sta.holocron.data.repository

import android.util.Log
import com.sta.holocron.data.mapper.idDesdeUrl
import com.sta.holocron.data.mapper.toDetalle
import com.sta.holocron.data.mapper.toPaginaPersonajes
import com.sta.holocron.data.mapper.toPelicula
import com.sta.holocron.data.mapper.toPersonaje
import com.sta.holocron.data.model.DetallePersonaje
import com.sta.holocron.data.model.PaginaPersonajes
import com.sta.holocron.data.model.Pelicula
import com.sta.holocron.data.model.Personaje
import com.sta.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class StarWarsRepository(
    private val api: StarWarsApiService,
) : StarWarsDataSource {
    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(
                "Holocron",
                "Fallo de red: ${exception::class.simpleName}",
                exception,
            )
            Result.failure(exception)
        }

    override suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = safeCall {
        Log.d("Holocron", "GET people/?page=$pagina")
        api.getPersonajes(pagina).toPaginaPersonajes()
    }

    override suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> = safeCall {
        Log.d("Holocron", "GET people/?search=$texto")
        api.buscarPersonajes(texto).results.map { it.toPersonaje() }
    }

    override suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        Log.d("Holocron", "Inicio detalle $id: GET people/$id/")
        val inicio = System.currentTimeMillis()
        val personaje = api.getPersonaje(id)

        coroutineScope {
            val planeta = async {
                api.getPlaneta(personaje.homeworld.idDesdeUrl())
            }
            val peliculas = personaje.films.map { url ->
                async { api.getPelicula(url.idDesdeUrl()) }
            }
            val detalle = personaje.toDetalle(
                planeta = planeta.await().name,
                peliculas = peliculas.awaitAll().map { it.title },
            )
            Log.d(
                "Holocron",
                "Detalle $id en ${System.currentTimeMillis() - inicio} ms",
            )
            detalle
        }
    }

    override suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        Log.d("Holocron", "GET films/")
        api.getPeliculas()
            .results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }
}
