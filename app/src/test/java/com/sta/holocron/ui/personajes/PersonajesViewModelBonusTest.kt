package com.sta.holocron.ui.personajes

import com.sta.holocron.data.model.PaginaPersonajes
import com.sta.holocron.data.model.Personaje
import com.sta.holocron.ui.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PersonajesViewModelBonusTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `carga inicial exitosa publica Success`() = runTest {
        val luke = Personaje(1, "Luke Skywalker", "male")
        val repository = FakeRepository(
            resultadosPaginas = listOf(
                Result.success(PaginaPersonajes(listOf(luke), hayMas = false)),
            ),
        )

        val viewModel = PersonajesViewModel(repository)
        advanceUntilIdle()

        val estado = viewModel.uiState.value as PersonajesUiState.Success
        assertEquals(listOf(luke), estado.personajes)
        assertEquals(1, repository.solicitudesPersonajes)
    }

    @Test
    fun `busqueda sin coincidencias publica Empty`() = runTest {
        val repository = FakeRepository(
            resultadosPaginas = listOf(
                Result.success(PaginaPersonajes(emptyList(), hayMas = false)),
            ),
            resultadoBusqueda = Result.success(emptyList()),
        )
        val viewModel = PersonajesViewModel(repository)
        advanceUntilIdle()

        viewModel.buscar("xyz")
        advanceUntilIdle()

        assertEquals(PersonajesUiState.Empty("xyz"), viewModel.uiState.value)
    }

    @Test
    fun `fallo inicial publica Error amigable`() = runTest {
        val repository = FakeRepository(
            resultadosPaginas = listOf(Result.failure(IOException("Sin red"))),
        )

        val viewModel = PersonajesViewModel(repository)
        advanceUntilIdle()

        val estado = viewModel.uiState.value as PersonajesUiState.Error
        assertTrue(estado.mensaje.contains("Sin conexión"))
    }

    @Test
    fun `reintentar despues de error publica Success`() = runTest {
        val luke = Personaje(1, "Luke Skywalker", "male")
        val repository = FakeRepository(
            resultadosPaginas = listOf(
                Result.failure(IOException("Sin red")),
                Result.success(PaginaPersonajes(listOf(luke), hayMas = false)),
            ),
        )
        val viewModel = PersonajesViewModel(repository)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is PersonajesUiState.Error)

        viewModel.reintentar()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is PersonajesUiState.Success)
        assertEquals(2, repository.solicitudesPersonajes)
    }
}
