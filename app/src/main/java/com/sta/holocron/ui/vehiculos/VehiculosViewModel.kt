package com.sta.holocron.ui.vehiculos

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sta.holocron.HolocronApp
import com.sta.holocron.data.model.Vehiculo
import com.sta.holocron.data.repository.VehiculosDataSource
import com.sta.holocron.ui.universo.CatalogoViewModel

class VehiculosViewModel(repository: VehiculosDataSource) : CatalogoViewModel<Vehiculo>(
    obtenerPagina = repository::obtenerVehiculos,
    buscarRecursos = repository::buscarVehiculos,
    obtenerDetalle = repository::obtenerVehiculo,
    identificar = Vehiculo::id,
) {
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                VehiculosViewModel(app.container.vehiculosRepository)
            }
        }
    }
}
