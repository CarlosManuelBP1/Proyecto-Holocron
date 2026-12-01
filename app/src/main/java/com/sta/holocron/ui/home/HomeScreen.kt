package com.sta.holocron.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sta.holocron.ui.components.SimboloHolocron
import com.sta.holocron.ui.theme.HolocronTheme

private data class Categoria(val simbolo: String, val nombre: String, val onClick: () -> Unit)

@Composable
fun HomeScreen(
    onPersonajes: () -> Unit,
    onPeliculas: () -> Unit,
    onPlanetas: () -> Unit,
    onNaves: () -> Unit,
    onVehiculos: () -> Unit,
    onEspecies: () -> Unit,
) {
    val categorias = listOf(
        Categoria("PJ", "Personajes", onPersonajes), Categoria("FL", "Películas", onPeliculas),
        Categoria("PL", "Planetas", onPlanetas), Categoria("NV", "Naves", onNaves),
        Categoria("VH", "Vehículos", onVehiculos), Categoria("ES", "Especies", onEspecies),
    )
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SimboloHolocron(modifier = Modifier.padding(top = 20.dp, bottom = 12.dp))
            Text(
                "HOLOCRÓN GALÁCTICO",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                "Explora los archivos de la galaxia",
                modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
                textAlign = TextAlign.Center,
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(categorias, key = Categoria::nombre) { categoria ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable(onClick = categoria.onClick),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                categoria.simbolo,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Black,
                            )
                            Text(categoria.nombre, modifier = Modifier.padding(top = 8.dp), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HolocronTheme { HomeScreen({}, {}, {}, {}, {}, {}) }
}
