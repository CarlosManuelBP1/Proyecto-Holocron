package com.sta.holocron.ui.especies

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sta.holocron.data.model.Especie
import com.sta.holocron.ui.universo.BloqueDetalle
import com.sta.holocron.ui.universo.CatalogoScreen
import com.sta.holocron.ui.universo.DetalleCatalogoScreen
import com.sta.holocron.ui.universo.TarjetaCatalogo
import com.sta.holocron.ui.universo.SeccionRelaciones

@Composable
fun EspeciesScreen(onVolver: () -> Unit, onDetalle: (Int) -> Unit, viewModel: EspeciesViewModel = viewModel(factory = EspeciesViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargarInicial() }
    CatalogoScreen("Especies", state, Especie::id, onVolver, viewModel::buscar, viewModel::cargarMas, viewModel::reintentar) {
        especie -> TarjetaCatalogo(especie.nombre, especie.clasificacion) { onDetalle(especie.id) }
    }
}

@Composable
fun EspecieDetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    onPlaneta: (Int) -> Unit,
    onPersonaje: (Int) -> Unit,
    onPeliculas: () -> Unit,
    viewModel: EspeciesViewModel = viewModel(factory = EspeciesViewModel.Factory),
) {
    val state by viewModel.detalleState.collectAsStateWithLifecycle()
    LaunchedEffect(id) { viewModel.cargarDetalle(id) }
    DetalleCatalogoScreen("Detalle de la especie", state, onVolver, viewModel::reintentarDetalle) {
        Column {
            BloqueDetalle(it.nombre, listOf(
            "Clasificación" to it.clasificacion, "Designación" to it.designacion,
            "Altura promedio (cm)" to it.alturaPromedio, "Esperanza de vida" to it.esperanzaVida,
            "Idioma" to it.idioma, "Colores de piel" to it.coloresPiel,
            "Colores de cabello" to it.coloresCabello, "Colores de ojos" to it.coloresOjos,
            ))
            SeccionRelaciones(
                "Planeta de origen",
                it.planetaOrigenId?.let { planeta -> listOf("Planeta #$planeta" to { onPlaneta(planeta) }) } ?: emptyList(),
            )
            SeccionRelaciones("Personajes", it.personajesIds.map { personaje -> "Personaje #$personaje" to { onPersonaje(personaje) } })
            SeccionRelaciones("Películas", if (it.peliculasIds.isEmpty()) emptyList() else listOf("Ver películas relacionadas" to onPeliculas))
        }
    }
}
