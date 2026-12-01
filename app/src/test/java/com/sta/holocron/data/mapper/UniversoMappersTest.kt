package com.sta.holocron.data.mapper

import com.sta.holocron.data.remote.dto.EspecieDto
import com.sta.holocron.data.remote.dto.NaveDto
import com.sta.holocron.data.remote.dto.PlanetaDto
import com.sta.holocron.data.remote.dto.VehiculoDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UniversoMappersTest {
    @Test
    fun `nave conserva rangos y extrae ids reales`() {
        val nave = nave().copy(
            crew = "30-165",
            maxAtmospheringSpeed = "n/a",
            pilots = listOf("https://swapi.dev/api/people/1/"),
        ).toNave()

        assertEquals("30-165", nave.tripulacion)
        assertNull(nave.velocidad)
        assertEquals(listOf(1), nave.pilotosIds)
    }

    @Test
    fun `vehiculo limpia espacios y no inventa valores none`() {
        val vehiculo = vehiculo().copy(length = "36.8 ", cargoCapacity = "none").toVehiculo()

        assertEquals("36.8", vehiculo.longitud)
        assertNull(vehiculo.capacidadCarga)
    }

    @Test
    fun `especie admite planeta nulo y valores no aplicables`() {
        val especie = especie().copy(homeworld = null, averageHeight = "n/a", language = "n/a").toEspecie()

        assertNull(especie.planetaOrigenId)
        assertNull(especie.alturaPromedio)
        assertNull(especie.idioma)
    }

    @Test
    fun `planeta conserva separador de miles y descarta unknown`() {
        val planeta = planeta().copy(population = "1,000", gravity = "unknown").toPlaneta()

        assertEquals("1,000", planeta.poblacion)
        assertNull(planeta.gravedad)
        assertEquals(listOf(1), planeta.residentesIds)
    }

    private fun nave() = NaveDto(
        "CR90 corvette", "CR90", "Corellian", "3500000", "150", "950", "30", "600",
        "3000000", "1 year", "2.0", "60", "corvette", emptyList(),
        listOf("https://swapi.dev/api/films/1/"), "https://swapi.dev/api/starships/2/",
    )

    private fun vehiculo() = VehiculoDto(
        "Sand Crawler", "Digger", "Corellia", "150000", "36.8", "30", "46", "30",
        "50000", "2 months", "wheeled", emptyList(), emptyList(),
        "https://swapi.dev/api/vehicles/4/",
    )

    private fun especie() = EspecieDto(
        "Human", "mammal", "sentient", "180", "varios", "varios", "varios", "120",
        "https://swapi.dev/api/planets/9/", "Galactic Basic", emptyList(), emptyList(),
        "https://swapi.dev/api/species/1/",
    )

    private fun planeta() = PlanetaDto(
        name = "Tatooine", rotationPeriod = "23", orbitalPeriod = "304", diameter = "10465",
        climate = "arid", gravity = "1 standard", terrain = "desert", surfaceWater = "1",
        population = "200000", residents = listOf("https://swapi.dev/api/people/1/"),
        films = emptyList(), url = "https://swapi.dev/api/planets/1/",
    )
}
