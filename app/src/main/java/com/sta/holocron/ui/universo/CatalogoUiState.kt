package com.sta.holocron.ui.universo

sealed interface CatalogoUiState<out T> {
    data object Loading : CatalogoUiState<Nothing>
    data class Success<T>(
        val elementos: List<T>,
        val hayMas: Boolean,
        val cargandoMas: Boolean = false,
        val errorPaginacion: String? = null,
    ) : CatalogoUiState<T>
    data class Empty(val consulta: String) : CatalogoUiState<Nothing>
    data class Error(val mensaje: String) : CatalogoUiState<Nothing>
}

sealed interface DetalleCatalogoUiState<out T> {
    data object Idle : DetalleCatalogoUiState<Nothing>
    data object Loading : DetalleCatalogoUiState<Nothing>
    data class Success<T>(val id: Int, val elemento: T) : DetalleCatalogoUiState<T>
    data class Error(val mensaje: String) : DetalleCatalogoUiState<Nothing>
}
