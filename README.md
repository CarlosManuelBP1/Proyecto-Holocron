# Holocrón Galáctico

Proyecto Android en Kotlin y Jetpack Compose. La versión académica está protegida por la etiqueta `v1.0.0-taller`; la versión ampliada 2.0 convierte el proyecto en un explorador de las seis categorías de SWAPI sin alterar los experimentos originales.

## Funcionalidades implementadas

- Home con acceso a personajes y películas.
- Lista paginada de personajes, búsqueda en servidor y estado vacío.
- Detalle por id real con planeta natal y títulos de películas.
- Películas ordenadas por episodio desde el Repository.
- Estados Loading, Success y Error con reintento.
- Navegación `home`, `personajes`, `detalle/{id}` y `peliculas`.
- Tema Material 3 oscuro con acentos amarillos.
- Recuperación ante fallos de red, reintento y conservación de datos paginados.
- Detalle concurrente con `coroutineScope`, `async` y `awaitAll`.
- ViewModels desacoplados mediante `StarWarsDataSource` y pruebas con `FakeRepository`.
- Catálogos de planetas, naves, vehículos y especies con listado, búsqueda en servidor, paginación, detalle, vacío, error y reintento.
- Home de dos columnas con accesos a las seis categorías.
- Navegación relacionada por ids reales con nombres obtenidos de SWAPI para personajes, planetas, especies, vehículos, naves y películas.
- Caché LRU temporal en memoria, segura ante concurrencia, que evita repetir resoluciones de nombres y separa claves por tipo e id.
- Películas relacionadas filtradas por los ids del recurso y ordenadas por episodio.
- Tarjetas compactas y secciones desplegables para relaciones numerosas; traducciones centralizadas de descripciones y unidades comunes.
- Contratos pequeños (`PlanetasDataSource`, `NavesDataSource`, `VehiculosDataSource` y `EspeciesDataSource`) para evitar una interfaz monolítica.

## Arquitectura

La aplicación usa MVVM y una arquitectura en capas:

- `data/remote`: contrato Retrofit y DTO que representan el JSON de SWAPI.
- `data/mapper`: conversión segura entre DTO y modelos usados por la app.
- `data/model`: modelos de dominio independientes de Compose.
- `data/repository`: contratos segregados, Repository real, caché de nombres, paginación, ordenamiento y concurrencia estructurada.
- `ui`: pantallas Compose, estados inmutables y ViewModels.
- `di`: contenedor de dependencias manual compartido por las factories.

El flujo principal es `Composable -> ViewModel -> StarWarsDataSource -> StarWarsRepository -> Retrofit`. La respuesta vuelve como `Result`, el ViewModel la transforma en un `UiState` y Compose observa el `StateFlow` con ciclo de vida.

```text
com.sta.holocron
├── data
│   ├── mapper
│   ├── model
│   ├── remote/dto
│   └── repository
├── di
└── ui
    ├── components
    ├── detalle
    ├── format
    ├── home
    ├── navigation
    ├── naves
    ├── peliculas
    ├── personajes
    ├── planetas
    ├── especies
    ├── universo
    ├── vehiculos
    └── theme
```

## Configuración actual

- Kotlin y Jetpack Compose
- Gradle Kotlin DSL
- `minSdk` 26, `targetSdk` 37 y `compileSdk` 37
- Retrofit 2.11.0 y Gson
- Kotlin Coroutines 1.7.3
- Android Lifecycle 2.10.0
- Navigation Compose 2.7.7
- API principal: `https://swapi.dev/api/`

Retrofit, Coroutines y Navigation conservan las versiones del taller. Las cuatro bibliotecas Lifecycle usan 2.10.0. El taller propone 2.7.0, pero el proyecto base moderno (`activity-compose` 1.13.0 y Compose BOM 2026.02.01) hacía que Gradle resolviera transitivamente 2.10.0 por conflicto; se alineó la declaración con la versión realmente seleccionada para no mezclar ni ocultar versiones. El proyecto base ya había sido generado con AGP 9.3.3, Gradle 9.5, Kotlin 2.2.10 y SDK 37; se mantuvieron porque son compatibles con el entorno instalado y no fue necesario degradarlos.

