package com.sta.holocron.ui.planetas

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sta.holocron.data.model.Planeta
import com.sta.holocron.ui.universo.BloqueDetalle
import com.sta.holocron.ui.universo.CatalogoScreen
import com.sta.holocron.ui.universo.DetalleCatalogoScreen
import com.sta.holocron.ui.universo.TarjetaCatalogo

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
        TarjetaCatalogo(planeta.nombre, planeta.clima) { onDetalle(planeta.id) }
    }
}

@Composable
fun PlanetaDetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    viewModel: PlanetasViewModel = viewModel(factory = PlanetasViewModel.Factory),
) {
    val state by viewModel.detalleState.collectAsStateWithLifecycle()
    LaunchedEffect(id) { viewModel.cargarDetalle(id) }
    DetalleCatalogoScreen("Detalle del planeta", state, onVolver, viewModel::reintentarDetalle) {
        BloqueDetalle(
            it.nombre,
            listOf(
                "Clima" to it.clima, "Terreno" to it.terreno, "Población" to it.poblacion,
                "Gravedad" to it.gravedad, "Diámetro" to it.diametro,
                "Período orbital" to it.periodoOrbital, "Período de rotación" to it.periodoRotacion,
            ),
        )
    }
}
