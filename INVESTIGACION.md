# Investigación — Holocrón Galáctico

> Borrador académico para estudiar y revisar. Alcance actual: partes 1–3 del taller.

## Tema 1 — Arquitectura recomendada por Google

Google recomienda, como mínimo, una **capa de UI** y una **capa de datos**; una capa de dominio es opcional cuando conviene reutilizar lógica compleja. La UI representa el estado y recibe eventos. La capa de datos contiene la información y las reglas para obtenerla o transformarla, normalmente mediante repositorios y fuentes de datos. La capa de dominio, si existe, coordina casos de uso entre UI y datos.

Una fuente única de verdad significa que existe un dueño autorizado de cada dato. En Holocrón, `StarWarsRepository` es la entrada única a los datos remotos: el resto de la app no debería llamar directamente a Retrofit. Como no hay persistencia local, SWAPI es la fuente remota y el Repository entrega modelos limpios.

```text
UI (todavía no implementada)
Composables -> ViewModels -> UiState
                    |
Datos              v
StarWarsRepository -> StarWarsApiService -> SWAPI
          |                    |
        Mappers              DTOs
          |
Modelos: Personaje, DetallePersonaje, Pelicula
```

`HolocronApp` y `AppContainer` ensamblan las dependencias. Los ViewModels, UiState y pantallas del diagrama pertenecen a fases posteriores y aún no existen.

### Fuentes

- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/data-layer

## Tema 2 — MVVM y flujo de datos unidireccional

En Compose, **Model** es la información y la lógica de datos: aquí son los modelos y `StarWarsRepository`. **View** son funciones `@Composable` que dibujan el estado y notifican acciones. **ViewModel** prepara y conserva el estado de una pantalla, responde a eventos y llama al Repository; no dibuja ni conoce controles concretos.

El flujo unidireccional hace que el estado baje del ViewModel a la View y que los eventos suban de la View al ViewModel. El ViewModel debe exponer `StateFlow`, no `MutableStateFlow`, para que solo él pueda escribir. Si un Composable pudiera cambiar el flujo, dos lugares competirían por el mismo dato, podrían saltarse validaciones y aparecer combinaciones incoherentes difíciles de reproducir.

Android conserva la misma instancia del ViewModel durante cambios de configuración, como una rotación, mientras recrea la Activity y su composición. Por eso el estado guardado en el ViewModel continúa disponible; un estado guardado solo con `remember` pertenece a la composición destruida. Esto no equivale a sobrevivir al cierre del proceso.

En esta fase todavía no se implementan `StateFlow`, ViewModels ni Composables; se prepararon `AppContainer` y el Repository que recibirán esos ViewModels en la fase siguiente.

### Fuentes

- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/libraries/architecture/viewmodel

## Tema 3 — Repository, DTO y Mapper

El Repository oculta de dónde vienen los datos y ofrece operaciones con significado para la app. En Holocrón, `StarWarsRepository` concentra paginación, búsqueda, detalle relacionado, manejo de errores y orden de películas. Si SWAPI cambiara por otra API con JSON distinto, se adaptarían el servicio, DTOs y mappers; los futuros ViewModels podrían conservar el mismo contrato del Repository si los modelos de dominio no cambian.

Un DTO refleja el transporte. Por eso `PersonajeDto.mass` es `String`: puede contener `"77"`, `"unknown"` o `"1,358"`. El modelo de dominio `DetallePersonaje.masaKg` es `Double?`: 77.0, `null` o 1358.0. `StarWarsMappers.kt` elimina la coma y usa `toDoubleOrNull()`; también obtiene ids desde las URLs porque el JSON no trae un campo `id`.

La limpieza ocurre en el mapper, dentro de la capa de datos. Así se hace una vez, es comprobable sin interfaz y ninguna pantalla necesita conocer peculiaridades de SWAPI. Hacerla en un Composable mezclaría presentación con transformación y repetiría reglas. DTOs, mappers, dominio y Repository ya están implementados; su consumo desde ViewModels y pantallas pertenece a fases posteriores.

### Fuentes

- https://developer.android.com/topic/architecture/data-layer
- https://square.github.io/retrofit/

## Tema 4 — Modelado de estados de UI

