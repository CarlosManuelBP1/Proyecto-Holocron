package com.sta.holocron.ui.universo

import com.sta.holocron.data.model.ReferenciaRecurso
import com.sta.holocron.data.model.TipoRecurso
import com.sta.holocron.data.repository.NombresRecursosDataSource
import com.sta.holocron.ui.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RelacionesViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `un fallo parcial no oculta los nombres exitosos`() = runTest {
        val viewModel = RelacionesViewModel(FakeNombres())
        val luke = ReferenciaRecurso(TipoRecurso.PERSONA, 1)
        val fallida = ReferenciaRecurso(TipoRecurso.PERSONA, 2)

        viewModel.cargar(listOf(luke, fallida))
        advanceUntilIdle()

        assertEquals(NombreRecursoUiState.Success("Luke Skywalker"), viewModel.uiState.value[luke.clave])
        assertTrue(viewModel.uiState.value[fallida.clave] is NombreRecursoUiState.Error)
    }

    @Test
    fun `reintento recupera un nombre fallido`() = runTest {
        val repository = FakeNombres()
        val viewModel = RelacionesViewModel(repository)
        val referencia = ReferenciaRecurso(TipoRecurso.PERSONA, 2)
        viewModel.cargar(listOf(referencia))
        advanceUntilIdle()

        repository.permitirReintento = true
        viewModel.reintentar(referencia)
        advanceUntilIdle()

        assertEquals(NombreRecursoUiState.Success("C-3PO"), viewModel.uiState.value[referencia.clave])
    }

    private class FakeNombres : NombresRecursosDataSource {
        var permitirReintento = false
        override suspend fun resolverNombre(referencia: ReferenciaRecurso, forzar: Boolean): Result<String> =
            when (referencia.id) {
                1 -> Result.success("Luke Skywalker")
                2 -> if (permitirReintento && forzar) Result.success("C-3PO") else Result.failure(Exception("Fallo"))
                else -> Result.failure(Exception("No existe"))
            }
    }
}
