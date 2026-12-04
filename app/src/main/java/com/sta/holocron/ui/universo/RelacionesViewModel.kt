package com.sta.holocron.ui.universo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sta.holocron.HolocronApp
import com.sta.holocron.data.model.ClaveRecurso
import com.sta.holocron.data.model.ReferenciaRecurso
import com.sta.holocron.data.repository.NombresRecursosDataSource
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface NombreRecursoUiState {
    data object Loading : NombreRecursoUiState
    data class Success(val nombre: String) : NombreRecursoUiState
    data object Error : NombreRecursoUiState
}

class RelacionesViewModel(
    private val repository: NombresRecursosDataSource,
) : ViewModel() {
    private val _uiState = MutableStateFlow<Map<ClaveRecurso, NombreRecursoUiState>>(emptyMap())
    val uiState: StateFlow<Map<ClaveRecurso, NombreRecursoUiState>> = _uiState.asStateFlow()

    fun cargar(referencias: List<ReferenciaRecurso>) {
        val pendientes = referencias.distinctBy(ReferenciaRecurso::clave).filter { referencia ->
            _uiState.value[referencia.clave] == null
        }
        if (pendientes.isEmpty()) return
        _uiState.update { actual -> actual + pendientes.associate { it.clave to NombreRecursoUiState.Loading } }
        viewModelScope.launch {
            coroutineScope {
                pendientes.map { referencia -> async { resolver(referencia, false) } }.awaitAll()
            }
        }
    }

    fun reintentar(referencia: ReferenciaRecurso) {
        _uiState.update { it + (referencia.clave to NombreRecursoUiState.Loading) }
        viewModelScope.launch { resolver(referencia, true) }
    }

    private suspend fun resolver(referencia: ReferenciaRecurso, forzar: Boolean) {
        val estado = repository.resolverNombre(referencia, forzar).fold(
            onSuccess = NombreRecursoUiState::Success,
            onFailure = { NombreRecursoUiState.Error },
        )
        _uiState.update { it + (referencia.clave to estado) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                RelacionesViewModel(app.container.nombresRepository)
            }
        }
    }
}
