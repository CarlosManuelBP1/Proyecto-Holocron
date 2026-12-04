package com.sta.holocron.ui.vehiculos

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sta.holocron.data.model.Vehiculo
import com.sta.holocron.data.model.ReferenciaRecurso
import com.sta.holocron.data.model.TipoRecurso
import com.sta.holocron.ui.universo.BloqueDetalle
import com.sta.holocron.ui.universo.CatalogoScreen
import com.sta.holocron.ui.universo.DetalleCatalogoScreen
import com.sta.holocron.ui.universo.TarjetaCatalogo
import com.sta.holocron.ui.universo.SeccionRelaciones
import com.sta.holocron.ui.format.formatearMedidaUniverso
import com.sta.holocron.ui.format.formatearNumeroUniverso
import com.sta.holocron.ui.format.traducirDescripcion

@Composable
fun VehiculosScreen(onVolver: () -> Unit, onDetalle: (Int) -> Unit, viewModel: VehiculosViewModel = viewModel(factory = VehiculosViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargarInicial() }
    CatalogoScreen("Vehículos", state, Vehiculo::id, onVolver, viewModel::buscar, viewModel::cargarMas, viewModel::reintentar) {
        vehiculo -> TarjetaCatalogo(vehiculo.nombre, vehiculo.modelo) { onDetalle(vehiculo.id) }
    }
}

@Composable
fun VehiculoDetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    onPersonaje: (Int) -> Unit,
    onPeliculas: (Set<Int>) -> Unit,
    viewModel: VehiculosViewModel = viewModel(factory = VehiculosViewModel.Factory),
) {
    val state by viewModel.detalleState.collectAsStateWithLifecycle()
    LaunchedEffect(id) { viewModel.cargarDetalle(id) }
    DetalleCatalogoScreen("Detalle del vehículo", state, onVolver, viewModel::reintentarDetalle) {
        Column {
            BloqueDetalle(it.nombre, listOf(
            "Modelo" to it.modelo, "Fabricante" to it.fabricante, "Clase" to traducirDescripcion(it.clase),
            "Longitud" to formatearMedidaUniverso(it.longitud, "m"),
            "Velocidad atmosférica" to formatearMedidaUniverso(it.velocidad, "km/h"),
            "Tripulación" to formatearNumeroUniverso(it.tripulacion),
            "Pasajeros" to formatearNumeroUniverso(it.pasajeros),
            "Capacidad de carga" to formatearMedidaUniverso(it.capacidadCarga, "kg"),
            "Coste" to formatearMedidaUniverso(it.coste, "créditos"),
            ))
            SeccionRelaciones(
                "Pilotos",
                it.pilotosIds.map { piloto -> ReferenciaRecurso(TipoRecurso.PERSONA, piloto) },
                onAbrir = { referencia -> onPersonaje(referencia.id) },
            )
            SeccionRelaciones(
                "Películas",
                it.peliculasIds.map { pelicula -> ReferenciaRecurso(TipoRecurso.PELICULA, pelicula) },
                onAbrir = { _ -> onPeliculas(it.peliculasIds.toSet()) },
            )
        }
    }
}
