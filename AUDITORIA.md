# Auditoría final y autoevaluación

Esta es una autoevaluación técnica basada en la rúbrica del taller; no sustituye la calificación del profesor.

## Rúbrica

| Criterio | Referencia | Evidencia observada | Estado |
|---|---:|---|---|
| Investigación | 20 | Seis temas, preguntas respondidas, fuentes oficiales y ejemplos del código | Cumplido |
| Contrato API | 5 | Endpoints, tipos, paginación, búsqueda, ids y HTTP 404 observados | Cumplido; capturas de navegador pendientes |
| Capa de datos | 20 | Retrofit, DTO, mappers, modelos, Repository, `Result` y cancelación | Cumplido |
| ViewModels y UiState | 20 | Tres ViewModels, estados sellados, UDF, reintentos y control de solicitudes | Cumplido |
| UI y navegación | 15 | Cuatro pantallas, estados comunes, Material 3 y rutas solo con id | Cumplido |
| Concurrencia | 10 | `coroutineScope`, `async`, `awaitAll` y dos series E6 reales | Cumplido |
| Robustez | 10 | E1–E6 ejecutados y documentados | Funcionalmente cumplido; faltan capturas visuales de recuperación E1/E2 |
| Bonus C | +15 | Interfaz, FakeRepository y pruebas Success, Empty, Error y reintento | Cumplido |

La evidencia disponible respalda todos los comportamientos obligatorios. Los puntos señalados como pendientes son documentales, no deben presentarse como evidencia inexistente ni como calificación oficial.

## Auditoría de penalizaciones

| Requisito | Verificación | Resultado |
|---|---|---|
| Compilación | `assembleDebug` | Exitosa |
| Pruebas | `testDebugUnitTest` | 20 pruebas, 0 fallos y 0 errores |
| Lint | `lintDebug` | Exitoso |
| Sin `!!` | búsqueda en `app/` | No encontrado |
| `MutableStateFlow` no público | revisión de los tres ViewModels | Todas las instancias son privadas; se expone `StateFlow` |
| Sin red desde Composables | revisión de `ui/` | Retrofit y Repository no se invocan desde pantallas |
| Sin orden/filtro de negocio en Composables | revisión de pantallas | El orden de películas está en Repository |
| Sin `try/catch` de red en UI | revisión de `ui/` | Los errores llegan como `Result` y se traducen en ViewModel |
| `data` no importa `ui` | búsqueda de imports | No encontrado |
| Ids reales | `idDesdeUrl()` | Extraídos del último segmento de URL |
| Valores especiales | mappers y formateadores | `unknown`, `n/a` y comas de miles cubiertos |
| Orden de películas | `sortedBy { it.episodio }` | En Repository |
| Cancelación | `safeCall` | `CancellationException` se relanza |
| Concurrencia estructurada | detalle | Usa `coroutineScope`, `async` y `awaitAll` |
| Navegación | `HolocronNavHost` | Detalle recibe únicamente `id` |
| Rotación | E5 | Un inicio y una finalización para Luke |
| Sin persistencia local | dependencias y código | No existe Room |
| Sin instrumentos temporales | búsqueda de símbolos E4/E6 | Botón 17, método secuencial y medidor retirados |
| Sin archivos locales o credenciales | `.gitignore` y archivos versionados | `local.properties`, builds, claves y cachés excluidos |

## Evidencias pendientes o privadas

- No existen capturas de la interfaz después de recuperar E1 ni durante/después de E2; sí existen Logcat y confirmación manual.
- Las capturas de Logcat contienen el serial del dispositivo y se conservaron localmente sin publicarlas.
- Faltan las capturas de navegador solicitadas para `people/17/` y `people/?search=xyz`.
- El video de máximo tres minutos está guionizado, pero no grabado.
- `feat/testing-delivery` no debe fusionarse a `main` hasta la revisión del estudiante.
