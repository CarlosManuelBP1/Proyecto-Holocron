package com.sta.holocron.ui

import com.sta.holocron.data.remote.StarWarsApiService
import com.sta.holocron.data.remote.dto.PageDto
import com.sta.holocron.data.remote.dto.PeliculaDto
import com.sta.holocron.data.remote.dto.PersonajeDto
import com.sta.holocron.data.remote.dto.PlanetaDto
import com.sta.holocron.data.model.ReferenciaRecurso
import com.sta.holocron.data.model.TipoRecurso
import com.sta.holocron.data.repository.StarWarsRepository
import com.sta.holocron.ui.detalle.DetalleUiState
import com.sta.holocron.ui.detalle.DetalleViewModel
import com.sta.holocron.ui.peliculas.PeliculasUiState
import com.sta.holocron.ui.peliculas.PeliculasViewModel
import com.sta.holocron.ui.personajes.PersonajesUiState
import com.sta.holocron.ui.personajes.PersonajesViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `paginacion evita duplicados y solicitudes simultaneas`() = runTest {
        val api = FakeApi()
        val viewModel = PersonajesViewModel(StarWarsRepository(api))
        advanceUntilIdle()

        viewModel.cargarMas()
        viewModel.cargarMas()
        advanceUntilIdle()

        val estado = viewModel.uiState.value as PersonajesUiState.Success
        assertEquals(listOf(1, 2, 3), estado.personajes.map { it.id })
        assertFalse(estado.hayMas)
        assertEquals(1, api.solicitudesPagina2)
    }

    @Test
    fun `error al paginar conserva la lista y reintento agrega la pagina`() = runTest {
        val api = FakeApi(fallarPagina2UnaVez = true)
        val viewModel = PersonajesViewModel(StarWarsRepository(api))
        advanceUntilIdle()

        viewModel.cargarMas()
        advanceUntilIdle()

        val conError = viewModel.uiState.value as PersonajesUiState.Success
        assertEquals(listOf(1, 2), conError.personajes.map { it.id })
        assertTrue(conError.errorPaginacion != null)

        viewModel.reintentar()
        advanceUntilIdle()

        val recuperado = viewModel.uiState.value as PersonajesUiState.Success
        assertEquals(listOf(1, 2, 3), recuperado.personajes.map { it.id })
        assertEquals(null, recuperado.errorPaginacion)
    }

    @Test
    fun `busqueda vacia muestra Empty y limpiar restaura la lista`() = runTest {
        val api = FakeApi()
        val viewModel = PersonajesViewModel(StarWarsRepository(api))
        advanceUntilIdle()

        viewModel.buscar("xyz")
        advanceUntilIdle()
        assertEquals(PersonajesUiState.Empty("xyz"), viewModel.uiState.value)

        viewModel.buscar("   ")
        advanceUntilIdle()
        val restaurado = viewModel.uiState.value as PersonajesUiState.Success
        assertEquals(listOf(1, 2), restaurado.personajes.map { it.id })
    }

    @Test
    fun `respuesta de busqueda antigua no reemplaza la reciente`() = runTest {
        val api = FakeApi()
        val viewModel = PersonajesViewModel(StarWarsRepository(api))
        advanceUntilIdle()

        viewModel.buscar("lenta")
        advanceTimeBy(1)
        viewModel.buscar("sky")
        advanceUntilIdle()

        val estado = viewModel.uiState.value as PersonajesUiState.Success
        assertEquals(listOf("Luke Skywalker"), estado.personajes.map { it.nombre })
    }

    @Test
    fun `detalle no duplica carga y reintento si la fuerza`() = runTest {
        val api = FakeApi()
        val viewModel = DetalleViewModel(StarWarsRepository(api))

        viewModel.cargar(1)
        viewModel.cargar(1)
        advanceUntilIdle()
        viewModel.cargar(1)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is DetalleUiState.Success)
        assertEquals(1, api.solicitudesDetalle)

        viewModel.reintentar()
        advanceUntilIdle()
        assertEquals(2, api.solicitudesDetalle)
    }

    @Test
    fun `peliculas se exponen ordenadas por episodio`() = runTest {
        val viewModel = PeliculasViewModel(StarWarsRepository(FakeApi()))
        viewModel.cargarPeliculas()
        advanceUntilIdle()

        val estado = viewModel.uiState.value as PeliculasUiState.Success
        assertEquals(listOf(1, 4, 6), estado.peliculas.map { it.episodio })
    }

    @Test
    fun `peliculas relacionadas se filtran por ids y conservan el orden`() = runTest {
        val viewModel = PeliculasViewModel(StarWarsRepository(FakeApi()))
        viewModel.cargarPeliculas(setOf(6, 1))
        advanceUntilIdle()

        val estado = viewModel.uiState.value as PeliculasUiState.Success
        assertEquals(listOf(1, 6), estado.peliculas.map { it.episodio })
    }

    @Test
    fun `listado alimenta cache y evita pedir detalle para resolver nombre`() = runTest {
        val api = FakeApi()
        val repository = StarWarsRepository(api)
        repository.obtenerPersonajes(1)

        val nombre = repository.resolverNombre(ReferenciaRecurso(TipoRecurso.PERSONA, 1))

        assertEquals("Luke", nombre.getOrThrow())
        assertEquals(0, api.solicitudesDetalle)
    }

    @Test
    fun `fallo de pelicula relacionada no bloquea el detalle principal`() = runTest {
        val repository = StarWarsRepository(FakeApi(fallarPelicula = true))

        val detalle = repository.obtenerDetalle(1).getOrThrow()

        assertEquals("Luke Skywalker", detalle.nombre)
        assertEquals(listOf(""), detalle.peliculas)
        assertEquals(listOf(1), detalle.peliculasIds)
    }

    private class FakeApi(
        private var fallarPagina2UnaVez: Boolean = false,
        private val fallarPelicula: Boolean = false,
    ) : StarWarsApiService {
        var solicitudesPagina2 = 0
        var solicitudesDetalle = 0

        override suspend fun getPersonajes(page: Int): PageDto<PersonajeDto> = when (page) {
            1 -> pagina(
                personajes = listOf(personaje(1, "Luke"), personaje(2, "C-3PO")),
                next = "https://swapi.dev/api/people/?page=2",
            )
            else -> {
                solicitudesPagina2 += 1
                if (fallarPagina2UnaVez) {
                    fallarPagina2UnaVez = false
                    throw java.io.IOException("Sin red")
                }
                pagina(listOf(personaje(2, "C-3PO"), personaje(3, "R2-D2")))
            }
        }

        override suspend fun buscarPersonajes(texto: String): PageDto<PersonajeDto> {
            if (texto == "lenta") delay(1_000) else delay(10)
            val resultados = when (texto) {
                "sky" -> listOf(personaje(1, "Luke Skywalker"))
                "lenta" -> listOf(personaje(4, "Resultado antiguo"))
                else -> emptyList()
            }
            return pagina(resultados)
        }

        override suspend fun getPersonaje(id: Int): PersonajeDto {
            solicitudesDetalle += 1
            return personaje(id, "Luke Skywalker").copy(
                homeworld = "https://swapi.dev/api/planets/1/",
                films = listOf("https://swapi.dev/api/films/1/"),
            )
        }

        override suspend fun getPlaneta(id: Int): PlanetaDto = PlanetaDto(
            name = "Tatooine",
            climate = "arid",
            population = "200000",
            url = "https://swapi.dev/api/planets/$id/",
        )

        override suspend fun getPeliculas(): PageDto<PeliculaDto> = PageDto(
            count = 3,
            next = null,
            previous = null,
            results = listOf(pelicula(6), pelicula(1), pelicula(4)),
        )

        override suspend fun getPelicula(id: Int): PeliculaDto {
            if (fallarPelicula) throw java.io.IOException("Película no disponible")
            return pelicula(id)
        }

        override suspend fun getPlanetas(page: Int) = error("No usado")
        override suspend fun buscarPlanetas(texto: String) = error("No usado")
        override suspend fun getNaves(page: Int) = error("No usado")
        override suspend fun buscarNaves(texto: String) = error("No usado")
        override suspend fun getNave(id: Int) = error("No usado")
        override suspend fun getVehiculos(page: Int) = error("No usado")
        override suspend fun buscarVehiculos(texto: String) = error("No usado")
        override suspend fun getVehiculo(id: Int) = error("No usado")
        override suspend fun getEspecies(page: Int) = error("No usado")
        override suspend fun buscarEspecies(texto: String) = error("No usado")
        override suspend fun getEspecie(id: Int) = error("No usado")

        private fun pagina(
            personajes: List<PersonajeDto>,
            next: String? = null,
        ) = PageDto(
            count = personajes.size,
            next = next,
            previous = null,
            results = personajes,
        )

        private fun personaje(id: Int, nombre: String) = PersonajeDto(
            name = nombre,
            height = "172",
            mass = "77",
            birthYear = "19BBY",
            gender = "male",
            homeworld = "https://swapi.dev/api/planets/1/",
            films = emptyList(),
            url = "https://swapi.dev/api/people/$id/",
        )

        private fun pelicula(episodio: Int) = PeliculaDto(
            title = "Episodio $episodio",
            episodeId = episodio,
            director = "Director",
            releaseDate = "2000-01-01",
            url = "https://swapi.dev/api/films/$episodio/",
        )
    }
}
