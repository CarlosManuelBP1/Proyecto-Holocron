package com.sta.holocron.ui.especies

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sta.holocron.data.model.Especie
import com.sta.holocron.data.model.ReferenciaRecurso
import com.sta.holocron.data.model.TipoRecurso
import com.sta.holocron.ui.universo.BloqueDetalle
import com.sta.holocron.ui.universo.CatalogoScreen
import com.sta.holocron.ui.universo.DetalleCatalogoScreen
import com.sta.holocron.ui.universo.TarjetaCatalogo
import com.sta.holocron.ui.universo.SeccionRelaciones
import com.sta.holocron.ui.format.formatearMedidaUniverso
import com.sta.holocron.ui.format.traducirDescripcion

@Composable
fun EspeciesScreen(onVolver: () -> Unit, onDetalle: (Int) -> Unit, viewModel: EspeciesViewModel = viewModel(factory = EspeciesViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.cargarInicial() }
    CatalogoScreen("Especies", state, Especie::id, onVolver, viewModel::buscar, viewModel::cargarMas, viewModel::reintentar) {
        especie -> TarjetaCatalogo(especie.nombre, traducirDescripcion(especie.clasificacion)) { onDetalle(especie.id) }
    }
}

@Composable
fun EspecieDetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    onPlaneta: (Int) -> Unit,
    onPersonaje: (Int) -> Unit,
    onPeliculas: (Set<Int>) -> Unit,
    viewModel: EspeciesViewModel = viewModel(factory = EspeciesViewModel.Factory),
) {
    val state by viewModel.detalleState.collectAsStateWithLifecycle()
    LaunchedEffect(id) { viewModel.cargarDetalle(id) }
    DetalleCatalogoScreen("Detalle de la especie", state, onVolver, viewModel::reintentarDetalle) {
        Column {
            BloqueDetalle(it.nombre, listOf(
            "Clasificación" to traducirDescripcion(it.clasificacion),
            "Designación" to traducirDescripcion(it.designacion),
            "Altura promedio" to formatearMedidaUniverso(it.alturaPromedio, "cm"),
            "Esperanza de vida" to formatearMedidaUniverso(it.esperanzaVida, "años"),
            "Idioma" to traducirDescripcion(it.idioma),
            "Colores de piel" to traducirDescripcion(it.coloresPiel),
            "Colores de cabello" to traducirDescripcion(it.coloresCabello),
            "Colores de ojos" to traducirDescripcion(it.coloresOjos),
            ))
            SeccionRelaciones(
                "Planeta de origen",
                it.planetaOrigenId?.let { planeta -> listOf(ReferenciaRecurso(TipoRecurso.PLANETA, planeta)) }
                    ?: emptyList(),
                onAbrir = { referencia -> onPlaneta(referencia.id) },
            )
            SeccionRelaciones(
                "Personajes",
                it.personajesIds.map { personaje -> ReferenciaRecurso(TipoRecurso.PERSONA, personaje) },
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
