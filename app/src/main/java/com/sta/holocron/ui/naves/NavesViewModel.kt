package com.sta.holocron.ui.naves

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sta.holocron.HolocronApp
import com.sta.holocron.data.model.Nave
import com.sta.holocron.data.repository.NavesDataSource
import com.sta.holocron.ui.universo.CatalogoViewModel

class NavesViewModel(repository: NavesDataSource) : CatalogoViewModel<Nave>(
    obtenerPagina = repository::obtenerNaves,
    buscarRecursos = repository::buscarNaves,
    obtenerDetalle = repository::obtenerNave,
    identificar = Nave::id,
) {
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                NavesViewModel(app.container.navesRepository)
            }
        }
    }
}
