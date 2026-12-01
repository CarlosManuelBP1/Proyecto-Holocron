# Análisis de robustez, concurrencia y pruebas

Las pruebas se realizaron el 1 de diciembre de 2026 en un Nubia NX721J con Android 15 (API 35). Solo se registran resultados observados. Los instrumentos temporales usados para E4 y E6 fueron retirados después de obtener las evidencias.

## Incidencia del entorno de pruebas: Logcat silencioso

Al principio ADB informaba buffers sin contenido legible. El diagnóstico `adb shell getprop log.tag` mostró la propiedad global en `S` (`Silent`). Tras ejecutar `adb shell setprop log.tag V`, Logcat comenzó a mostrar los registros. Fue una configuración del teléfono, no un defecto de Holocrón; la aplicación ya emitía `Log.d` y `Log.e` correctamente.

Las capturas originales de Android Studio con el serial se conservan localmente y están excluidas de Git. Se generaron copias sanitizadas ocultando únicamente ese identificador, sin modificar los registros ni los resultados.

## E1 — Sin internet desde el inicio

- **Objetivo:** comprobar el error inicial y la recuperación sin reiniciar el proceso.
- **Procedimiento:** abrir Personajes con modo avión, recuperar la conexión y pulsar **Reintentar**.
- **Resultado esperado:** mensaje amigable y carga posterior de la primera página.
- **Resultado observado:** a las 15:27:19.969 se registró `GET people/?page=1`; a las 15:27:20.062, `UnknownHostException`; y a las 15:27:35.857, un nuevo `GET people/?page=1`. El usuario confirmó que el reintento se completó sin reiniciar el proceso.
- **Evidencia real:** `screenshots/robustez/e1-error-conexion.webp`, `e1-recuperacion-reintento.webp` y `e1-logcat-error-reintento-sanitizada.png`.
- **Problemas encontrados:** ninguno pendiente; existen capturas del error, recuperación y Logcat.
- **Correcciones realizadas:** ninguna en la app.
- **Estado:** completada con evidencia visual y Logcat.

## E2 — Pérdida de conexión durante la paginación

- **Objetivo:** conservar los datos existentes y reintentar la misma página sin duplicados.
- **Procedimiento:** cargar tres páginas, desconectar antes de la cuarta, intentar cargarla, reconectar y reintentar.
- **Resultado esperado:** 30 personajes permanecen visibles; la página 4 falla y luego agrega 10 personajes sin duplicar.
- **Resultado observado:** Logcat registró páginas 1, 2 y 3; `GET people/?page=4` a las 15:30:03.481; `UnknownHostException` a las 15:30:03.486; y reintento de página 4 a las 15:30:10.803. El usuario confirmó que los 30 personajes se conservaron y luego se agregaron 10 sin duplicados.
- **Evidencia real:** `screenshots/robustez/e2-logcat-paginacion-reintento-sanitizada.png` y confirmación manual del usuario.
- **Problemas encontrados:** no se localizaron en `screenshots/` las dos nuevas capturas de interfaz anunciadas para conservación y recuperación; la evidencia disponible en el repositorio sigue siendo Logcat más confirmación manual.
- **Correcciones realizadas:** ninguna; el ViewModel ya conservaba la lista y la operación fallida.
- **Estado:** completada funcionalmente; archivos visuales de conservación y recuperación no encontrados.

## E3 — Búsqueda sin resultados

- **Objetivo:** comprobar el estado vacío sin cierre ni pantalla en blanco.
- **Procedimiento:** buscar `xyz` en Personajes.
- **Resultado esperado:** `EmptyView` estable.
- **Resultado observado:** el NX721J mostró «Ningún registro del Holocrón coincide con «xyz».» y conservó los controles.
- **Evidencia real:** `screenshots/robustez/e3-busqueda-xyz-vacia.png`.
- **Problemas encontrados:** ninguno.
- **Correcciones realizadas:** ninguna.
- **Estado:** completada.

## E4 — Recurso inexistente

- **Objetivo:** convertir HTTP 404 en un mensaje comprensible.
- **Procedimiento:** navegar temporalmente a `detalle/17`.
- **Resultado esperado:** error amigable sin cierre inesperado.
- **Resultado observado:** se mostró «No encontramos ese registro en el Holocrón.» con opción de reintento. El contrato observado confirma que `GET people/17/` responde 404.
- **Evidencia real:** `screenshots/robustez/e4-detalle-17-http-404.png` y `screenshots/api/people-17-http-404.png`.
- **Problemas encontrados:** ninguno en la app.
- **Correcciones realizadas:** el botón temporal fue retirado después de la prueba.
- **Estado:** completada.

