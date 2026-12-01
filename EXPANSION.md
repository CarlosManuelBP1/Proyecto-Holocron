# Expansión del Holocrón Galáctico

## Alcance

La Fase 4 amplía la aplicación desde personajes y películas hasta las seis categorías públicas de SWAPI. Se añadieron planetas, naves espaciales, vehículos y especies. Cada módulo ofrece listado, búsqueda explícita en servidor, paginación, detalle, estados de carga/vacío/error y reintento. No se añadieron imágenes, APIs, persistencia ni dependencias.

La versión académica anterior permanece en `main` y en la etiqueta `v1.0.0-taller`. El desarrollo vive exclusivamente en `feat/universe-expansion`.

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

Una única instancia de `StarWarsRepository` implementa esos contratos y `AppContainer` la entrega con el tipo mínimo que necesita cada ViewModel. Esto mantiene la inyección manual y evita repositorios duplicados.

`CatalogoViewModel<T>` reúne el comportamiento común: primera página, búsqueda, paginación sin duplicados, protección frente a peticiones simultáneas, conservación de datos ante error de página, cancelación de operaciones antiguas y reintento. Los cuatro ViewModels concretos solo conectan su contrato y su tipo de dominio. Los `StateFlow` públicos son de solo lectura y los `MutableStateFlow` permanecen privados.

## Navegación relacionada

Las relaciones se guardan como ids extraídos de las URLs. La aplicación no resuelve todas las relaciones al abrir un detalle: muestra accesos y solicita el recurso únicamente cuando el usuario pulsa uno. Esto evita consultas masivas y el problema N+1.

- Personaje → planeta, especies, vehículos, naves y películas.
- Planeta → residentes y películas.
- Nave/vehículo → pilotos y películas.
- Especie → planeta, personajes y películas.

Las películas relacionadas abren el catálogo existente, porque esta fase no define un detalle individual de película.

## Pruebas automatizadas

Se conservaron las 20 pruebas anteriores y se añadieron 7:

- Mappers: rangos y ids de naves; espacios y `none` de vehículos; planeta nulo y `n/a` de especies; miles y `unknown` de planetas.
- ViewModel: paginación sin ids duplicados, búsqueda vacía y error recuperable.

Comando final obligatorio:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug lintDebug
```

Resultado real del 1 de diciembre de 2026: `BUILD SUCCESSFUL`; **27 pruebas**, 0 fallos y 0 errores; `assembleDebug` correcto; `lintDebug` correcto. Lint informó 20 advertencias no bloqueantes ya presentes (versiones disponibles, colores de plantilla sin uso y una etiqueta redundante del manifiesto); no se cambiaron dependencias ni recursos fuera del alcance para silenciarlas.

## Pruebas físicas comprobadas

Hasta este cierre no se han reportado pruebas físicas realizadas sobre los cuatro módulos nuevos ni sobre la Home ampliada. Las comprobaciones físicas documentadas en `README.md` y `ANALISIS.md` corresponden a la versión académica anterior, no a esta expansión. Por tanto, no se declara como exitosa ninguna validación manual de la Fase 4.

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

- Resolver bajo demanda los nombres reales de los recursos relacionados, evitando consultas N+1.
- Incorporar una caché temporal exclusivamente en memoria para reutilizar relaciones ya consultadas, sin persistencia local.
- Mejorar la presentación visual de categorías, tarjetas y relaciones sin añadir recursos gráficos externos ni afectar la arquitectura.
