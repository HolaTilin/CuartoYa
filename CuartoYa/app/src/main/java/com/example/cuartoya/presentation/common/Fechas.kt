package com.example.cuartoya.presentation.common

import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val LocalePE = Locale.forLanguageTag("es-PE")

fun leerFechaIso(iso: String): Date? {
    if (iso.isBlank()) return null
    val formatos = listOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'")
    for (patron in formatos) {
        val formato = SimpleDateFormat(patron, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val fecha = runCatching { formato.parse(iso) }.getOrNull()
        if (fecha != null) return fecha
    }
    return null
}

fun fechaHora(iso: String): String =
    leerFechaIso(iso)?.let { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, LocalePE).format(it) }.orEmpty()

fun hora(iso: String): String =
    leerFechaIso(iso)?.let { DateFormat.getTimeInstance(DateFormat.SHORT, LocalePE).format(it) }.orEmpty()

fun fechaCorta(iso: String): String =
    leerFechaIso(iso)?.let { DateFormat.getDateInstance(DateFormat.MEDIUM, LocalePE).format(it) }.orEmpty()

fun fechaVisitaTexto(fecha: String, hora: String): String {
    val dia = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(fecha) }.getOrNull()
    val texto = dia?.let { DateFormat.getDateInstance(DateFormat.MEDIUM, LocalePE).format(it) } ?: fecha
    return "$texto · $hora"
}
