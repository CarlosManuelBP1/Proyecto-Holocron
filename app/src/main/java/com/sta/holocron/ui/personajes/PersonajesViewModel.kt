package com.sta.holocron.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sta.holocron.HolocronApp
import com.sta.holocron.data.repository.StarWarsRepository
import com.sta.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PersonajesViewModel(
    private val repository: StarWarsRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var ultimaConsulta = ""
    private var operacionActual = 0L
    private var trabajoPrincipal: Job? = null
    private var trabajoPaginacion: Job? = null
    private var operacionFallida: OperacionFallida? = null

    init {
        cargarPrimeraPagina()
    }

    fun cargarMas() {
        val estadoActual = _uiState.value as? PersonajesUiState.Success ?: return
        if (!estadoActual.hayMas || estadoActual.cargandoMas || ultimaConsulta.isNotBlank()) return

        val siguientePagina = paginaActual + 1
        val version = operacionActual
        _uiState.value = estadoActual.copy(
            cargandoMas = true,
            errorPaginacion = null,
        )

        trabajoPaginacion = viewModelScope.launch {
            repository.obtenerPersonajes(siguientePagina).fold(
                onSuccess = { pagina ->
                    if (version != operacionActual) return@fold
                    val estadoVigente = _uiState.value as? PersonajesUiState.Success
                        ?: return@fold
                    paginaActual = siguientePagina
                    operacionFallida = null
                    _uiState.value = estadoVigente.copy(
                        personajes = (estadoVigente.personajes + pagina.personajes)
                            .distinctBy { it.id },
                        hayMas = pagina.hayMas,
                        cargandoMas = false,
                        errorPaginacion = null,
                    )
                },
                onFailure = { error ->
                    if (version != operacionActual) return@fold
                    val estadoVigente = _uiState.value as? PersonajesUiState.Success
                        ?: return@fold
                    operacionFallida = OperacionFallida.Paginacion
                    _uiState.value = estadoVigente.copy(
                        cargandoMas = false,
                        errorPaginacion = error.aMensajeUsuario(),
                    )
                },
            )
        }
    }

    fun buscar(texto: String) {
        val consulta = texto.trim()
        if (consulta.isBlank()) {
            cargarPrimeraPagina()
        } else {
            ejecutarBusqueda(consulta)
        }
    }

    fun reintentar() {
        when (val operacion = operacionFallida) {
            is OperacionFallida.Busqueda -> ejecutarBusqueda(operacion.consulta)
            OperacionFallida.Paginacion -> cargarMas()
            OperacionFallida.PrimeraPagina, null -> cargarPrimeraPagina()
        }
    }

    private fun cargarPrimeraPagina() {
        iniciarOperacionPrincipal()
        val version = operacionActual
        ultimaConsulta = ""
        paginaActual = 1
        _uiState.value = PersonajesUiState.Loading

        trabajoPrincipal = viewModelScope.launch {
            repository.obtenerPersonajes(1).fold(
                onSuccess = { pagina ->
                    if (version != operacionActual) return@fold
                    operacionFallida = null
                    _uiState.value = PersonajesUiState.Success(
                        personajes = pagina.personajes.distinctBy { it.id },
                        hayMas = pagina.hayMas,
                    )
                },
                onFailure = { error ->
                    if (version != operacionActual) return@fold
                    operacionFallida = OperacionFallida.PrimeraPagina
                    _uiState.value = PersonajesUiState.Error(error.aMensajeUsuario())
                },
            )
        }
    }

    private fun ejecutarBusqueda(consulta: String) {
        iniciarOperacionPrincipal()
        val version = operacionActual
        ultimaConsulta = consulta
        _uiState.value = PersonajesUiState.Loading

        trabajoPrincipal = viewModelScope.launch {
            repository.buscarPersonajes(consulta).fold(
                onSuccess = { personajes ->
                    if (version != operacionActual) return@fold
                    operacionFallida = null
                    _uiState.value = if (personajes.isEmpty()) {
                        PersonajesUiState.Empty(consulta)
                    } else {
                        PersonajesUiState.Success(
                            personajes = personajes.distinctBy { it.id },
                            hayMas = false,
                        )
                    }
                },
                onFailure = { error ->
                    if (version != operacionActual) return@fold
                    operacionFallida = OperacionFallida.Busqueda(consulta)
                    _uiState.value = PersonajesUiState.Error(error.aMensajeUsuario())
                },
            )
        }
    }

    private fun iniciarOperacionPrincipal() {
        operacionActual += 1
        trabajoPrincipal?.cancel()
        trabajoPaginacion?.cancel()
    }

    private sealed interface OperacionFallida {
        data object PrimeraPagina : OperacionFallida
        data object Paginacion : OperacionFallida
        data class Busqueda(val consulta: String) : OperacionFallida
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as HolocronApp
                PersonajesViewModel(app.container.repository)
            }
        }
    }
}
