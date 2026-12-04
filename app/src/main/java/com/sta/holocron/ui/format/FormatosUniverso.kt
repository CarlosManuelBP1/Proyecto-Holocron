package com.sta.holocron.ui.format

private val traducciones = mapOf(
    "black" to "negro", "blonde" to "rubio", "blond" to "rubio", "brown" to "marrón",
    "blue" to "azul", "green" to "verde", "red" to "rojo", "yellow" to "amarillo",
    "orange" to "naranja", "white" to "blanco", "grey" to "gris", "gray" to "gris",
    "hazel" to "avellana", "amber" to "ámbar", "gold" to "dorado", "golden" to "dorado",
    "pale" to "pálido", "fair" to "claro", "dark" to "oscuro", "tan" to "bronceado",
    "arid" to "árido", "temperate" to "templado", "frozen" to "helado", "hot" to "caluroso",
    "murky" to "pantanoso", "tropical" to "tropical", "frigid" to "gélido",
    "desert" to "desierto", "deserts" to "desiertos", "grasslands" to "praderas",
    "mountains" to "montañas", "jungle" to "selva", "rainforests" to "bosques tropicales",
    "tundra" to "tundra", "ocean" to "océano", "oceans" to "océanos", "swamp" to "pantano",
    "forests" to "bosques", "lakes" to "lagos", "cityscape" to "paisaje urbano",
    "barren" to "estéril", "gas giant" to "gigante gaseoso", "rock" to "roca",
    "mammal" to "mamífero", "reptile" to "reptil", "amphibian" to "anfibio",
    "insectoid" to "insectoide", "gastropod" to "gasterópodo", "artificial" to "artificial",
    "sentient" to "sintiente", "reptilian" to "reptiliano",
    "starfighter" to "caza estelar", "space transport" to "transporte espacial",
    "freighter" to "carguero", "assault starfighter" to "caza estelar de asalto",
    "patrol craft" to "nave de patrulla", "yacht" to "yate", "cruiser" to "crucero",
    "wheeled" to "con ruedas", "repulsorcraft" to "repulsor", "airspeeder" to "aerodeslizador",
    "speeder" to "deslizador", "walker" to "caminante", "transport" to "transporte",
    "indefinite" to "indefinida",
)

fun traducirDescripcion(valor: String?): String? {
    val limpio = valor?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (limpio.lowercase() in setOf("unknown", "n/a", "none")) return null
    return limpio.split(',').joinToString(", ") { parte ->
        val normalizado = parte.trim().lowercase()
        traducciones[normalizado] ?: parte.trim().replaceFirstChar { it.titlecase() }
    }.replaceFirstChar { it.titlecase() }
}

fun formatearNumeroUniverso(valor: String?): String? {
    val limpio = valor?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (limpio.lowercase() in setOf("unknown", "n/a", "none")) return null
    if (limpio.equals("indefinite", ignoreCase = true)) return "Indefinida"
    return limpio.split('-').joinToString("–") { parte ->
        val numero = parte.trim()
        when {
            Regex("^\\d{1,3}(,\\d{3})+$").matches(numero) -> numero.replace(',', '.')
            Regex("^\\d+\\.\\d+$").matches(numero) -> numero.replace('.', ',')
            else -> numero
        }
    }
}

fun formatearMedidaUniverso(valor: String?, unidad: String): String? =
    formatearNumeroUniverso(valor)?.let { formateado ->
        if (Regex("^\\d[\\d.,]*(?:–\\d[\\d.,]*)?$").matches(formateado)) "$formateado $unidad"
        else formateado
    }
