package com.sta.holocron.data.repository

import com.sta.holocron.data.model.Especie
import com.sta.holocron.data.model.Nave
import com.sta.holocron.data.model.PaginaRecursos
import com.sta.holocron.data.model.Planeta
import com.sta.holocron.data.model.Vehiculo
import com.sta.holocron.data.model.ReferenciaRecurso

interface PlanetasDataSource {
    suspend fun obtenerPlanetas(pagina: Int): Result<PaginaRecursos<Planeta>>
    suspend fun buscarPlanetas(texto: String): Result<List<Planeta>>
    suspend fun obtenerPlaneta(id: Int): Result<Planeta>
}

interface NavesDataSource {
    suspend fun obtenerNaves(pagina: Int): Result<PaginaRecursos<Nave>>
    suspend fun buscarNaves(texto: String): Result<List<Nave>>
    suspend fun obtenerNave(id: Int): Result<Nave>
}

interface VehiculosDataSource {
    suspend fun obtenerVehiculos(pagina: Int): Result<PaginaRecursos<Vehiculo>>
    suspend fun buscarVehiculos(texto: String): Result<List<Vehiculo>>
    suspend fun obtenerVehiculo(id: Int): Result<Vehiculo>
}

interface EspeciesDataSource {
    suspend fun obtenerEspecies(pagina: Int): Result<PaginaRecursos<Especie>>
    suspend fun buscarEspecies(texto: String): Result<List<Especie>>
    suspend fun obtenerEspecie(id: Int): Result<Especie>
}

interface NombresRecursosDataSource {
    suspend fun resolverNombre(
        referencia: ReferenciaRecurso,
        forzar: Boolean = false,
    ): Result<String>
}
