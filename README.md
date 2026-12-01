# Holocrón Galáctico

Proyecto académico Android en Kotlin y Jetpack Compose. La implementación actual cubre las partes 1 a 5 del taller: investigación, contrato de SWAPI, capa de datos, ViewModels, interfaz Compose y navegación.

## Funcionalidades implementadas

- Home con acceso a personajes y películas.
- Lista paginada de personajes, búsqueda en servidor y estado vacío.
- Detalle por id real con planeta natal y títulos de películas.
- Películas ordenadas por episodio desde el Repository.
- Estados Loading, Success y Error con reintento.
- Navegación `home`, `personajes`, `detalle/{id}` y `peliculas`.
- Tema Material 3 oscuro con acentos amarillos.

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

### Evidencia manual pendiente

El taller exige capturas del navegador de `people/17/` y `people/?search=xyz`. Las respuestas se comprobaron por HTTP, pero no se fabricaron capturas: deben tomarse manualmente y guardarse en `screenshots/` durante la revisión en Android Studio/navegador.
