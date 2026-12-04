package com.sta.holocron.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sta.holocron.data.model.DetallePersonaje
import com.sta.holocron.data.model.ReferenciaRecurso
import com.sta.holocron.data.model.TipoRecurso
import com.sta.holocron.ui.components.ErrorView
import com.sta.holocron.ui.components.HolocronTopBar
import com.sta.holocron.ui.components.LoadingView
import com.sta.holocron.ui.format.formatearAlturaCm
import com.sta.holocron.ui.format.formatearAnioNacimiento
import com.sta.holocron.ui.format.formatearGenero
import com.sta.holocron.ui.format.formatearMasaKg
import com.sta.holocron.ui.format.textoPresentable
import com.sta.holocron.ui.universo.SeccionRelaciones

@Composable
fun DetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    onPlaneta: (Int) -> Unit,
    onEspecie: (Int) -> Unit,
    onVehiculo: (Int) -> Unit,
    onNave: (Int) -> Unit,
    onPeliculas: (Set<Int>) -> Unit,
    viewModel: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(id) {
        viewModel.cargar(id)
    }

    Scaffold(
        topBar = { HolocronTopBar("Detalle", onVolver) },
    ) { innerPadding ->
        when (val current = state) {
            DetalleUiState.Loading -> LoadingView(Modifier.padding(innerPadding))
            is DetalleUiState.Error -> ErrorView(
                mensaje = current.mensaje,
                onReintentar = viewModel::reintentar,
                modifier = Modifier.padding(innerPadding),
            )
            is DetalleUiState.Success -> DetalleContent(
                detalle = current.detalle,
                modifier = Modifier.padding(innerPadding),
                onPlaneta = onPlaneta,
                onEspecie = onEspecie,
                onVehiculo = onVehiculo,
                onNave = onNave,
                onPeliculas = onPeliculas,
            )
        }
    }
}

@Composable
private fun DetalleContent(
    detalle: DetallePersonaje,
    modifier: Modifier = Modifier,
    onPlaneta: (Int) -> Unit,
    onEspecie: (Int) -> Unit,
    onVehiculo: (Int) -> Unit,
    onNave: (Int) -> Unit,
    onPeliculas: (Set<Int>) -> Unit,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = detalle.nombre,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DatoDetalle("Altura", formatearAlturaCm(detalle.alturaCm))
                    DatoDetalle("Peso", formatearMasaKg(detalle.masaKg))
                    DatoDetalle("Nacimiento", formatearAnioNacimiento(detalle.anioNacimiento))
                    DatoDetalle("Género", formatearGenero(detalle.genero))
                    DatoDetalle("Planeta natal", textoPresentable(detalle.planetaNatal))
                }
            }
        }
        item {
            Text(
                text = "Películas",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        items(detalle.peliculas) { titulo ->
            Text(
                text = "• ${textoPresentable(titulo)}",
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
        item {
            SeccionRelaciones(
                "Planeta natal",
                detalle.planetaNatalId?.let { listOf(ReferenciaRecurso(TipoRecurso.PLANETA, it, detalle.planetaNatal)) }
                    ?: emptyList(),
                onAbrir = { onPlaneta(it.id) },
            )
            SeccionRelaciones(
                "Especies",
                detalle.especiesIds.map { ReferenciaRecurso(TipoRecurso.ESPECIE, it) },
                onAbrir = { onEspecie(it.id) },
            )
            SeccionRelaciones(
                "Vehículos",
                detalle.vehiculosIds.map { ReferenciaRecurso(TipoRecurso.VEHICULO, it) },
                onAbrir = { onVehiculo(it.id) },
            )
            SeccionRelaciones(
                "Naves",
                detalle.navesIds.map { ReferenciaRecurso(TipoRecurso.NAVE, it) },
                onAbrir = { onNave(it.id) },
            )
            SeccionRelaciones(
                "Películas relacionadas",
                detalle.peliculasIds.mapIndexed { indice, idPelicula ->
                    ReferenciaRecurso(TipoRecurso.PELICULA, idPelicula, detalle.peliculas.getOrNull(indice))
                },
                onAbrir = { onPeliculas(detalle.peliculasIds.toSet()) },
            )
        }
        item { HorizontalDivider(Modifier.padding(vertical = 16.dp)) }
    }
}

@Composable
private fun DatoDetalle(
    etiqueta: String,
    valor: String,
) {
    Text(
        text = "$etiqueta: $valor",
        style = MaterialTheme.typography.bodyLarge,
    )
}
