package com.felipeacaceres.mplicitaciones.util

import java.text.NumberFormat
import java.util.Locale

private val clpFormat: NumberFormat by lazy {
    NumberFormat.getNumberInstance(Locale("es", "CL")).apply {
        maximumFractionDigits = 0
    }
}

fun formatMonto(monto: Double?, moneda: String? = "CLP"): String {
    if (monto == null) return "No informado"
    val valor = clpFormat.format(monto)
    return if (moneda.isNullOrBlank()) "$ $valor" else "$valor $moneda"
}
