# Guía de sustentación — Holocrón Galáctico

Los números de línea corresponden al commit del Bonus C. Conviene explicar las ideas con palabras propias y usar el código como apoyo, no memorizarlo literalmente.

La primera parte de esta guía corresponde a la versión académica `v1.0.0-taller`. La sección “Versión ampliada” describe las mejoras posteriores y no debe confundirse con los requisitos o evidencias originales del taller.

## 1. ¿Cuál es el recorrido completo de Cargar más?

**Explicación sencilla.** El botón avisa al ViewModel. Este comprueba que exista otra página y que no haya una carga en curso, pide la página siguiente, elimina ids repetidos y publica un estado nuevo. Compose observa ese estado y redibuja la lista.

**Explicación técnica.** `cargarMas()` solo actúa sobre `Success`, bloquea solicitudes simultáneas, conserva una versión de operación, llama a `StarWarsDataSource`, combina con `distinctBy { it.id }` y mantiene la lista si falla.

```kotlin
if (!estadoActual.hayMas || estadoActual.cargandoMas || ultimaConsulta.isNotBlank()) return
repository.obtenerPersonajes(siguientePagina).fold(
    onSuccess = { pagina ->
        personajes = (estadoVigente.personajes + pagina.personajes)
            .distinctBy { it.id }
    },
)
```

**Ubicación:** `PersonajesViewModel.kt`, líneas 34–72.
**Demostración:** cargar tres páginas, desconectar la red antes de la cuarta y mostrar que los 30 anteriores permanecen; reconectar y reintentar.

## 2. ¿Cómo se convierte `unknown` en `null` y luego en “Desconocido”?

**Explicación sencilla.** La capa de datos intenta convertir el texto a número. Como `unknown` no es número, obtiene `null`. La capa de presentación convierte ese `null` en una etiqueta legible.

**Explicación técnica.** Los mappers eliminan separadores de miles y usan conversiones seguras, nunca `!!`. El dominio conserva ausencia como tipo nullable; el formateador decide el texto visible.

```kotlin
fun String.aDoubleONull(): Double? = replace(",", "").toDoubleOrNull()
private fun String.aIntONull(): Int? = replace(",", "").toIntOrNull()
```

**Ubicación:** `StarWarsMappers.kt`, líneas 13–15; `FormatosPresentacion.kt`, líneas 7–16 y 52–57.
**Demostración:** abrir Tarkin y explicar por qué un dato desconocido no causa una excepción; mencionar la prueba `convierte unknown a null`.

## 3. ¿Cómo se cambia la URL base al espejo de SWAPI?

**Explicación sencilla.** Solo se cambia la constante de Retrofit; los endpoints siguen siendo relativos.

**Explicación técnica.** `StarWarsApiService` declara rutas como `people/`. `RetrofitClient` las resuelve respecto de `BASE_URL`, que debe terminar en `/`.

```kotlin
private const val BASE_URL = "https://swapi.dev/api/"
Retrofit.Builder().baseUrl(BASE_URL)
```

**Ubicación:** `RetrofitClient.kt`, líneas 6–14.
**Demostración:** señalar la constante y explicar que el espejo se sustituiría allí, sin modificar ViewModels ni Composables.

## 4. ¿Qué cancela las peticiones al salir del detalle?

**Explicación sencilla.** La carga pertenece al ViewModel. Cuando el ViewModel se elimina definitivamente, su `viewModelScope` cancela el trabajo. Una rotación no elimina el ViewModel, por eso la solicitud continúa.

**Explicación técnica.** La coroutine se inicia en `viewModelScope`. El Repository relanza `CancellationException`, evitando convertir una cancelación en error de UI. Si se solicita otro id, también se cancela el `Job` anterior.

```kotlin
trabajo?.cancel()
trabajo = viewModelScope.launch {
    repository.obtenerDetalle(id)
}
```

```kotlin
} catch (exception: CancellationException) {
    throw exception
}
```

**Ubicación:** `DetalleViewModel.kt`, líneas 36–56; `StarWarsRepository.kt`, líneas 22–33.
**Demostración:** entrar al detalle y volver. Explicar la diferencia entre volver, rotar y cerrar el proceso.

## 5. ¿Qué pasa si falla una petición concurrente?

**Explicación sencilla.** Si planeta o una película falla, el grupo completo del detalle falla; no se muestra un detalle incompleto.

