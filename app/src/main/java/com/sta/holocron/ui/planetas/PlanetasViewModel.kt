package com.sta.holocron.ui.planetas

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sta.holocron.HolocronApp
import com.sta.holocron.data.model.Planeta
import com.sta.holocron.data.repository.PlanetasDataSource
import com.sta.holocron.ui.universo.CatalogoViewModel

class PlanetasViewModel(repository: PlanetasDataSource) : CatalogoViewModel<Planeta>(
    obtenerPagina = repository::obtenerPlanetas,
    buscarRecursos = repository::buscarPlanetas,
    obtenerDetalle = repository::obtenerPlaneta,
    identificar = Planeta::id,
) {
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PlanetasViewModel(app.container.planetasRepository)
            }
        }
    }
}
