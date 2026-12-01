package com.sta.holocron.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sta.holocron.HolocronApp
import com.sta.holocron.data.repository.StarWarsDataSource
import com.sta.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetalleViewModel(
    private val repository: StarWarsDataSource,
) : ViewModel() {
    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private var ultimoIdSolicitado: Int? = null
    private var versionSolicitud = 0L
    private var trabajo: Job? = null

    fun cargar(id: Int) {
        if (ultimoIdSolicitado == id) return
        cargarInterno(id)
    }

    fun reintentar() {
        ultimoIdSolicitado?.let(::cargarInterno)
    }

    private fun cargarInterno(id: Int) {
        ultimoIdSolicitado = id
        versionSolicitud += 1
        val version = versionSolicitud
        trabajo?.cancel()
        _uiState.value = DetalleUiState.Loading

        trabajo = viewModelScope.launch {
            repository.obtenerDetalle(id).fold(
                onSuccess = { detalle ->
                    if (version == versionSolicitud) {
                        _uiState.value = DetalleUiState.Success(detalle)
                    }
                },
                onFailure = { error ->
                    if (version == versionSolicitud) {
                        _uiState.value = DetalleUiState.Error(error.aMensajeUsuario())
                    }
                },
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as HolocronApp
                DetalleViewModel(app.container.repository)
            }
        }
    }
}