**Explicación técnica.** `coroutineScope` aplica concurrencia estructurada. Una excepción de un hijo cancela los hermanos y se propaga. `safeCall` la convierte en `Result.failure`, salvo las cancelaciones, que se relanzan.

```kotlin
coroutineScope {
    val planeta = async { api.getPlaneta(...) }
    val peliculas = personaje.films.map { async { api.getPelicula(...) } }
    personaje.toDetalle(
        planeta = planeta.await().name,
        peliculas = peliculas.awaitAll().map { it.title },
    )
}
```

**Ubicación:** `StarWarsRepository.kt`, líneas 46–67.
**Demostración:** activar modo avión durante una carga y mostrar el mensaje de error; aclarar que no quedan coroutines huérfanas.

## 6. ¿Cómo se evitan peticiones duplicadas durante la rotación?

**Explicación sencilla.** La Activity se recrea, pero el ViewModel se conserva. Cuando la pantalla vuelve a pedir el mismo id, el ViewModel reconoce que ya lo solicitó y no repite la red.

**Explicación técnica.** `ultimoIdSolicitado` vive en el ViewModel y `cargar(id)` retorna si coincide. La prueba E5 mostró un solo inicio y una sola finalización durante la rotación.

```kotlin
private var ultimoIdSolicitado: Int? = null

fun cargar(id: Int) {
    if (ultimoIdSolicitado == id) return
    cargarInterno(id)
}
```

**Ubicación:** `DetalleViewModel.kt`, líneas 23–30.
**Demostración:** enseñar en `ANALISIS.md` los registros de E5: un inicio y `Detalle 1 en 1847 ms`.

## 7. ¿Cómo se relaciona la investigación con las decisiones del código?

**Explicación sencilla.** Cada concepto investigado terminó convertido en una decisión visible: capas, estado único, Repository, mappers, coroutines y mensajes de error.

**Explicación técnica.** La arquitectura separa UI y datos; UDF usa `StateFlow`; DTO y mapper aíslan SWAPI; `sealed interface` modela estados; `coroutineScope` estructura el detalle; `Result` transporta fallos. Bonus C agrega inversión de dependencias mediante `StarWarsDataSource`.

```kotlin
interface StarWarsDataSource {
    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes>
    suspend fun buscarPersonajes(texto: String): Result<List<Personaje>>
    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje>
    suspend fun obtenerPeliculas(): Result<List<Pelicula>>
}
```

**Ubicación:** `StarWarsDataSource.kt`, líneas 8–13; `INVESTIGACION.md`, temas 1–6.
**Demostración:** recorrer los paquetes y mostrar que `data` no importa `ui` y que los Composables no llaman Retrofit.

## Preguntas técnicas adicionales

### ¿Qué diferencia hay entre DTO y modelo de dominio?

El DTO replica el JSON, incluso tipos incómodos como `mass: String`. El modelo de dominio usa tipos útiles como `masaKg: Double?`. El mapper es la frontera entre ambos.

### ¿Qué hace Retrofit?

Convierte la interfaz anotada `StarWarsApiService` en una implementación HTTP. Gson transforma JSON en DTOs. Retrofit no debe usarse directamente desde la UI.

### ¿Qué aporta MVVM?

La View dibuja y emite eventos; el ViewModel mantiene `UiState` y coordina operaciones; el modelo y Repository representan datos y reglas. Esto facilita rotación y pruebas.

### ¿Por qué `MutableStateFlow` es privado?

Solo el ViewModel puede modificar el estado. La UI recibe `StateFlow`, observa cambios y no puede crear estados incoherentes. Ejemplo: `PersonajesViewModel.kt`, líneas 20–21.

### ¿Qué hace la inyección manual?

`AppContainer` construye `StarWarsRepository(RetrofitClient.api)` una vez y las factories lo entregan a los ViewModels. No se necesita una librería adicional. Ubicación: `AppContainer.kt`, líneas 7–10.

### ¿Por qué existe un Repository?

Centraliza acceso, errores, mapeo, orden y concurrencia. Así la UI no conoce HTTP y puede probarse con otra implementación del contrato.

### ¿Qué diferencia hay entre `FakeApi` y `FakeRepository`?