## Ejecución

1. Abrir la carpeta `Proyecto` en Android Studio.
2. Esperar la sincronización de Gradle.
3. Seleccionar un emulador o dispositivo con Android 8.0 (API 26) o superior.
4. Ejecutar la configuración `app`.

También se puede instalar el APK generado con:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

El proyecto no requiere claves: consume la API pública de SWAPI y solo declara el permiso `INTERNET`.

## Capturas reales

Estas imágenes fueron tomadas en el dispositivo físico. La captura de Personajes corresponde a la versión visual definitiva. Las capturas disponibles de Home, Detalle y Películas son evidencia histórica anterior a las mejoras 2.1; se conservan sin presentarlas como representación exacta del formato final.

| Home | Personajes |
|---|---|
| ![Home de Holocrón Galáctico](screenshots/fase-2/01-home.jpeg) | ![Lista definitiva de personajes](screenshots/robustez/e1-recuperacion-reintento.webp) |

| Detalle | Películas |
|---|---|
| ![Detalle de Luke Skywalker](screenshots/fase-2/03-detalle-luke.jpeg) | ![Películas ordenadas por episodio](screenshots/fase-2/04-peliculas-ordenadas.jpeg) |

### Robustez y concurrencia

| E1 sin conexión | E1 recuperado | E2 Logcat sanitizado |
|---|---|---|
| ![Error inicial sin conexión](screenshots/robustez/e1-error-conexion.webp) | ![Lista recuperada mediante reintento](screenshots/robustez/e1-recuperacion-reintento.webp) | ![Fallo y reintento de página 4](screenshots/robustez/e2-logcat-paginacion-reintento-sanitizada.png) |

| Búsqueda vacía | Recurso 404 | Rotación E5 | Medición E6 |
|---|---|---|---|
| ![Estado vacío de xyz](screenshots/robustez/e3-busqueda-xyz-vacia.png) | ![Detalle 17 inexistente](screenshots/robustez/e4-detalle-17-http-404.png) | ![Una petición durante rotación](screenshots/robustez/e5-logcat-rotacion-una-peticion-sanitizada.png) | ![Segunda serie de tiempos](screenshots/robustez/e6-logcat-mediciones-sanitizada.png) |

Los procedimientos y las dos series completas de E6 están en [`ANALISIS.md`](ANALISIS.md). Se conservaron los originales de Logcat localmente y se publican copias en las que solo se ocultó el serial; los registros permanecen intactos.

## Contrato de la API

Contrato observado el **1 de diciembre de 2026** consultando directamente `https://swapi.dev/api/`. La API principal estuvo disponible, por lo que no se cambió al espejo.

### Endpoints comprobados

| Petición | HTTP observado | Resultado relevante |
|---|---:|---|
| `GET people/` | 200 | `count: 82`, 10 resultados, `next` apunta a página 2 |
| `GET people/?page=9` | 200 | 2 resultados; `next: null`; `previous` apunta a página 8 |
| `GET people/?search=sky` | 200 | 3 resultados: Luke, Anakin y Shmi Skywalker |
| `GET people/?search=xyz` | 200 | `count: 0`, `next: null`, `previous: null`, `results: []` |
| `GET people/1/` | 200 | Luke Skywalker; planeta `planets/1/`; películas 1, 2, 3 y 6 |
| `GET people/17/` | 404 | `{"detail":"Not found."}` |
| `GET films/` | 200 | 6 películas; `next: null` |
| `GET planets/?search=tato` | 200 | Tatooine y relaciones mediante URLs |
| `GET starships/2/` | 200 | CR90 corvette; tripulación `30-165` |
| `GET starships/?page=2` | 200 | paginación con `next` y `previous` |
| `GET vehicles/4/` | 200 | Sand Crawler; longitud decimal con espacio final |
| `GET vehicles/?search=speeder` | 200 | 8 coincidencias parciales |
| `GET species/1/` | 200 | Human; planeta de origen y relaciones |
| `GET species/?search=droid` | 200 | valores `n/a` y `homeworld: null` |

