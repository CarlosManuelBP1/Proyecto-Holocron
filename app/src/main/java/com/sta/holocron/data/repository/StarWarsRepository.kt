package com.sta.holocron.data.repository

import android.util.Log
import com.sta.holocron.data.mapper.idDesdeUrl
import com.sta.holocron.data.mapper.toDetalle
import com.sta.holocron.data.mapper.toEspecie
import com.sta.holocron.data.mapper.toNave
import com.sta.holocron.data.mapper.toPaginaEspecies
import com.sta.holocron.data.mapper.toPaginaNaves
import com.sta.holocron.data.mapper.toPaginaPlanetas
import com.sta.holocron.data.mapper.toPaginaPersonajes
import com.sta.holocron.data.mapper.toPaginaVehiculos
import com.sta.holocron.data.mapper.toPelicula
import com.sta.holocron.data.mapper.toPersonaje
import com.sta.holocron.data.mapper.toPlaneta
import com.sta.holocron.data.mapper.toVehiculo
import com.sta.holocron.data.model.DetallePersonaje
import com.sta.holocron.data.model.Especie
import com.sta.holocron.data.model.Nave
import com.sta.holocron.data.model.PaginaRecursos
import com.sta.holocron.data.model.PaginaPersonajes
import com.sta.holocron.data.model.Pelicula
import com.sta.holocron.data.model.Personaje
import com.sta.holocron.data.model.Planeta
import com.sta.holocron.data.model.Vehiculo
import com.sta.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class StarWarsRepository(
    private val api: StarWarsApiService,
) : StarWarsDataSource, PlanetasDataSource, NavesDataSource, VehiculosDataSource, EspeciesDataSource {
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

    override suspend fun obtenerPlanetas(pagina: Int): Result<PaginaRecursos<Planeta>> = safeCall {
        Log.d("Holocron", "GET planets/?page=$pagina")
        api.getPlanetas(pagina).toPaginaPlanetas()
    }

    override suspend fun buscarPlanetas(texto: String): Result<List<Planeta>> = safeCall {
        Log.d("Holocron", "GET planets/?search=$texto")
        api.buscarPlanetas(texto).results.map { it.toPlaneta() }
    }

    override suspend fun obtenerPlaneta(id: Int): Result<Planeta> = safeCall {
        Log.d("Holocron", "GET planets/$id/")
        api.getPlaneta(id).toPlaneta()
    }

    override suspend fun obtenerNaves(pagina: Int): Result<PaginaRecursos<Nave>> = safeCall {
        Log.d("Holocron", "GET starships/?page=$pagina")
        api.getNaves(pagina).toPaginaNaves()
    }

    override suspend fun buscarNaves(texto: String): Result<List<Nave>> = safeCall {
        Log.d("Holocron", "GET starships/?search=$texto")
        api.buscarNaves(texto).results.map { it.toNave() }
    }

    override suspend fun obtenerNave(id: Int): Result<Nave> = safeCall {
        Log.d("Holocron", "GET starships/$id/")
        api.getNave(id).toNave()
    }

    override suspend fun obtenerVehiculos(pagina: Int): Result<PaginaRecursos<Vehiculo>> = safeCall {
        Log.d("Holocron", "GET vehicles/?page=$pagina")
        api.getVehiculos(pagina).toPaginaVehiculos()
    }

    override suspend fun buscarVehiculos(texto: String): Result<List<Vehiculo>> = safeCall {
        Log.d("Holocron", "GET vehicles/?search=$texto")
        api.buscarVehiculos(texto).results.map { it.toVehiculo() }
    }

    override suspend fun obtenerVehiculo(id: Int): Result<Vehiculo> = safeCall {
        Log.d("Holocron", "GET vehicles/$id/")
        api.getVehiculo(id).toVehiculo()
    }

    override suspend fun obtenerEspecies(pagina: Int): Result<PaginaRecursos<Especie>> = safeCall {
        Log.d("Holocron", "GET species/?page=$pagina")
        api.getEspecies(pagina).toPaginaEspecies()
    }

    override suspend fun buscarEspecies(texto: String): Result<List<Especie>> = safeCall {
        Log.d("Holocron", "GET species/?search=$texto")
        api.buscarEspecies(texto).results.map { it.toEspecie() }
    }

    override suspend fun obtenerEspecie(id: Int): Result<Especie> = safeCall {
        Log.d("Holocron", "GET species/$id/")
        api.getEspecie(id).toEspecie()
    }
}