Una `sealed interface` limita los estados a un conjunto conocido y permite que un `when` exhaustivo obligue a atenderlos. Varios booleanos pueden contradecirse: `isLoading=true` y `hasError=true`, por ejemplo. Esa combinación sería un **estado imposible**, porque una pantalla no debería estar simultáneamente en carga inicial y error final. Cada variante sellada contiene únicamente los datos válidos para ese caso.

La lista de personajes necesitará: `Loading`; `Success(personajes, hayMas, cargandoMas, errorPaginacion)`; `Empty(consulta)` para una búsqueda sin coincidencias; y `Error(mensaje)` para un fallo de pantalla completa. Dentro de `Success`, la carga adicional conserva los personajes: `cargandoMas` muestra progreso y `errorPaginacion` informa un fallo sin borrar la lista. Aunque son propiedades de una misma variante, deben mantenerse coherentes, por ejemplo evitando iniciar otra paginación mientras `cargandoMas` sea verdadero.

Ejemplo: con booleanos sueltos sería posible tener una lista vacía marcada a la vez como éxito, error y carga. Con variantes selladas, el valor solo puede ser una variante a la vez y el compilador guía el renderizado. Estos UiState y sus ViewModels **todavía no están implementados** porque corresponden a la Parte 4; aquí se documenta el diseño requerido.

### Fuentes

- https://developer.android.com/topic/architecture/ui-layer

## Tema 5 — Coroutines y concurrencia estructurada

La concurrencia estructurada liga las tareas hijas a un alcance: el padre espera su finalización y, si una falla o el alcance se cancela, las demás se cancelan. En la futura UI, `viewModelScope` ligará trabajos al ciclo de vida del ViewModel. En `StarWarsRepository.obtenerDetalle`, `coroutineScope` agrupa la consulta del planeta y las películas, de modo que no quedan tareas huérfanas.

`launch` inicia trabajo y devuelve un `Job`; sirve cuando no se necesita un valor directo, por ejemplo cuando un ViewModel procesa un evento. `async` devuelve `Deferred<T>` y se usa cuando el resultado será combinado mediante `await`. El Repository usa `async`, `await` y `awaitAll` porque necesita el planeta y los títulos.

Para Luke hay primero una petición obligatoria del personaje (~300 ms). Después quedan una del planeta y cuatro películas. En secuencia serían 300 + (5 × 300) = **1.800 ms**. En paralelo, esas cinco duran aproximadamente la más lenta: 300 + 300 = **600 ms**, sin contar red, servidor y planificación.

`CancellationException` comunica cancelación, no un error de negocio. `safeCall` la relanza para conservar la propagación y permitir que se cancelen correctamente las tareas hermanas; convertirla en `Result.failure` haría parecer que una operación cancelada falló.

### Fuentes

- https://kotlinlang.org/docs/composing-suspending-functions.html
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices

## Tema 6 — Manejo de errores en red

`IOException` representa problemas de transporte: DNS, ausencia de red o tiempo de espera; sin internet puede aparecer `UnknownHostException` u otra subclase. `HttpException` representa una respuesta HTTP no exitosa recibida del servidor. La consulta observada a `people/17/` devolvió HTTP 404, por lo que Retrofit la expondrá como `HttpException`; sin conectividad no hay respuesta HTTP y se espera una `IOException`.

Que el Repository devuelva `Result<T>` da un único contrato explícito de éxito o fallo. Los futuros ViewModels podrán usar `fold` y traducir la causa a estado de UI sin repetir `try/catch`. `StarWarsRepository.safeCall` captura excepciones ordinarias y relanza `CancellationException`. Esto no elimina la causa: `Result.failure` conserva el `Throwable` para decidir el mensaje.

Mensajes propuestos:

- Sin internet: “Sin conexión. Revisa tu internet e inténtalo de nuevo.”
- 404: “No encontramos ese registro en el Holocrón.”
- 5xx: “El servidor tuvo un problema. Inténtalo más tarde.”

El manejo técnico con `Result` ya está implementado. La conversión de excepciones en estos mensajes y su presentación pertenecen a ViewModels/UI de fases posteriores, por lo que aún no existen.

### Fuentes

- https://square.github.io/retrofit/2.x/retrofit/retrofit2/HttpException.html
- https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/io/IOException.html
