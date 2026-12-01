package com.sta.holocron.data.mapper

import com.sta.holocron.data.model.DetallePersonaje
import com.sta.holocron.data.model.PaginaPersonajes
import com.sta.holocron.data.model.Pelicula
import com.sta.holocron.data.model.Personaje
import com.sta.holocron.data.remote.dto.PageDto
import com.sta.holocron.data.remote.dto.PeliculaDto
import com.sta.holocron.data.remote.dto.PersonajeDto

fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

fun String.aDoubleONull(): Double? = replace(",", "").toDoubleOrNull()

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
)

fun PeliculaDto.toPelicula(): Pelicula = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title,
    director = director,
    fechaEstreno = releaseDate,
)
