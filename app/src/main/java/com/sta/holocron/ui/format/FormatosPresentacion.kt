package com.sta.holocron.ui.format

import java.math.BigDecimal
import java.time.LocalDate

fun formatearGenero(valor: String): String = when (valor.trim().lowercase()) {
    "male" -> "Masculino"
    "female" -> "Femenino"
    "hermaphrodite" -> "Hermafrodita"
    "none" -> "Sin género"
    "unknown", "" -> "Desconocido"
    "n/a" -> "No aplica"
    else -> valor.trim().replaceFirstChar { it.titlecase() }
}

fun formatearAlturaCm(valor: Int?): String = valor?.let { "$it cm" } ?: "Desconocido"

fun formatearMasaKg(valor: Double?): String {
    if (valor == null) return "Desconocido"
    val numero = BigDecimal.valueOf(valor)
        .stripTrailingZeros()
        .toPlainString()
        .replace('.', ',')
    return "$numero kg"
}

fun formatearAnioNacimiento(valor: String): String {
    val limpio = valor.trim()
    if (limpio.equals("unknown", ignoreCase = true) || limpio.isEmpty()) {
        return "Desconocido"
    }
    if (limpio.equals("n/a", ignoreCase = true)) return "No aplica"

    val coincidencia = Regex("^(\\d+(?:\\.\\d+)?)(BBY|ABY)$", RegexOption.IGNORE_CASE)
        .matchEntire(limpio)
        ?: return limpio
    val numero = coincidencia.groupValues[1].replace('.', ',')
    val era = when (coincidencia.groupValues[2].uppercase()) {
        "BBY" -> "ABY"
        else -> "DBY"
    }
    return "$numero $era"
}

fun formatearFechaEstreno(valor: String): String {
    val fecha = runCatching { LocalDate.parse(valor) }.getOrNull() ?: return textoPresentable(valor)
    val meses = listOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre",
    )
    return "${fecha.dayOfMonth} de ${meses[fecha.monthValue - 1]} de ${fecha.year}"
}

fun textoPresentable(valor: String): String = when {
    valor.isBlank() || valor.equals("unknown", ignoreCase = true) -> "Desconocido"
    valor.equals("n/a", ignoreCase = true) -> "No aplica"
    else -> valor
}
