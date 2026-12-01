package com.sta.holocron.ui.planetas

import com.sta.holocron.data.model.PaginaRecursos
import com.sta.holocron.data.model.Planeta
import com.sta.holocron.data.repository.PlanetasDataSource
import com.sta.holocron.ui.MainDispatcherRule
import com.sta.holocron.ui.universo.CatalogoUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlanetasViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `carga y pagina sin duplicar ids`() = runTest {
        val viewModel = PlanetasViewModel(FakePlanetas())
        viewModel.cargarInicial()
        advanceUntilIdle()
        viewModel.cargarMas()
        viewModel.cargarMas()
        advanceUntilIdle()

        val estado = viewModel.uiState.value as CatalogoUiState.Success
        assertEquals(listOf(1, 2, 3), estado.elementos.map { it.id })
        assertFalse(estado.hayMas)
    }

    @Test
    fun `busqueda vacia produce estado Empty`() = runTest {
        val viewModel = PlanetasViewModel(FakePlanetas())
        viewModel.buscar("xyz")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is CatalogoUiState.Empty)
    }

    @Test
    fun `error conserva mensaje recuperable`() = runTest {
        val viewModel = PlanetasViewModel(FakePlanetas(fallar = true))
        viewModel.cargarInicial()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is CatalogoUiState.Error)
    }

    private class FakePlanetas(private val fallar: Boolean = false) : PlanetasDataSource {
        override suspend fun obtenerPlanetas(pagina: Int): Result<PaginaRecursos<Planeta>> {
            if (fallar) return Result.failure(java.io.IOException("Sin red"))
            return if (pagina == 1) Result.success(PaginaRecursos(listOf(planeta(1), planeta(2)), true))
            else Result.success(PaginaRecursos(listOf(planeta(2), planeta(3)), false))
        }

        override suspend fun buscarPlanetas(texto: String): Result<List<Planeta>> =
            Result.success(if (texto == "tato") listOf(planeta(1)) else emptyList())

        override suspend fun obtenerPlaneta(id: Int): Result<Planeta> = Result.success(planeta(id))

        private fun planeta(id: Int) = Planeta(
            id, "Planeta $id", "árido", "desierto", "1,000", "1 standard", "100", "300", "24",
            emptyList(), emptyList(),
        )
    }
}
