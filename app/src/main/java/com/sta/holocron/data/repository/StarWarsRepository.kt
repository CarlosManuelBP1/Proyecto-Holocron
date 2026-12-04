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
import com.sta.holocron.data.model.ClaveRecurso
import com.sta.holocron.data.model.ReferenciaRecurso
import com.sta.holocron.data.model.TipoRecurso
import com.sta.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class StarWarsRepository(
    private val api: StarWarsApiService,
    private val cacheNombres: CacheNombresRecursos = CacheNombresRecursos(),
) : StarWarsDataSource, PlanetasDataSource, NavesDataSource, VehiculosDataSource, EspeciesDataSource,
    NombresRecursosDataSource {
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

    private suspend fun <T> cargarRelacionSecundaria(block: suspend () -> T): T? =
        try {
            block()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.w("Holocron", "Relación secundaria no disponible", exception)
            null
        }

    override suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = safeCall {
        Log.d("Holocron", "GET people/?page=$pagina")
        api.getPersonajes(pagina).toPaginaPersonajes().also { resultado ->
            resultado.personajes.forEach { registrar(TipoRecurso.PERSONA, it.id, it.nombre) }
        }
    }

    override suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> = safeCall {
        Log.d("Holocron", "GET people/?search=$texto")
        api.buscarPersonajes(texto).results.map { it.toPersonaje() }.also { resultado ->
            resultado.forEach { registrar(TipoRecurso.PERSONA, it.id, it.nombre) }
        }
    }

    override suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        Log.d("Holocron", "Inicio detalle $id: GET people/$id/")
        val inicio = System.currentTimeMillis()
        val personaje = api.getPersonaje(id)

        coroutineScope {
            val planeta = async {
                cargarRelacionSecundaria { api.getPlaneta(personaje.homeworld.idDesdeUrl()) }
            }
            val peliculas = personaje.films.map { url ->
                async { cargarRelacionSecundaria { api.getPelicula(url.idDesdeUrl()) } }
            }
            val planetaDto = planeta.await()
            val detalle = personaje.toDetalle(
                planeta = planetaDto?.name ?: "unknown",
                peliculas = peliculas.awaitAll().map { it?.title.orEmpty() },
            )
            registrar(TipoRecurso.PERSONA, detalle.id, detalle.nombre)
            if (planetaDto != null) {
                detalle.planetaNatalId?.let { registrar(TipoRecurso.PLANETA, it, detalle.planetaNatal) }
            }
            detalle.peliculasIds.zip(detalle.peliculas).forEach { (peliculaId, titulo) ->
                registrar(TipoRecurso.PELICULA, peliculaId, titulo)
            }
            Log.d(
                "Holocron",
                "Detalle $id en ${System.currentTimeMillis() - inicio} ms",
            )
            detalle
        }
    }

    override suspend fun obtenerPeliculas(ids: Set<Int>?): Result<List<Pelicula>> = safeCall {
        val peliculasDto = if (ids == null) {
            Log.d("Holocron", "GET films/")
            api.getPeliculas().results
        } else {
            Log.d("Holocron", "GET films relacionados: ${ids.sorted()}")
            coroutineScope { ids.map { id -> async { api.getPelicula(id) } }.awaitAll() }
        }
        peliculasDto
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
            .also { resultado ->
                resultado.forEach { registrar(TipoRecurso.PELICULA, it.id, it.titulo) }
            }
    }

    override suspend fun obtenerPlanetas(pagina: Int): Result<PaginaRecursos<Planeta>> = safeCall {
        Log.d("Holocron", "GET planets/?page=$pagina")
        api.getPlanetas(pagina).toPaginaPlanetas().also { resultado ->
            resultado.elementos.forEach { registrar(TipoRecurso.PLANETA, it.id, it.nombre) }
        }
    }

    override suspend fun buscarPlanetas(texto: String): Result<List<Planeta>> = safeCall {
        Log.d("Holocron", "GET planets/?search=$texto")
        api.buscarPlanetas(texto).results.map { it.toPlaneta() }.also { resultado ->
            resultado.forEach { registrar(TipoRecurso.PLANETA, it.id, it.nombre) }
        }
    }

    override suspend fun obtenerPlaneta(id: Int): Result<Planeta> = safeCall {
        Log.d("Holocron", "GET planets/$id/")
        api.getPlaneta(id).toPlaneta().also { registrar(TipoRecurso.PLANETA, it.id, it.nombre) }
    }

    override suspend fun obtenerNaves(pagina: Int): Result<PaginaRecursos<Nave>> = safeCall {
        Log.d("Holocron", "GET starships/?page=$pagina")
        api.getNaves(pagina).toPaginaNaves().also { resultado ->
            resultado.elementos.forEach { registrar(TipoRecurso.NAVE, it.id, it.nombre) }
        }
    }

    override suspend fun buscarNaves(texto: String): Result<List<Nave>> = safeCall {
        Log.d("Holocron", "GET starships/?search=$texto")
        api.buscarNaves(texto).results.map { it.toNave() }.also { resultado ->
            resultado.forEach { registrar(TipoRecurso.NAVE, it.id, it.nombre) }
        }
    }

    override suspend fun obtenerNave(id: Int): Result<Nave> = safeCall {
        Log.d("Holocron", "GET starships/$id/")
        api.getNave(id).toNave().also { registrar(TipoRecurso.NAVE, it.id, it.nombre) }
    }

    override suspend fun obtenerVehiculos(pagina: Int): Result<PaginaRecursos<Vehiculo>> = safeCall {
        Log.d("Holocron", "GET vehicles/?page=$pagina")
        api.getVehiculos(pagina).toPaginaVehiculos().also { resultado ->
            resultado.elementos.forEach { registrar(TipoRecurso.VEHICULO, it.id, it.nombre) }
        }
    }

    override suspend fun buscarVehiculos(texto: String): Result<List<Vehiculo>> = safeCall {
        Log.d("Holocron", "GET vehicles/?search=$texto")
        api.buscarVehiculos(texto).results.map { it.toVehiculo() }.also { resultado ->
            resultado.forEach { registrar(TipoRecurso.VEHICULO, it.id, it.nombre) }
        }
    }

    override suspend fun obtenerVehiculo(id: Int): Result<Vehiculo> = safeCall {
        Log.d("Holocron", "GET vehicles/$id/")
        api.getVehiculo(id).toVehiculo().also { registrar(TipoRecurso.VEHICULO, it.id, it.nombre) }
    }

    override suspend fun obtenerEspecies(pagina: Int): Result<PaginaRecursos<Especie>> = safeCall {
        Log.d("Holocron", "GET species/?page=$pagina")
        api.getEspecies(pagina).toPaginaEspecies().also { resultado ->
            resultado.elementos.forEach { registrar(TipoRecurso.ESPECIE, it.id, it.nombre) }
        }
    }

    override suspend fun buscarEspecies(texto: String): Result<List<Especie>> = safeCall {
        Log.d("Holocron", "GET species/?search=$texto")
        api.buscarEspecies(texto).results.map { it.toEspecie() }.also { resultado ->
            resultado.forEach { registrar(TipoRecurso.ESPECIE, it.id, it.nombre) }
        }
    }

    override suspend fun obtenerEspecie(id: Int): Result<Especie> = safeCall {
        Log.d("Holocron", "GET species/$id/")
        api.getEspecie(id).toEspecie().also { registrar(TipoRecurso.ESPECIE, it.id, it.nombre) }
    }

    override suspend fun resolverNombre(
        referencia: ReferenciaRecurso,
        forzar: Boolean,
    ): Result<String> {
        referencia.nombreConocido?.let { registrar(referencia.tipo, referencia.id, it) }
        return cacheNombres.resolver(referencia.clave, forzar) {
            safeCall {
                Log.d("Holocron", "GET nombre ${referencia.tipo}/${referencia.id}")
                when (referencia.tipo) {
                    TipoRecurso.PERSONA -> api.getPersonaje(referencia.id).name
                    TipoRecurso.PLANETA -> api.getPlaneta(referencia.id).name
                    TipoRecurso.ESPECIE -> api.getEspecie(referencia.id).name
                    TipoRecurso.NAVE -> api.getNave(referencia.id).name
                    TipoRecurso.VEHICULO -> api.getVehiculo(referencia.id).name
                    TipoRecurso.PELICULA -> api.getPelicula(referencia.id).title
                }
            }
        }
    }

    private suspend fun registrar(tipo: TipoRecurso, id: Int, nombre: String) {
        cacheNombres.registrar(ClaveRecurso(tipo, id), nombre)
    }
}
