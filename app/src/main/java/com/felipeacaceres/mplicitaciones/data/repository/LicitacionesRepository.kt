package com.felipeacaceres.mplicitaciones.data.repository

import com.felipeacaceres.mplicitaciones.data.model.Licitacion
import com.felipeacaceres.mplicitaciones.data.network.ApiResult
import com.felipeacaceres.mplicitaciones.data.network.MercadoPublicoApiClient
import com.felipeacaceres.mplicitaciones.util.formatApiDate
import kotlinx.coroutines.delay
import java.time.LocalDate

/** Resultado de una búsqueda, con posibles advertencias parciales (ej. un día del rango falló). */
data class BusquedaResultado(
    val licitaciones: List<Licitacion>,
    val advertencias: List<String> = emptyList()
)

class LicitacionesRepository(
    private val api: MercadoPublicoApiClient = MercadoPublicoApiClient()
) {
    /** Máximo de días que se recorren en una búsqueda por rango, para no saturar la API pública. */
    private val maxDiasRango = 31

    suspend fun buscarPorCodigo(ticket: String, codigo: String): Result<List<Licitacion>> {
        return when (val r = api.buscar(ticket = ticket, codigo = codigo)) {
            is ApiResult.Success -> Result.success(r.data.Listado)
            is ApiResult.Error -> Result.failure(Exception(r.message))
        }
    }

    suspend fun buscarPorFecha(ticket: String, fecha: LocalDate, estado: String?): Result<List<Licitacion>> {
        return when (val r = api.buscar(ticket = ticket, fecha = formatApiDate(fecha), estado = estado)) {
            is ApiResult.Success -> Result.success(r.data.Listado)
            is ApiResult.Error -> Result.failure(Exception(r.message))
        }
    }

    /**
     * La API pública sólo acepta una fecha puntual por consulta, así que un rango
     * se resuelve iterando día a día (acotado a [maxDiasRango]) para permitir
     * análisis agregados por período.
     */
    suspend fun buscarPorRango(
        ticket: String,
        desde: LocalDate,
        hasta: LocalDate,
        estado: String?
    ): Result<BusquedaResultado> {
        if (hasta.isBefore(desde)) {
            return Result.failure(IllegalArgumentException("La fecha final debe ser posterior a la inicial."))
        }
        val totalDias = java.time.temporal.ChronoUnit.DAYS.between(desde, hasta) + 1
        if (totalDias > maxDiasRango) {
            return Result.failure(
                IllegalArgumentException("El rango máximo soportado es de $maxDiasRango días.")
            )
        }

        val licitaciones = mutableListOf<Licitacion>()
        val advertencias = mutableListOf<String>()
        var dia = desde
        while (!dia.isAfter(hasta)) {
            when (val r = api.buscar(ticket = ticket, fecha = formatApiDate(dia), estado = estado)) {
                is ApiResult.Success -> licitaciones += r.data.Listado
                is ApiResult.Error -> advertencias += "${formatApiDate(dia)}: ${r.message}"
            }
            dia = dia.plusDays(1)
            if (!dia.isAfter(hasta)) {
                delay(150) // evita saturar la API pública con ráfagas de requests
            }
        }
        return Result.success(BusquedaResultado(licitaciones, advertencias))
    }
}
