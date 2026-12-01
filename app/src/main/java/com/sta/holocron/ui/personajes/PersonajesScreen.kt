package com.sta.holocron.ui.personajes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sta.holocron.data.model.Personaje
import com.sta.holocron.ui.components.EmptyView
import com.sta.holocron.ui.components.ErrorView
import com.sta.holocron.ui.components.HolocronTopBar
import com.sta.holocron.ui.components.IndicadorNavegacion
import com.sta.holocron.ui.components.LimpiarIcon
import com.sta.holocron.ui.components.LoadingView
import com.sta.holocron.ui.format.formatearGenero

@Composable
fun PersonajesScreen(
    onVolver: () -> Unit,
    onPersonajeClick: (Int) -> Unit,
    viewModel: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var consulta by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = { HolocronTopBar("Personajes", onVolver) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            BusquedaPersonajes(
                consulta = consulta,
                onConsultaChange = { consulta = it },
                onBuscar = { viewModel.buscar(consulta) },
                onLimpiar = {
                    consulta = ""
                    viewModel.buscar("")
                },
            )

            Box(modifier = Modifier.weight(1f)) {
                when (val current = state) {
                    PersonajesUiState.Loading -> LoadingView()
                    is PersonajesUiState.Error -> ErrorView(
                        mensaje = current.mensaje,
                        onReintentar = viewModel::reintentar,
                    )
                    is PersonajesUiState.Empty -> EmptyView(
                        "Ningún registro del Holocrón coincide con «${current.consulta}».",
                    )
                    is PersonajesUiState.Success -> ListaPersonajes(
                        state = current,
                        onPersonajeClick = onPersonajeClick,
                        onCargarMas = viewModel::cargarMas,
                    )
                }
            }
        }
    }
}

@Composable
private fun BusquedaPersonajes(
    consulta: String,
    onConsultaChange: (String) -> Unit,
    onBuscar: () -> Unit,
    onLimpiar: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = consulta,
            onValueChange = onConsultaChange,
            label = { Text("Nombre") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onBuscar() }),
            trailingIcon = if (consulta.isNotEmpty()) {
                {
                    IconButton(onClick = onLimpiar) {
                        LimpiarIcon()
                    }
                }
            } else {
                null
            },
            modifier = Modifier.weight(1f),
        )
        Button(onClick = onBuscar) {
            Text("Buscar")
        }
    }
}

@Composable
private fun ListaPersonajes(
    state: PersonajesUiState.Success,
    onPersonajeClick: (Int) -> Unit,
    onCargarMas: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(
            items = state.personajes,
            key = { it.id },
        ) { personaje ->
            PersonajeCard(personaje, onPersonajeClick)
        }

        if (state.hayMas || state.cargandoMas || state.errorPaginacion != null) {
            item(key = "paginacion") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    when {
                        state.cargandoMas -> CircularProgressIndicator(
                            modifier = Modifier.padding(12.dp),
                        )
                        state.errorPaginacion != null -> {
                            Text(
                                text = state.errorPaginacion,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Button(
                                onClick = onCargarMas,
                                modifier = Modifier.padding(top = 8.dp),
                            ) {
                                Text("Reintentar carga")
                            }
                        }
                        state.hayMas -> Button(onClick = onCargarMas) {
                            Text("Cargar más")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonajeCard(
    personaje: Personaje,
    onClick: (Int) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(personaje.id) },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = personaje.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Género: ${formatearGenero(personaje.genero)}",
                    modifier = Modifier.padding(top = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IndicadorNavegacion(modifier = Modifier.padding(start = 12.dp))
        }
    }
}