### Evidencias visuales del contrato

| Personaje inexistente | Búsqueda sin resultados |
|---|---|
| ![SWAPI people 17 responde HTTP 404](screenshots/api/people-17-http-404.png) | ![SWAPI search xyz responde HTTP 200 vacío](screenshots/api/people-search-xyz-http-200.png) |

### Campos de personajes utilizados

| Campo JSON | Tipo y valores observados/permitidos por el contrato | Tipo de dominio |
|---|---|---|
| `url` | `String` URL, por ejemplo `.../people/1/` | `id: Int`, extraído de la URL |
| `name` | `String` | `nombre: String` |
| `height` | `String`, por ejemplo `"172"` o `"unknown"` | `alturaCm: Int?` |
| `mass` | `String`, por ejemplo `"77"`, `"unknown"`, `"1,358"` | `masaKg: Double?` |
| `birth_year` | `String`, por ejemplo `"19BBY"` o `"unknown"` | `anioNacimiento: String` |
| `gender` | `String`, por ejemplo `"male"`, `"female"` o `"n/a"` | `genero: String` |
| `homeworld` | `String` URL | id temporal para consultar el planeta; resultado final `planetaNatal: String` |
| `films` | arreglo de URLs (`List<String>`) | `peliculas: List<String>` con títulos |

Los DTO mantienen los tipos del JSON. Los mappers convierten números válidos, transforman `unknown`/`n/a` numéricos en `null`, eliminan la coma de miles y extraen ids desde URLs.

### Paginación, búsquedas e identificadores

`people/?page=9` devolvió `next: null`. El Repository lo convierte en `hayMas = false` y `PersonajesScreen` deja de mostrar “Cargar más”. Las búsquedas se hacen en servidor mediante `search`. Una búsqueda vacía de resultados sigue siendo HTTP 200 y se representa con `EmptyView`.

`people/17/` devolvió HTTP 404, aunque existen ids mayores como 18. Por tanto, los ids no son posiciones ni una secuencia continua. La app usa el último segmento de `url`, nunca el índice de una lista.

### Orden de películas

`films/` devolvió los episodios en este orden: **4, 5, 6, 1, 2, 3**. `StarWarsRepository.obtenerPeliculas()` los ordena por `episodio` y entrega **1, 2, 3, 4, 5, 6**. `PeliculasScreen` conserva ese orden sin aplicar lógica de negocio.

### Evidencia manual

Las capturas del navegador de `people/17/` y `people/?search=xyz` están disponibles en `screenshots/api/` y muestran respectivamente HTTP 404 y HTTP 200 con `results: []`.

## Pruebas

Las verificaciones automatizadas se ejecutan con:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug lintDebug
```

La suite contiene **40 pruebas**: conserva las 20 académicas y cubre además los cuatro módulos, caché por tipo e id, reutilización y deduplicación concurrente, cancelación, fallos parciales, reintentos, películas relacionadas y formatos en español. La versión académica fue validada en un Nubia NX721J con Android 15; la versión ampliada todavía requiere validación manual y no se presenta como probada físicamente.

## Documentación académica

- [`INVESTIGACION.md`](INVESTIGACION.md): seis temas y fuentes oficiales.
- [`ANALISIS.md`](ANALISIS.md): experimentos E1–E6 y Bonus C.
- [`GUIA_SUSTENTACION.md`](GUIA_SUSTENTACION.md): preguntas, código real y guion del video.
- [`AUDITORIA.md`](AUDITORIA.md): rúbrica, penalizaciones y evidencias pendientes.
- [`EXPANSION.md`](EXPANSION.md): contrato, decisiones, arquitectura, pruebas y guía manual de la Fase 4.
