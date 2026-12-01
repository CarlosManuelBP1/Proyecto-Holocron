package com.sta.holocron.data.remote

import com.sta.holocron.data.remote.dto.PageDto
import com.sta.holocron.data.remote.dto.EspecieDto
import com.sta.holocron.data.remote.dto.NaveDto
import com.sta.holocron.data.remote.dto.PeliculaDto
import com.sta.holocron.data.remote.dto.PersonajeDto
import com.sta.holocron.data.remote.dto.PlanetaDto
import com.sta.holocron.data.remote.dto.VehiculoDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StarWarsApiService {
    @GET("people/")
    suspend fun getPersonajes(@Query("page") page: Int): PageDto<PersonajeDto>

    @GET("people/")
    suspend fun buscarPersonajes(@Query("search") texto: String): PageDto<PersonajeDto>

    @GET("people/{id}/")
    suspend fun getPersonaje(@Path("id") id: Int): PersonajeDto

    @GET("planets/{id}/")
    suspend fun getPlaneta(@Path("id") id: Int): PlanetaDto

    @GET("planets/")
    suspend fun getPlanetas(@Query("page") page: Int): PageDto<PlanetaDto>

    @GET("planets/")
    suspend fun buscarPlanetas(@Query("search") texto: String): PageDto<PlanetaDto>

    @GET("starships/")
    suspend fun getNaves(@Query("page") page: Int): PageDto<NaveDto>

    @GET("starships/")
    suspend fun buscarNaves(@Query("search") texto: String): PageDto<NaveDto>

    @GET("starships/{id}/")
    suspend fun getNave(@Path("id") id: Int): NaveDto

    @GET("vehicles/")
    suspend fun getVehiculos(@Query("page") page: Int): PageDto<VehiculoDto>

    @GET("vehicles/")
    suspend fun buscarVehiculos(@Query("search") texto: String): PageDto<VehiculoDto>

    @GET("vehicles/{id}/")
    suspend fun getVehiculo(@Path("id") id: Int): VehiculoDto

    @GET("species/")
    suspend fun getEspecies(@Query("page") page: Int): PageDto<EspecieDto>

    @GET("species/")
    suspend fun buscarEspecies(@Query("search") texto: String): PageDto<EspecieDto>

    @GET("species/{id}/")
    suspend fun getEspecie(@Path("id") id: Int): EspecieDto

    @GET("films/")
    suspend fun getPeliculas(): PageDto<PeliculaDto>

    @GET("films/{id}/")
    suspend fun getPelicula(@Path("id") id: Int): PeliculaDto
}
