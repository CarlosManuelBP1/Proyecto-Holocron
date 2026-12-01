package com.sta.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sta.holocron.ui.detalle.DetalleScreen
import com.sta.holocron.ui.home.HomeScreen
import com.sta.holocron.ui.peliculas.PeliculasScreen
import com.sta.holocron.ui.personajes.PersonajesScreen

private object Rutas {
    const val HOME = "home"
    const val PERSONAJES = "personajes"
    const val PELICULAS = "peliculas"
    const val DETALLE = "detalle/{id}"

    fun detalle(id: Int): String = "detalle/$id"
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
                onPeliculas = { navController.navigate(Rutas.PELICULAS) },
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
                )
            }
        }
        composable(Rutas.PELICULAS) {
            PeliculasScreen(onVolver = navController::popBackStack)
        }
    }
}
