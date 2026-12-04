package com.sta.holocron.ui.format

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatosUniversoTest {
    @Test
    fun `traduce listas de colores comunes`() {
        assertEquals("Azul, verde, amarillo", traducirDescripcion("blue, green, yellow"))
    }

    @Test
    fun `traduce clima terreno y clasificacion`() {
        assertEquals("Árido", traducirDescripcion("arid"))
        assertEquals("Bosques, montañas", traducirDescripcion("forests, mountains"))
        assertEquals("Mamífero", traducirDescripcion("mammal"))
    }

    @Test
    fun `maneja especiales e indefinite sin inventar`() {
        assertNull(traducirDescripcion("unknown"))
        assertNull(traducirDescripcion("n/a"))
        assertEquals("Indefinida", formatearMedidaUniverso("indefinite", "años"))
    }

    @Test
    fun `conserva rangos y adapta separadores`() {
        assertEquals("30–165", formatearNumeroUniverso("30-165"))
        assertEquals("1.000", formatearNumeroUniverso("1,000"))
        assertEquals("36,8 m", formatearMedidaUniverso("36.8", "m"))
    }
}
