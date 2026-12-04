package com.sta.holocron.di

import com.sta.holocron.data.remote.RetrofitClient
import com.sta.holocron.data.repository.StarWarsDataSource
import com.sta.holocron.data.repository.EspeciesDataSource
import com.sta.holocron.data.repository.NavesDataSource
import com.sta.holocron.data.repository.PlanetasDataSource
import com.sta.holocron.data.repository.StarWarsRepository
import com.sta.holocron.data.repository.VehiculosDataSource
import com.sta.holocron.data.repository.NombresRecursosDataSource

class AppContainer {
    private val starWarsRepository: StarWarsRepository by lazy {
        StarWarsRepository(RetrofitClient.api)
    }

    val repository: StarWarsDataSource get() = starWarsRepository
    val planetasRepository: PlanetasDataSource get() = starWarsRepository
    val navesRepository: NavesDataSource get() = starWarsRepository
    val vehiculosRepository: VehiculosDataSource get() = starWarsRepository
    val especiesRepository: EspeciesDataSource get() = starWarsRepository
    val nombresRepository: NombresRecursosDataSource get() = starWarsRepository
}
