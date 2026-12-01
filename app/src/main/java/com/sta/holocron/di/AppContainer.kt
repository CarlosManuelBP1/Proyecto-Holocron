package com.sta.holocron.di

import com.sta.holocron.data.remote.RetrofitClient
import com.sta.holocron.data.repository.StarWarsRepository

class AppContainer {
    val repository: StarWarsRepository by lazy {
        StarWarsRepository(RetrofitClient.api)
    }
}
