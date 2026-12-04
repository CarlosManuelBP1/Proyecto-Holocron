package com.sta.holocron.ui.peliculas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sta.holocron.data.model.Pelicula
import com.sta.holocron.ui.components.ErrorView
import com.sta.holocron.ui.components.HolocronTopBar
import com.sta.holocron.ui.components.LoadingView
import com.sta.holocron.ui.format.formatearFechaEstreno

@Composable
fun PeliculasScreen(
    onVolver: () -> Unit,
    idsRelacionados: Set<Int>? = null,
    viewModel: PeliculasViewModel = viewModel(factory = PeliculasViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(idsRelacionados) { viewModel.cargarPeliculas(idsRelacionados) }

    Scaffold(
        topBar = {
            HolocronTopBar(
                if (idsRelacionados == null) "Películas" else "Películas relacionadas",
                onVolver,
            )
        },
    ) { innerPadding ->
        when (val current = state) {
            PeliculasUiState.Loading -> LoadingView(Modifier.padding(innerPadding))
            is PeliculasUiState.Error -> ErrorView(
                mensaje = current.mensaje,
                onReintentar = viewModel::reintentar,
                modifier = Modifier.padding(innerPadding),
            )
            is PeliculasUiState.Success -> ListaPeliculas(
                peliculas = current.peliculas,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

@Composable
private fun ListaPeliculas(
    peliculas: List<Pelicula>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = peliculas,
            key = { it.id },
        ) { pelicula ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Episodio ${pelicula.episodio} — ${pelicula.titulo}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Director: ${pelicula.director}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Estreno: ${formatearFechaEstreno(pelicula.fechaEstreno)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
