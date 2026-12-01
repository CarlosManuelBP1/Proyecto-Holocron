package com.sta.holocron.data.mapper

import com.sta.holocron.data.model.DetallePersonaje
import com.sta.holocron.data.model.Especie
import com.sta.holocron.data.model.Nave
import com.sta.holocron.data.model.PaginaRecursos
import com.sta.holocron.data.model.PaginaPersonajes
import com.sta.holocron.data.model.Pelicula
import com.sta.holocron.data.model.Personaje
import com.sta.holocron.data.model.Planeta
import com.sta.holocron.data.model.Vehiculo
import com.sta.holocron.data.remote.dto.EspecieDto
import com.sta.holocron.data.remote.dto.NaveDto
import com.sta.holocron.data.remote.dto.PageDto
import com.sta.holocron.data.remote.dto.PeliculaDto
import com.sta.holocron.data.remote.dto.PersonajeDto
import com.sta.holocron.data.remote.dto.PlanetaDto
import com.sta.holocron.data.remote.dto.VehiculoDto

fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

fun String.aDoubleONull(): Double? = replace(",", "").toDoubleOrNull()

fun String.valorConocidoONull(): String? = trim()
    .takeUnless { it.isBlank() || it.lowercase() in setOf("unknown", "n/a", "none") }

private fun List<String>.idsDesdeUrls(): List<Int> = mapNotNull { url ->
    runCatching { url.idDesdeUrl() }.getOrNull()
}.distinct()

private fun String.aIntONull(): Int? = replace(",", "").toIntOrNull()

fun PersonajeDto.toPersonaje(): Personaje = Personaje(
    id = url.idDesdeUrl(),
    nombre = name,
    genero = gender,
)

fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes = PaginaPersonajes(
    personajes = results.map(PersonajeDto::toPersonaje),
    hayMas = next != null,
)

fun PersonajeDto.toDetalle(
    planeta: String,
    peliculas: List<String>,
): DetallePersonaje = DetallePersonaje(
    id = url.idDesdeUrl(),
    nombre = name,
    alturaCm = height.aIntONull(),
    masaKg = mass.aDoubleONull(),
    anioNacimiento = birthYear,
    genero = gender,
    planetaNatal = planeta,
    peliculas = peliculas,
    peliculasIds = films.idsDesdeUrls(),
    planetaNatalId = runCatching { homeworld.idDesdeUrl() }.getOrNull(),
    especiesIds = species.idsDesdeUrls(),
    vehiculosIds = vehicles.idsDesdeUrls(),
    navesIds = starships.idsDesdeUrls(),
)

fun PeliculaDto.toPelicula(): Pelicula = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title,
    director = director,
    fechaEstreno = releaseDate,
)

fun PlanetaDto.toPlaneta(): Planeta = Planeta(
    id = url.idDesdeUrl(),
    nombre = name,
    clima = climate.valorConocidoONull(),
    terreno = terrain.valorConocidoONull(),
    poblacion = population.valorConocidoONull(),
    gravedad = gravity.valorConocidoONull(),
    diametro = diameter.valorConocidoONull(),
    periodoOrbital = orbitalPeriod.valorConocidoONull(),
    periodoRotacion = rotationPeriod.valorConocidoONull(),
    residentesIds = residents.idsDesdeUrls(),
    peliculasIds = films.idsDesdeUrls(),
)

fun NaveDto.toNave(): Nave = Nave(
    id = url.idDesdeUrl(),
    nombre = name,
    modelo = model.valorConocidoONull(),
    fabricante = manufacturer.valorConocidoONull(),
    clase = starshipClass.valorConocidoONull(),
    longitud = length.valorConocidoONull(),
    velocidad = maxAtmospheringSpeed.valorConocidoONull(),
    tripulacion = crew.valorConocidoONull(),
    pasajeros = passengers.valorConocidoONull(),
    capacidadCarga = cargoCapacity.valorConocidoONull(),
    hiperimpulsor = hyperdriveRating.valorConocidoONull(),
    mglt = mglt.valorConocidoONull(),
    pilotosIds = pilots.idsDesdeUrls(),
    peliculasIds = films.idsDesdeUrls(),
)

fun VehiculoDto.toVehiculo(): Vehiculo = Vehiculo(
    id = url.idDesdeUrl(),
    nombre = name,
    modelo = model.valorConocidoONull(),
    fabricante = manufacturer.valorConocidoONull(),
    clase = vehicleClass.valorConocidoONull(),
    longitud = length.valorConocidoONull(),
    velocidad = maxAtmospheringSpeed.valorConocidoONull(),
    tripulacion = crew.valorConocidoONull(),
    pasajeros = passengers.valorConocidoONull(),
    capacidadCarga = cargoCapacity.valorConocidoONull(),
    coste = costInCredits.valorConocidoONull(),
    pilotosIds = pilots.idsDesdeUrls(),
    peliculasIds = films.idsDesdeUrls(),
)

fun EspecieDto.toEspecie(): Especie = Especie(
    id = url.idDesdeUrl(),
    nombre = name,
    clasificacion = classification.valorConocidoONull(),
    designacion = designation.valorConocidoONull(),
    alturaPromedio = averageHeight.valorConocidoONull(),
    esperanzaVida = averageLifespan.valorConocidoONull(),
    idioma = language.valorConocidoONull(),
    coloresPiel = skinColors.valorConocidoONull(),
    coloresCabello = hairColors.valorConocidoONull(),
    coloresOjos = eyeColors.valorConocidoONull(),
    planetaOrigenId = homeworld?.let { runCatching { it.idDesdeUrl() }.getOrNull() },
    personajesIds = people.idsDesdeUrls(),
    peliculasIds = films.idsDesdeUrls(),
)

fun PageDto<PlanetaDto>.toPaginaPlanetas() = PaginaRecursos(results.map { it.toPlaneta() }, next != null)
fun PageDto<NaveDto>.toPaginaNaves() = PaginaRecursos(results.map { it.toNave() }, next != null)
fun PageDto<VehiculoDto>.toPaginaVehiculos() = PaginaRecursos(results.map { it.toVehiculo() }, next != null)
fun PageDto<EspecieDto>.toPaginaEspecies() = PaginaRecursos(results.map { it.toEspecie() }, next != null)
