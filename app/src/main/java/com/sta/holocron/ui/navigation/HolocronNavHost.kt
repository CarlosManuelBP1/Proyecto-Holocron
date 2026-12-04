package com.sta.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sta.holocron.ui.detalle.DetalleScreen
import com.sta.holocron.ui.especies.EspecieDetalleScreen
import com.sta.holocron.ui.especies.EspeciesScreen
import com.sta.holocron.ui.home.HomeScreen
import com.sta.holocron.ui.naves.NaveDetalleScreen
import com.sta.holocron.ui.naves.NavesScreen
import com.sta.holocron.ui.peliculas.PeliculasScreen
import com.sta.holocron.ui.personajes.PersonajesScreen
import com.sta.holocron.ui.planetas.PlanetaDetalleScreen
import com.sta.holocron.ui.planetas.PlanetasScreen
import com.sta.holocron.ui.vehiculos.VehiculoDetalleScreen
import com.sta.holocron.ui.vehiculos.VehiculosScreen

private object Rutas {
    const val HOME = "home"
    const val PERSONAJES = "personajes"
    const val PELICULAS = "peliculas?ids={ids}"
    const val DETALLE = "detalle/{id}"
    const val PLANETAS = "planetas"
    const val PLANETA = "planeta/{id}"
    const val NAVES = "naves"
    const val NAVE = "nave/{id}"
    const val VEHICULOS = "vehiculos"
    const val VEHICULO = "vehiculo/{id}"
    const val ESPECIES = "especies"
    const val ESPECIE = "especie/{id}"

    fun detalle(id: Int): String = "detalle/$id"
    fun planeta(id: Int) = "planeta/$id"
    fun nave(id: Int) = "nave/$id"
    fun vehiculo(id: Int) = "vehiculo/$id"
    fun especie(id: Int) = "especie/$id"
    fun peliculas(ids: Set<Int>? = null): String =
        ids?.takeIf { it.isNotEmpty() }?.sorted()?.joinToString(",", prefix = "peliculas?ids=") ?: "peliculas"
}

@Composable
fun HolocronNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Rutas.HOME,
    ) {
        composable(Rutas.HOME) {
            HomeScreen(
                onPersonajes = { navController.navigate(Rutas.PERSONAJES) },
                onPeliculas = { navController.navigate(Rutas.peliculas()) },
                onPlanetas = { navController.navigate(Rutas.PLANETAS) },
                onNaves = { navController.navigate(Rutas.NAVES) },
                onVehiculos = { navController.navigate(Rutas.VEHICULOS) },
                onEspecies = { navController.navigate(Rutas.ESPECIES) },
            )
        }
        composable(Rutas.PERSONAJES) {
            PersonajesScreen(
                onVolver = navController::popBackStack,
                onPersonajeClick = { id -> navController.navigate(Rutas.detalle(id)) },
            )
        }
        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.IntType }),
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id")
            if (id != null) {
                DetalleScreen(
                    id = id,
                    onVolver = navController::popBackStack,
                    onPlaneta = { navController.navigate(Rutas.planeta(it)) },
                    onEspecie = { navController.navigate(Rutas.especie(it)) },
                    onVehiculo = { navController.navigate(Rutas.vehiculo(it)) },
                    onNave = { navController.navigate(Rutas.nave(it)) },
                    onPeliculas = { ids -> navController.navigate(Rutas.peliculas(ids)) },
                )
            }
        }
        composable(
            route = Rutas.PELICULAS,
            arguments = listOf(navArgument("ids") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }),
        ) { entry ->
            val ids = entry.arguments?.getString("ids")
                ?.split(',')
                ?.mapNotNull(String::toIntOrNull)
                ?.toSet()
            PeliculasScreen(onVolver = navController::popBackStack, idsRelacionados = ids)
        }
        composable(Rutas.PLANETAS) {
            PlanetasScreen(
                onVolver = navController::popBackStack,
                onDetalle = { id -> navController.navigate(Rutas.planeta(id)) },
            )
        }
        composable(Rutas.NAVES) {
            NavesScreen(
                onVolver = navController::popBackStack,
                onDetalle = { id -> navController.navigate(Rutas.nave(id)) },
            )
        }
        composable(Rutas.VEHICULOS) {
            VehiculosScreen(
                onVolver = navController::popBackStack,
                onDetalle = { id -> navController.navigate(Rutas.vehiculo(id)) },
            )
        }
        composable(Rutas.ESPECIES) {
            EspeciesScreen(
                onVolver = navController::popBackStack,
                onDetalle = { id -> navController.navigate(Rutas.especie(id)) },
            )
        }
        composable(Rutas.PLANETA, listOf(navArgument("id") { type = NavType.IntType })) { entry ->
            entry.arguments?.getInt("id")?.let { id ->
                PlanetaDetalleScreen(
                    id = id,
                    onVolver = navController::popBackStack,
                    onPersonaje = { navController.navigate(Rutas.detalle(it)) },
                    onPeliculas = { ids -> navController.navigate(Rutas.peliculas(ids)) },
                )
            }
        }
        composable(Rutas.NAVE, listOf(navArgument("id") { type = NavType.IntType })) { entry ->
            entry.arguments?.getInt("id")?.let { id ->
                NaveDetalleScreen(
                    id = id,
                    onVolver = navController::popBackStack,
                    onPersonaje = { navController.navigate(Rutas.detalle(it)) },
                    onPeliculas = { ids -> navController.navigate(Rutas.peliculas(ids)) },
                )
            }
        }
        composable(Rutas.VEHICULO, listOf(navArgument("id") { type = NavType.IntType })) { entry ->
            entry.arguments?.getInt("id")?.let { id ->
                VehiculoDetalleScreen(
                    id = id,
                    onVolver = navController::popBackStack,
                    onPersonaje = { navController.navigate(Rutas.detalle(it)) },
                    onPeliculas = { ids -> navController.navigate(Rutas.peliculas(ids)) },
                )
            }
        }
        composable(Rutas.ESPECIE, listOf(navArgument("id") { type = NavType.IntType })) { entry ->
            entry.arguments?.getInt("id")?.let { id ->
                EspecieDetalleScreen(
                    id = id,
                    onVolver = navController::popBackStack,
                    onPlaneta = { navController.navigate(Rutas.planeta(it)) },
                    onPersonaje = { navController.navigate(Rutas.detalle(it)) },
                    onPeliculas = { ids -> navController.navigate(Rutas.peliculas(ids)) },
                )
            }
        }
    }
}
