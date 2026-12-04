package com.sta.holocron.data.repository

import com.sta.holocron.data.model.ClaveRecurso
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import java.util.LinkedHashMap

class CacheNombresRecursos(
    private val capacidadMaxima: Int = 160,
    concurrenciaMaxima: Int = 4,
) {
    private val mutex = Mutex()
    private val semaforo = Semaphore(concurrenciaMaxima)
    private val valores = object : LinkedHashMap<ClaveRecurso, String>(capacidadMaxima, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<ClaveRecurso, String>?): Boolean =
            size > capacidadMaxima
    }
    private val solicitudesActivas = mutableMapOf<ClaveRecurso, CompletableDeferred<Result<String>>>()

    suspend fun registrar(clave: ClaveRecurso, nombre: String) {
        if (nombre.isBlank()) return
        mutex.withLock { valores[clave] = nombre.trim() }
    }

    suspend fun resolver(
        clave: ClaveRecurso,
        forzar: Boolean = false,
        cargar: suspend () -> Result<String>,
    ): Result<String> {
        var nombreCacheado: String? = null
        var propietario = false
        val solicitud = mutex.withLock {
            if (!forzar) nombreCacheado = valores[clave]
            if (nombreCacheado != null) return@withLock null
            solicitudesActivas[clave] ?: CompletableDeferred<Result<String>>().also {
                solicitudesActivas[clave] = it
                propietario = true
            }
        }
        nombreCacheado?.let { return Result.success(it) }
        val diferido = solicitud ?: return Result.failure(IllegalStateException("Solicitud no disponible"))
        if (!propietario) return diferido.await()

        return try {
            val resultado = semaforo.withPermit { cargar() }
            resultado.getOrNull()?.let { registrar(clave, it) }
            diferido.complete(resultado)
            resultado
        } catch (exception: CancellationException) {
            diferido.completeExceptionally(exception)
            throw exception
        } catch (exception: Exception) {
            Result.failure<String>(exception).also(diferido::complete)
        } finally {
            mutex.withLock {
                if (solicitudesActivas[clave] === diferido) solicitudesActivas.remove(clave)
            }
        }
    }
}
