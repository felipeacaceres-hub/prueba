package com.felipeacaceres.mplicitaciones.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private val apiDateFormatter = DateTimeFormatter.ofPattern("ddMMyyyy")
private val displayDateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

/** Formatea una fecha al formato ddMMyyyy que exige el parámetro `fecha` de la API. */
fun formatApiDate(date: LocalDate): String = date.format(apiDateFormatter)

fun formatDisplayDate(date: LocalDate): String = date.format(displayDateFormatter)

/**
 * Intenta interpretar las fechas devueltas por la API, que llegan en formatos
 * distintos según el endpoint (ISO-8601 con o sin hora).
 */
fun parseApiDateTime(value: String?): LocalDateTime? {
    if (value.isNullOrBlank()) return null
    val candidates = listOf(
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,
        DateTimeFormatter.ISO_DATE_TIME
    )
    for (formatter in candidates) {
        try {
            return LocalDateTime.parse(value, formatter)
        } catch (_: DateTimeParseException) {
            // probar el siguiente formato
        }
    }
    return runCatching { LocalDate.parse(value.take(10)).atStartOfDay() }.getOrNull()
}

fun formatFriendlyDateTime(value: String?): String {
    val parsed = parseApiDateTime(value) ?: return value ?: "-"
    return parsed.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))
}
