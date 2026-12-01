package com.sta.holocron.ui.format

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatosPresentacionTest {
    @Test
    fun `traduce generos y valores especiales`() {
        assertEquals("Masculino", formatearGenero("male"))
        assertEquals("Femenino", formatearGenero("female"))
        assertEquals("Hermafrodita", formatearGenero("hermaphrodite"))
        assertEquals("Sin género", formatearGenero("none"))
        assertEquals("Desconocido", formatearGenero("unknown"))
        assertEquals("No aplica", formatearGenero("n/a"))
    }

    @Test
    fun `elimina decimales innecesarios y conserva precision`() {
        assertEquals("77 kg", formatearMasaKg(77.0))
        assertEquals("77,5 kg", formatearMasaKg(77.5))
        assertEquals("1358 kg", formatearMasaKg(1358.0))
        assertEquals("Desconocido", formatearMasaKg(null))
    }

    @Test
    fun `presenta anios de nacimiento en notacion espanola`() {
        assertEquals("19 ABY", formatearAnioNacimiento("19BBY"))
        assertEquals("41,9 ABY", formatearAnioNacimiento("41.9BBY"))
        assertEquals("Desconocido", formatearAnioNacimiento("unknown"))
        assertEquals("No aplica", formatearAnioNacimiento("n/a"))
    }

    @Test
    fun `presenta fecha ISO en formato legible`() {
        assertEquals("25 de mayo de 1977", formatearFechaEstreno("1977-05-25"))
        assertEquals("fecha inválida", formatearFechaEstreno("fecha inválida"))
    }

    @Test
    fun `formatea altura y texto desconocido`() {
        assertEquals("172 cm", formatearAlturaCm(172))
        assertEquals("Desconocido", formatearAlturaCm(null))
        assertEquals("No aplica", textoPresentable("n/a"))
    }
}
