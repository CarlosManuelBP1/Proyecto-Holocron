package com.sta.holocron.ui.naves

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sta.holocron.data.model.Nave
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
    onPeliculas: (Set<Int>) -> Unit,
    viewModel: NavesViewModel = viewModel(factory = NavesViewModel.Factory),
) {
    val state by viewModel.detalleState.collectAsStateWithLifecycle()
    LaunchedEffect(id) { viewModel.cargarDetalle(id) }
    DetalleCatalogoScreen("Detalle de la nave", state, onVolver, viewModel::reintentarDetalle) {
        Column {
            BloqueDetalle(it.nombre, listOf(
            "Modelo" to it.modelo, "Fabricante" to it.fabricante, "Clase" to traducirDescripcion(it.clase),
            "Longitud" to formatearMedidaUniverso(it.longitud, "m"),
            "Velocidad atmosférica" to formatearMedidaUniverso(it.velocidad, "km/h"),
            "Tripulación" to formatearNumeroUniverso(it.tripulacion),
            "Pasajeros" to formatearNumeroUniverso(it.pasajeros),
            "Capacidad de carga" to formatearMedidaUniverso(it.capacidadCarga, "kg"),
            "Hiperimpulsor" to formatearNumeroUniverso(it.hiperimpulsor),
            "MGLT" to formatearNumeroUniverso(it.mglt),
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
