package com.sta.holocron.ui.especies

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sta.holocron.HolocronApp
import com.sta.holocron.data.model.Especie
import com.sta.holocron.data.repository.EspeciesDataSource
import com.sta.holocron.ui.universo.CatalogoViewModel

class EspeciesViewModel(repository: EspeciesDataSource) : CatalogoViewModel<Especie>(
    obtenerPagina = repository::obtenerEspecies,
    buscarRecursos = repository::buscarEspecies,
    obtenerDetalle = repository::obtenerEspecie,
    identificar = Especie::id,
) {
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                EspeciesViewModel(app.container.especiesRepository)
            }
        }
    }
}
