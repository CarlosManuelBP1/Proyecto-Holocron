package com.sta.holocron.ui.peliculas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sta.holocron.HolocronApp
import com.sta.holocron.data.repository.StarWarsDataSource
import com.sta.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PeliculasViewModel(
    private val repository: StarWarsDataSource,
) : ViewModel() {
    private val _uiState = MutableStateFlow<PeliculasUiState>(PeliculasUiState.Loading)
    val uiState: StateFlow<PeliculasUiState> = _uiState.asStateFlow()

    init {
        cargarPeliculas()
    }

    fun reintentar() {
        cargarPeliculas()
    }

    private fun cargarPeliculas() {
        _uiState.value = PeliculasUiState.Loading
        viewModelScope.launch {
            _uiState.value = repository.obtenerPeliculas().fold(
                onSuccess = PeliculasUiState::Success,
                onFailure = { PeliculasUiState.Error(it.aMensajeUsuario()) },
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as HolocronApp
                PeliculasViewModel(app.container.repository)
            }
        }
    }
}
