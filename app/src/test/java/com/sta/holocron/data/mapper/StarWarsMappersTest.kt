package com.sta.holocron.data.mapper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StarWarsMappersTest {
    @Test
    fun `extrae id de URL de personaje`() {
        assertEquals(1, "https://swapi.dev/api/people/1/".idDesdeUrl())
    }

    @Test
    fun `extrae id de dos digitos de URL de planeta`() {
        assertEquals(10, "https://swapi.dev/api/planets/10/".idDesdeUrl())
    }

    @Test
    fun `convierte masa con separador de miles`() {
        assertEquals(1358.0, "1,358".aDoubleONull())
    }

    @Test
    fun `convierte unknown a null`() {
        assertNull("unknown".aDoubleONull())
    }
}