## E5 — Rotación durante la carga

- **Objetivo:** comprobar que la recreación de la Activity no duplica el detalle.
- **Procedimiento:** abrir Luke, rotar durante `Loading` y regresar a vertical sin abandonar la pantalla.
- **Resultado esperado:** un inicio, una finalización y datos conservados.
- **Resultado observado:** Logcat registró únicamente `Inicio detalle 1: GET people/1/` a las 15:31:46.712 y `Detalle 1 en 1847 ms` a las 15:31:48.559. Los datos permanecieron visibles.
- **Evidencia real:** `screenshots/robustez/e5-detalle-horizontal.jpeg` y `e5-logcat-rotacion-una-peticion-sanitizada.png`.
- **Problemas encontrados:** ninguno.
- **Correcciones realizadas:** ninguna; `DetalleViewModel` retiene el estado y rechaza el mismo id ya solicitado.
- **Estado:** completada.

## E6 — Comparación secuencial frente a concurrente

- **Objetivo:** medir el beneficio real de resolver planeta y películas con concurrencia estructurada.
- **Procedimiento:** ejecutar tres pares alternados con Luke (id 1), los mismos endpoints y transformaciones, sin caché HTTP configurada. Se midió la llamada completa al Repository con `System.nanoTime()`.
- **Resultado esperado:** la versión concurrente tiende a ser más rápida, aunque la red introduce variación.
- **Resultado observado:** se conservaron las dos ejecuciones completas, sin seleccionar solo la más favorable.
- **Evidencia real:** `screenshots/robustez/e6-mediciones-reales.png` y `e6-logcat-mediciones-sanitizada.png`.
- **Problemas encontrados:** alta variabilidad en el primer par de cada sesión y configuración inicial de Logcat en modo silencioso.
- **Correcciones realizadas:** se habilitó Logcat en el entorno; luego se retiraron el método secuencial, el ViewModel de medición y los botones temporales.
- **Estado:** completada.

### Primera ejecución

| Intento | Secuencial (ms) | Concurrente (ms) |
|---|---:|---:|
| 1 | 566 | 630 |
| 2 | 659 | 331 |
| 3 | 606 | 310 |
| Promedio | 610,3 | 423,7 |

Reducción: **30,6 %**. Aceleración: **1,44×**. Ahorro medio: **186,6 ms**. El primer concurrente fue más lento que el secuencial; el dato se conservó.

### Segunda ejecución desde Logcat

| Intento | Secuencial (ms) | Concurrente (ms) |
|---|---:|---:|
| 1 | 1231 | 305 |
| 2 | 495 | 328 |
| 3 | 609 | 333 |
| Promedio | 778,3 | 322,0 |

Reducción: **58,63 %**. Aceleración: **2,42×**. Ahorro medio: **456,3 ms**.

En conjunto, las seis mediciones promedian 694,3 ms secuenciales y 372,8 ms concurrentes: reducción aproximada de 46,3 % y aceleración de 1,86×. La hipótesis de `INVESTIGACION.md` era 1.800 frente a 600 ms (3×) suponiendo 300 ms constantes por petición. En la práctica influyen reutilización de conexiones, latencias distintas por endpoint, servidor, señal, planificación de coroutines y calentamiento. La teoría explica la tendencia, no predice un valor fijo.

## Bonus C — Pruebas unitarias del ViewModel

Se creó `StarWarsDataSource`, que declara las cuatro operaciones públicas consumidas por los ViewModels. `StarWarsRepository` implementa la interfaz y sigue encapsulando Retrofit, mappers, errores y concurrencia. `AppContainer` construye la implementación real, mientras los tres ViewModels reciben la abstracción por constructor. Así se conserva la inyección manual y se aplica inversión de dependencias.

`FakeApi` sustituye el servicio Retrofit, pero todavía prueba el Repository real y sus mappers. Es útil para comprobar la integración entre datos remotos y Repository. `FakeRepository`, en cambio, sustituye directamente el origen de datos que recibe el ViewModel: entrega modelos de dominio y `Result` controlados, no realiza HTTP y permite concentrarse exclusivamente en las transiciones de `UiState`.

Las pruebas nuevas de `PersonajesViewModel` verifican:

1. Carga inicial exitosa → `Success`.
2. Búsqueda sin coincidencias → `Empty`.
3. Fallo de red inicial → `Error` con mensaje amigable.
4. Reintento después del error → `Success` y dos solicitudes registradas.

Se reutilizan `MainDispatcherRule`, `Dispatchers.setMain`, `runTest` y `advanceUntilIdle`. Las 16 pruebas anteriores se conservaron; la suite completa quedó en 20 pruebas.
