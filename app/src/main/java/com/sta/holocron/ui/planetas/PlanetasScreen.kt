package com.sta.holocron.ui.planetas

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sta.holocron.data.model.Planeta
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
fun PlanetasScreen(
    onVolver: () -> Unit,
    onDetalle: (Int) -> Unit,
    viewModel: PlanetasViewModel = viewModel(factory = PlanetasViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargarInicial() }
    CatalogoScreen(
        titulo = "Planetas", state = state, identificar = Planeta::id,
        onVolver = onVolver, onBuscar = viewModel::buscar,
        onCargarMas = viewModel::cargarMas, onReintentar = viewModel::reintentar,
    ) { planeta ->
        TarjetaCatalogo(planeta.nombre, traducirDescripcion(planeta.clima)) { onDetalle(planeta.id) }
    }
}

@Composable
fun PlanetaDetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    onPersonaje: (Int) -> Unit,
    onPeliculas: (Set<Int>) -> Unit,
    viewModel: PlanetasViewModel = viewModel(factory = PlanetasViewModel.Factory),
) {
    val state by viewModel.detalleState.collectAsStateWithLifecycle()
    LaunchedEffect(id) { viewModel.cargarDetalle(id) }
    DetalleCatalogoScreen("Detalle del planeta", state, onVolver, viewModel::reintentarDetalle) {
        Column {
            BloqueDetalle(
            it.nombre,
            listOf(
                "Clima" to traducirDescripcion(it.clima),
                "Terreno" to traducirDescripcion(it.terreno),
                "Población" to formatearNumeroUniverso(it.poblacion),
                "Gravedad" to traducirDescripcion(it.gravedad),
                "Diámetro" to formatearMedidaUniverso(it.diametro, "km"),
                "Período orbital" to formatearMedidaUniverso(it.periodoOrbital, "días"),
                "Período de rotación" to formatearMedidaUniverso(it.periodoRotacion, "horas"),
            ),
            )
            SeccionRelaciones(
                "Residentes",
                it.residentesIds.map { idPersonaje -> ReferenciaRecurso(TipoRecurso.PERSONA, idPersonaje) },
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
