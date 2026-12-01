package com.sta.holocron.ui.universo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sta.holocron.data.model.PaginaRecursos
import com.sta.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

open class CatalogoViewModel<T>(
    private val obtenerPagina: suspend (Int) -> Result<PaginaRecursos<T>>,
    private val buscarRecursos: suspend (String) -> Result<List<T>>,
    private val obtenerDetalle: suspend (Int) -> Result<T>,
    private val identificar: (T) -> Int,
) : ViewModel() {
    private val _uiState = MutableStateFlow<CatalogoUiState<T>>(CatalogoUiState.Loading)
    val uiState: StateFlow<CatalogoUiState<T>> = _uiState.asStateFlow()

    private val _detalleState = MutableStateFlow<DetalleCatalogoUiState<T>>(DetalleCatalogoUiState.Idle)
    val detalleState: StateFlow<DetalleCatalogoUiState<T>> = _detalleState.asStateFlow()

    private var paginaActual = 1
    private var consultaActual = ""
    private var versionOperacion = 0L
    private var trabajoPrincipal: Job? = null
    private var trabajoPaginacion: Job? = null
    private var ultimoId: Int? = null
    private var operacionFallida: OperacionFallida? = null

    fun cargarInicial() {
        if (trabajoPrincipal == null && _uiState.value == CatalogoUiState.Loading) {
            cargarPrimeraPagina()
        }
    }

    fun buscar(texto: String) {
        val consulta = texto.trim()
        if (consulta.isBlank()) cargarPrimeraPagina() else ejecutarBusqueda(consulta)
    }

    fun cargarMas() {
        val estado = _uiState.value as? CatalogoUiState.Success<T> ?: return
        if (!estado.hayMas || estado.cargandoMas || consultaActual.isNotBlank()) return

        val paginaSiguiente = paginaActual + 1
        val version = versionOperacion
        _uiState.value = estado.copy(cargandoMas = true, errorPaginacion = null)
        trabajoPaginacion = viewModelScope.launch {
            obtenerPagina(paginaSiguiente).fold(
                onSuccess = { pagina ->
                    if (version != versionOperacion) return@fold
                    val vigente = _uiState.value as? CatalogoUiState.Success<T> ?: return@fold
                    paginaActual = paginaSiguiente
                    operacionFallida = null
                    _uiState.value = vigente.copy(
                        elementos = (vigente.elementos + pagina.elementos).distinctBy(identificar),
                        hayMas = pagina.hayMas,
                        cargandoMas = false,
                        errorPaginacion = null,
                    )
                },
                onFailure = { error ->
                    if (version != versionOperacion) return@fold
                    val vigente = _uiState.value as? CatalogoUiState.Success<T> ?: return@fold
                    operacionFallida = OperacionFallida.Paginacion
                    _uiState.value = vigente.copy(
                        cargandoMas = false,
                        errorPaginacion = error.aMensajeUsuario(),
                    )
                },
            )
        }
    }

    fun cargarDetalle(id: Int) {
        val actual = _detalleState.value as? DetalleCatalogoUiState.Success<T>
        if (actual?.id == id) return
        ultimoId = id
        _detalleState.value = DetalleCatalogoUiState.Loading
        viewModelScope.launch {
            obtenerDetalle(id).fold(
                onSuccess = { _detalleState.value = DetalleCatalogoUiState.Success(id, it) },
                onFailure = { _detalleState.value = DetalleCatalogoUiState.Error(it.aMensajeUsuario()) },
            )
        }
    }

    fun reintentar() {
        when (val fallida = operacionFallida) {
            is OperacionFallida.Busqueda -> ejecutarBusqueda(fallida.consulta)
            OperacionFallida.Paginacion -> cargarMas()
            OperacionFallida.PrimeraPagina, null -> cargarPrimeraPagina()
        }
    }

    fun reintentarDetalle() {
        ultimoId?.let { id ->
            _detalleState.value = DetalleCatalogoUiState.Idle
            cargarDetalle(id)
        }
    }

    private fun cargarPrimeraPagina() {
        iniciarOperacion()
        val version = versionOperacion
        consultaActual = ""
        paginaActual = 1
        _uiState.value = CatalogoUiState.Loading
        trabajoPrincipal = viewModelScope.launch {
            obtenerPagina(1).fold(
                onSuccess = { pagina ->
                    if (version != versionOperacion) return@fold
                    operacionFallida = null
                    _uiState.value = if (pagina.elementos.isEmpty()) {
                        CatalogoUiState.Empty("")
                    } else {
                        CatalogoUiState.Success(pagina.elementos.distinctBy(identificar), pagina.hayMas)
                    }
                },
                onFailure = { error ->
                    if (version != versionOperacion) return@fold
                    operacionFallida = OperacionFallida.PrimeraPagina
                    _uiState.value = CatalogoUiState.Error(error.aMensajeUsuario())
                },
            )
        }
    }

    private fun ejecutarBusqueda(consulta: String) {
        iniciarOperacion()
        val version = versionOperacion
        consultaActual = consulta
        _uiState.value = CatalogoUiState.Loading
        trabajoPrincipal = viewModelScope.launch {
            buscarRecursos(consulta).fold(
                onSuccess = { elementos ->
                    if (version != versionOperacion) return@fold
                    operacionFallida = null
                    _uiState.value = if (elementos.isEmpty()) {
                        CatalogoUiState.Empty(consulta)
                    } else {
                        CatalogoUiState.Success(elementos.distinctBy(identificar), false)
                    }
                },
                onFailure = { error ->
                    if (version != versionOperacion) return@fold
                    operacionFallida = OperacionFallida.Busqueda(consulta)
                    _uiState.value = CatalogoUiState.Error(error.aMensajeUsuario())
                },
            )
        }
    }

    private fun iniciarOperacion() {
        versionOperacion += 1
        trabajoPrincipal?.cancel()
        trabajoPaginacion?.cancel()
    }

    private sealed interface OperacionFallida {
        data object PrimeraPagina : OperacionFallida
        data object Paginacion : OperacionFallida
        data class Busqueda(val consulta: String) : OperacionFallida
    }
}
