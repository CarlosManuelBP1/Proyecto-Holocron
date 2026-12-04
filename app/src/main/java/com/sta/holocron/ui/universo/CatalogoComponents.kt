package com.sta.holocron.ui.universo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sta.holocron.data.model.ReferenciaRecurso
import com.sta.holocron.ui.components.EmptyView
import com.sta.holocron.ui.components.ErrorView
import com.sta.holocron.ui.components.HolocronTopBar
import com.sta.holocron.ui.components.IndicadorNavegacion
import com.sta.holocron.ui.components.LimpiarIcon
import com.sta.holocron.ui.components.LoadingView

@Composable
fun <T> CatalogoScreen(
    titulo: String,
    state: CatalogoUiState<T>,
    identificar: (T) -> Int,
    onVolver: () -> Unit,
    onBuscar: (String) -> Unit,
    onCargarMas: () -> Unit,
    onReintentar: () -> Unit,
    contenidoTarjeta: @Composable (T) -> Unit,
) {
    var consulta by rememberSaveable { mutableStateOf("") }
    Scaffold(topBar = { HolocronTopBar(titulo, onVolver) }) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        ) {
            BuscadorCatalogo(
                consulta = consulta,
                onConsultaChange = { consulta = it },
                onBuscar = { onBuscar(consulta) },
                onLimpiar = { consulta = ""; onBuscar("") },
            )
            Box(modifier = Modifier.weight(1f)) {
                when (state) {
                    CatalogoUiState.Loading -> LoadingView()
                    is CatalogoUiState.Error -> ErrorView(state.mensaje, onReintentar)
                    is CatalogoUiState.Empty -> EmptyView(
                        if (state.consulta.isBlank()) "No hay registros disponibles."
                        else "Ningún registro coincide con «${state.consulta}».",
                    )
                    is CatalogoUiState.Success -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.elementos, key = identificar) { contenidoTarjeta(it) }
                        if (state.hayMas || state.cargandoMas || state.errorPaginacion != null) {
                            item(key = "paginacion") {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    when {
                                        state.cargandoMas -> CircularProgressIndicator(Modifier.padding(12.dp))
                                        state.errorPaginacion != null -> {
                                            Text(state.errorPaginacion, color = MaterialTheme.colorScheme.error)
                                            Button(onClick = onCargarMas, modifier = Modifier.padding(top = 8.dp)) {
                                                Text("Reintentar carga")
                                            }
                                        }
                                        state.hayMas -> Button(onClick = onCargarMas) { Text("Cargar más") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuscadorCatalogo(
    consulta: String,
    onConsultaChange: (String) -> Unit,
    onBuscar: () -> Unit,
    onLimpiar: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = consulta,
            onValueChange = onConsultaChange,
            label = { Text("Nombre o modelo") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onBuscar() }),
            trailingIcon = if (consulta.isNotEmpty()) {
                { IconButton(onClick = onLimpiar) { LimpiarIcon() } }
            } else null,
            modifier = Modifier.weight(1f),
        )
        Button(onClick = onBuscar) { Text("Buscar") }
    }
}

@Composable
fun TarjetaCatalogo(
    nombre: String,
    subtitulo: String?,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(nombre, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                subtitulo?.let { Text(it, modifier = Modifier.padding(top = 4.dp)) }
            }
            IndicadorNavegacion(modifier = Modifier.padding(start = 12.dp))
        }
    }
}

@Composable
fun <T> DetalleCatalogoScreen(
    titulo: String,
    state: DetalleCatalogoUiState<T>,
    onVolver: () -> Unit,
    onReintentar: () -> Unit,
    contenido: @Composable (T) -> Unit,
) {
    Scaffold(topBar = { HolocronTopBar(titulo, onVolver) }) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (state) {
                DetalleCatalogoUiState.Idle, DetalleCatalogoUiState.Loading -> LoadingView()
                is DetalleCatalogoUiState.Error -> ErrorView(state.mensaje, onReintentar)
                is DetalleCatalogoUiState.Success -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) { item { contenido(state.elemento) } }
            }
        }
    }
}

@Composable
fun BloqueDetalle(nombre: String, campos: List<Pair<String, String?>>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(nombre, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            campos.forEach { (etiqueta, valor) ->
                Text("$etiqueta: ${valor ?: "No disponible"}")
            }
        }
    }
}

@Composable
fun SeccionRelaciones(
    titulo: String,
    relaciones: List<ReferenciaRecurso>,
    onAbrir: (ReferenciaRecurso) -> Unit,
    viewModel: RelacionesViewModel = viewModel(factory = RelacionesViewModel.Factory),
) {
    if (relaciones.isEmpty()) return
    val estados by viewModel.uiState.collectAsStateWithLifecycle()
    val expandible = relaciones.size > 4
    var expandida by rememberSaveable(titulo) { mutableStateOf(!expandible) }
    LaunchedEffect(relaciones) { viewModel.cargar(relaciones) }
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "$titulo (${relaciones.size})",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            if (expandible) {
                TextButton(onClick = { expandida = !expandida }) {
                    Text(if (expandida) "Ocultar" else "Mostrar")
                }
            }
        }
        if (expandida) relaciones.forEach { referencia ->
            val estado = estados[referencia.clave] ?: NombreRecursoUiState.Loading
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onAbrir(referencia) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    when (estado) {
                        NombreRecursoUiState.Loading -> {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(end = 12.dp),
                                strokeWidth = 2.dp,
                            )
                            Text("Consultando nombre…", modifier = Modifier.weight(1f))
                        }
                        is NombreRecursoUiState.Success -> Text(
                            estado.nombre,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        NombreRecursoUiState.Error -> {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Nombre no disponible")
                                TextButton(onClick = { viewModel.reintentar(referencia) }) {
                                    Text("Reintentar")
                                }
                            }
                        }
                    }
                    IndicadorNavegacion(modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}