`FakeApi` reemplaza Retrofit y permite probar Repository más mappers. `FakeRepository` reemplaza toda la capa de datos y entrega modelos de dominio controlados para probar solo el ViewModel, sin HTTP.

### ¿Qué ventaja tiene depender de una interfaz?

El ViewModel conoce capacidades, no una clase concreta. Producción usa `StarWarsRepository`; pruebas usan `FakeRepository`. Las pruebas Success, Empty, Error y reintento están en `PersonajesViewModelBonusTest.kt`, líneas 20–85.

### ¿Qué comprobaron las pruebas de mappers?

Extracción de ids, eliminación de comas de miles y conversión de `unknown` a `null`. Esto protege las reglas más propensas a errores de formato.

## Versión ampliada — preguntas de sustentación

### ¿Cómo evita la caché confundir una persona y un planeta con id 1?

La clave no es solamente el número: usa `ClaveRecurso(tipo, id)`. Por eso `PERSONA/1` y `PLANETA/1` son entradas independientes. La prueba de separación por tipo demuestra esta condición.

### ¿Cómo se evitan dos peticiones simultáneas para el mismo nombre?

La primera coroutine registra un `CompletableDeferred` en un mapa protegido por `Mutex`. Las siguientes encuentran esa solicitud y esperan el mismo resultado. Al finalizar se retira del mapa; los éxitos pasan a la caché LRU y los fallos quedan disponibles para reintento.

### ¿Por qué se limita la concurrencia a cuatro resoluciones?

Una sección puede contener muchos residentes o pilotos. `Semaphore(4)` evita disparar todas las llamadas al mismo tiempo, reduce presión sobre SWAPI y mantiene concurrencia estructurada sin volver secuencial toda la carga.

### ¿Qué pasa si falla solamente un nombre relacionado?

Cada relación tiene su propio estado. El detalle principal y los nombres exitosos siguen visibles; la tarjeta fallida ofrece reintento. `CancellationException` no se convierte en error: se propaga para respetar el ciclo de vida.

### ¿Cómo se muestran únicamente las películas relacionadas?

La navegación transporta el conjunto de ids reales. `PeliculasViewModel` solicita al Repository solo esos ids, y el Repository transforma y ordena las respuestas por episodio antes de entregarlas a Compose.

### ¿Dónde se traducen los valores descriptivos?

`FormatosUniverso.kt` centraliza equivalencias conocidas, valores especiales, rangos y unidades. Los Composables solo solicitan el texto presentable; los nombres propios, modelos y fabricantes no se traducen.

## Guion del video obligatorio — máximo 3 minutos

### 0:00–0:20 — Presentación

“Holocrón Galáctico es una aplicación Android en Kotlin y Jetpack Compose que consulta SWAPI. Usa MVVM, arquitectura por capas, Retrofit, coroutines y navegación por identificadores reales.”

Mostrar Home y los paquetes principales.

### 0:20–1:10 — Funcionalidad

Entrar en Personajes, buscar `sky`, abrir Luke y mostrar planeta y películas. Volver, limpiar la búsqueda, cargar otra página y señalar que no aparecen duplicados. Buscar `xyz` para mostrar `EmptyView`.

### 1:10–1:35 — Películas y navegación

Abrir Películas, mostrar episodios 1–6 ordenados y usar Volver. Explicar que el orden se hace en Repository, no en Compose.

### 1:35–2:15 — Arquitectura y concurrencia

Mostrar `StarWarsDataSource`, `StarWarsRepository.obtenerDetalle` y `DetalleViewModel`. Explicar DTO → mapper → dominio → UiState y señalar `coroutineScope`, `async`, `awaitAll`.

### 2:15–2:40 — Robustez

Mostrar `ANALISIS.md`: E1/E2, 404, rotación con una sola petición y dos series de E6. Aclarar que la aceleración varió entre 1,44× y 2,42×, frente a la hipótesis simplificada de 3×.

### 2:40–3:00 — Pruebas y cierre

Mostrar las 20 pruebas y explicar `FakeRepository`: “Los ViewModels dependen de una interfaz, por eso pruebo Success, Empty, Error y reintento sin internet real”. Cerrar con el resultado de compilación y Lint.

Este guion describe la demostración académica. Para presentar la versión ampliada, añadir después una sección identificada como “Versión 2.0” con las seis categorías, relaciones por nombre y caché; no reutilizar capturas antiguas como evidencia de esa ampliación.
