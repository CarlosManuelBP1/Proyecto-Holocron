package com.sta.holocron.ui.naves

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sta.holocron.data.model.Nave
import com.sta.holocron.ui.universo.BloqueDetalle
import com.sta.holocron.ui.universo.CatalogoScreen
import com.sta.holocron.ui.universo.DetalleCatalogoScreen
import com.sta.holocron.ui.universo.TarjetaCatalogo
import com.sta.holocron.ui.universo.SeccionRelaciones

@Composable
fun NavesScreen(onVolver: () -> Unit, onDetalle: (Int) -> Unit, viewModel: NavesViewModel = viewModel(factory = NavesViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargarInicial() }
    CatalogoScreen("Naves espaciales", state, Nave::id, onVolver, viewModel::buscar, viewModel::cargarMas, viewModel::reintentar) {
        nave -> TarjetaCatalogo(nave.nombre, nave.modelo) { onDetalle(nave.id) }
    }
}

@Composable
fun NaveDetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    onPersonaje: (Int) -> Unit,
    onPeliculas: () -> Unit,
    viewModel: NavesViewModel = viewModel(factory = NavesViewModel.Factory),
) {
    val state by viewModel.detalleState.collectAsStateWithLifecycle()
    LaunchedEffect(id) { viewModel.cargarDetalle(id) }
    DetalleCatalogoScreen("Detalle de la nave", state, onVolver, viewModel::reintentarDetalle) {
        Column {
            BloqueDetalle(it.nombre, listOf(
            "Modelo" to it.modelo, "Fabricante" to it.fabricante, "Clase" to it.clase,
            "Longitud (m)" to it.longitud, "Velocidad atmosférica" to it.velocidad,
            "Tripulación" to it.tripulacion, "Pasajeros" to it.pasajeros,
            "Carga (kg)" to it.capacidadCarga, "Hiperimpulsor" to it.hiperimpulsor, "MGLT" to it.mglt,
            ))
            SeccionRelaciones("Pilotos", it.pilotosIds.map { piloto -> "Personaje #$piloto" to { onPersonaje(piloto) } })
            SeccionRelaciones("Películas", if (it.peliculasIds.isEmpty()) emptyList() else listOf("Ver películas relacionadas" to onPeliculas))
        }
    }
}
