# Expansión del Holocrón Galáctico

## Alcance

La Fase 4 amplía la aplicación desde personajes y películas hasta las seis categorías públicas de SWAPI. Se añadieron planetas, naves espaciales, vehículos y especies. Cada módulo ofrece listado, búsqueda explícita en servidor, paginación, detalle, estados de carga/vacío/error y reintento. No se añadieron imágenes, APIs, persistencia ni dependencias.

La versión académica anterior permanece protegida por la etiqueta `v1.0.0-taller`. La ampliación se desarrolló incrementalmente en `feat/universe-expansion` antes de su publicación definitiva.

## Contrato verificado

El 1 de diciembre de 2026 se consultaron la [documentación oficial de SWAPI](https://swapi.dev/documentation) y respuestas reales. Se observaron:

| Recurso | Lista/búsqueda/detalle | Casos relevantes observados |
|---|---|---|
| Planetas | `planets/`, `?search=tato`, `planets/1/` | relaciones en `residents` y `films`; Tatooine se confirmó mediante búsqueda después de un fallo DNS aislado de la petición directa |
| Naves | `starships/`, `?page=2`, `starships/2/` | rango `crew: "30-165"`, `unknown`, `n/a`, paginación |
| Vehículos | `vehicles/`, `?search=speeder`, `vehicles/4/` | `none`, `unknown`, decimales y espacios finales |
| Especies | `species/`, `?search=droid`, `species/1/` | `homeworld: null`, `n/a`, `indefinite`, listas de relaciones |

Los DTO conservan los tipos JSON. Los mappers recortan espacios, convierten `unknown`, `n/a`, `none` y vacíos en ausencia de dato, preservan rangos y separadores de miles como texto, y extraen ids reales de URLs. Así no se inventan números ni se pierde un rango como `30-165`.

## Arquitectura

`StarWarsApiService` declara los endpoints Retrofit. `StarWarsRepository` centraliza `safeCall`, relanza `CancellationException`, registra las peticiones y transforma DTOs a dominio. Para evitar que `StarWarsDataSource` crezca sin límite, cada módulo expone una interfaz pequeña:

- `PlanetasDataSource`
- `NavesDataSource`
- `VehiculosDataSource`
- `EspeciesDataSource`

Una única instancia de `StarWarsRepository` implementa esos contratos y `AppContainer` la entrega con el tipo mínimo que necesita cada ViewModel. Esto mantiene la inyección manual y evita repositorios duplicados. `NombresRecursosDataSource` expone únicamente la resolución de nombres, sin obligar a los ViewModels a depender del Repository concreto.

`CatalogoViewModel<T>` reúne el comportamiento común: primera página, búsqueda, paginación sin duplicados, protección frente a peticiones simultáneas, conservación de datos ante error de página, cancelación de operaciones antiguas y reintento. Los cuatro ViewModels concretos solo conectan su contrato y su tipo de dominio. Los `StateFlow` públicos son de solo lectura y los `MutableStateFlow` permanecen privados.

## Navegación relacionada

Las relaciones conservan ids extraídos de las URLs, pero muestran nombres reales consultados en SWAPI. `RelacionesViewModel` carga cada nombre como estado independiente; un fallo secundario no oculta el detalle ni los nombres exitosos y puede reintentarse individualmente.

- Personaje → planeta, especies, vehículos, naves y películas.
- Planeta → residentes y películas.
- Nave/vehículo → pilotos y películas.
- Especie → planeta, personajes y películas.

Las películas relacionadas abren el catálogo existente filtrado por sus ids reales y ordenado por episodio. No se implementó el detalle individual de película porque era opcional y el catálogo filtrado resuelve el requisito sin ampliar innecesariamente la arquitectura.

## Caché y concurrencia

`CacheNombresRecursos` mantiene hasta 160 nombres en memoria mediante una política LRU. La clave combina `TipoRecurso` e id, por lo que `PERSONA/1` y `PLANETA/1` nunca colisionan. Los listados, búsquedas y detalles registran los nombres que ya recibieron de SWAPI.

Un `Mutex` protege la caché y el mapa de solicitudes activas. Si dos coroutines piden simultáneamente el mismo recurso, ambas esperan el mismo `CompletableDeferred` y solo se realiza una llamada. Un `Semaphore` limita a cuatro las resoluciones de nombres concurrentes. La cancelación se relanza y los fallos no se almacenan, permitiendo reintentos posteriores. La caché vive únicamente durante el proceso: no usa Room, archivos ni otras formas de persistencia.

## Presentación e idioma

Las relaciones usan tarjetas oscuras compactas con indicador de navegación. Las secciones con más de cuatro elementos son desplegables y muestran su cantidad. `FormatosUniverso.kt` centraliza traducciones seguras de colores, climas, terrenos, clasificaciones, designaciones y tipos frecuentes, además de números y unidades. Los nombres propios, modelos y fabricantes permanecen sin traducir.

## Pruebas automatizadas

Se conservaron las 27 pruebas anteriores y la suite alcanzó 40 pruebas. Las nuevas verifican:

- Reutilización de caché, claves por tipo e id y solicitudes concurrentes deduplicadas.
- Propagación de cancelación, fallos parciales de relaciones y recuperación mediante reintento.
- Reutilización de nombres obtenidos en listados sin pedir un detalle completo.
- Filtrado y orden por episodio de películas relacionadas.
- Traducciones, valores especiales, rangos, separadores y unidades.

Comando final obligatorio:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug lintDebug
```

Resultado final real del 4 de diciembre de 2026: `BUILD SUCCESSFUL`; **40 pruebas**, 0 fallos y 0 errores; `assembleDebug` correcto; `lintDebug` correcto. Lint informó 20 advertencias no bloqueantes preexistentes relacionadas con versiones disponibles, colores de plantilla sin uso y una etiqueta redundante del manifiesto.

## Pruebas físicas comprobadas

Hasta este cierre no se han reportado pruebas físicas realizadas sobre los cuatro módulos nuevos ni sobre la Home ampliada. Las comprobaciones físicas documentadas en `README.md` y `ANALISIS.md` corresponden a la versión académica anterior, no a esta expansión. Por tanto, no se declara como exitosa ninguna validación manual de la Fase 4.

Se comprobó ADB el 4 de diciembre de 2026, pero la lista de dispositivos estaba vacía. La APK no se instaló ni se inició en el Nubia durante este cierre.

## Validación manual pendiente

Estas comprobaciones requieren Android Studio o un dispositivo y no se declaran realizadas:

1. Abrir las seis tarjetas desde Home y volver desde cada pantalla.
2. En cada módulo, probar una búsqueda con resultados y `xyz`; limpiar el buscador.
3. Cargar al menos dos páginas y confirmar que no aparecen duplicados.
4. Abrir Tatooine, CR90 corvette, Sand Crawler y Human; revisar campos y “No disponible”.
5. Recorrer personaje → planeta → residente y especie → planeta/personaje.
6. Abrir pilotos y películas relacionadas desde nave y vehículo.
7. Rotar durante una carga y verificar en Logcat que no se repite la petición de detalle.
8. Cortar la conexión en carga inicial y paginación; reintentar y comprobar conservación de la lista.
9. Confirmar que Personajes y Películas siguen funcionando sin regresiones.

## Limitaciones deliberadas

- Los enlaces relacionados muestran el tipo y el id antes de abrirse; resolver nombres anticipadamente produciría peticiones N+1.
- No hay detalle de película porque no formaba parte de la expansión solicitada.
- No se incorporaron imágenes, caché local, bonus nuevos ni cambios en `ANALISIS.md`.

## Mejoras futuras

Sin formar parte de la implementación actual, quedan registradas para una fase posterior:

- Evaluar un detalle individual de película si se necesita navegar a reparto, planetas y vehículos desde cada episodio.
- Añadir pruebas instrumentadas de accesibilidad y adaptación visual en varios tamaños de pantalla.
- Incorporar capturas reales de la versión ampliada después de su validación física.
