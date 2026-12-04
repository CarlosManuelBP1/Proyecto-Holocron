package com.sta.holocron.data.repository

import com.sta.holocron.data.model.ClaveRecurso
import com.sta.holocron.data.model.TipoRecurso
import kotlinx.coroutines.async
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CacheNombresRecursosTest {
    @Test
    fun `reutiliza un nombre ya resuelto`() = runTest {
        val cache = CacheNombresRecursos()
        val clave = ClaveRecurso(TipoRecurso.PERSONA, 1)
        var peticiones = 0

        repeat(2) {
            cache.resolver(clave) { peticiones += 1; Result.success("Luke Skywalker") }
        }

        assertEquals(1, peticiones)
    }

    @Test
    fun `separa recursos con el mismo id y distinto tipo`() = runTest {
        val cache = CacheNombresRecursos()
        cache.registrar(ClaveRecurso(TipoRecurso.PERSONA, 1), "Luke Skywalker")
        cache.registrar(ClaveRecurso(TipoRecurso.PLANETA, 1), "Tatooine")

        val persona = cache.resolver(ClaveRecurso(TipoRecurso.PERSONA, 1)) { error("No debe cargar") }
        val planeta = cache.resolver(ClaveRecurso(TipoRecurso.PLANETA, 1)) { error("No debe cargar") }

        assertEquals("Luke Skywalker", persona.getOrThrow())
        assertEquals("Tatooine", planeta.getOrThrow())
    }

    @Test
    fun `comparte solicitudes concurrentes del mismo recurso`() = runTest {
        val cache = CacheNombresRecursos()
        val clave = ClaveRecurso(TipoRecurso.NAVE, 12)
        var peticiones = 0
        val cargar: suspend () -> Result<String> = {
            peticiones += 1
            delay(100)
            Result.success("X-wing")
        }

        val primera = async { cache.resolver(clave, cargar = cargar) }
        val segunda = async { cache.resolver(clave, cargar = cargar) }

        assertEquals("X-wing", primera.await().getOrThrow())
        assertEquals("X-wing", segunda.await().getOrThrow())
        assertEquals(1, peticiones)
    }

    @Test
    fun `propaga la cancelacion de una resolucion`() = runTest {
        val cache = CacheNombresRecursos()
        val iniciada = CompletableDeferred<Unit>()
        val trabajo = launch {
            cache.resolver(ClaveRecurso(TipoRecurso.ESPECIE, 1)) {
                iniciada.complete(Unit)
                awaitCancellation()
            }
        }
        iniciada.await()

        trabajo.cancel()
        trabajo.join()

        assertTrue(trabajo.isCancelled)
    }
}
