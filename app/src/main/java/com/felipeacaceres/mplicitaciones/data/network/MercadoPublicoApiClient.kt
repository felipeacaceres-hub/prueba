package com.felipeacaceres.mplicitaciones.data.network

import com.felipeacaceres.mplicitaciones.data.model.LicitacionesResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed class ApiResult {
    data class Success(val data: LicitacionesResponse) : ApiResult()
    data class Error(val message: String) : ApiResult()
}

/**
 * Cliente liviano sobre OkHttp para el servicio público de licitaciones de
 * Mercado Público. Se evita Retrofit/Moshi con codegen para minimizar
 * dependencias que requieran procesadores de anotaciones.
 */
class MercadoPublicoApiClient(
    private val baseUrl: String = "http://api.mercadopublico.cl/servicios/v1/publico/licitaciones.json"
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    suspend fun buscar(
        ticket: String,
        fecha: String? = null,
        codigo: String? = null,
        estado: String? = null,
        codigoOrganismo: String? = null
    ): ApiResult = withContext(Dispatchers.IO) {
        if (ticket.isBlank()) {
            return@withContext ApiResult.Error("Falta configurar el ticket de la API en Ajustes.")
        }
        val urlBuilder = baseUrl.toHttpUrl().newBuilder()
            .addQueryParameter("ticket", ticket)
        fecha?.let { urlBuilder.addQueryParameter("fecha", it) }
        codigo?.let { urlBuilder.addQueryParameter("codigo", it) }
        estado?.let { urlBuilder.addQueryParameter("estado", it) }
        codigoOrganismo?.let { urlBuilder.addQueryParameter("CodigoOrganismo", it) }

        val request = Request.Builder()
            .url(urlBuilder.build())
            .get()
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext ApiResult.Error(
                        "Error ${response.code} al consultar Mercado Público."
                    )
                }
                if (bodyString.isBlank()) {
                    return@withContext ApiResult.Success(LicitacionesResponse())
                }
                val parsed = json.decodeFromString(LicitacionesResponse.serializer(), bodyString)
                ApiResult.Success(parsed)
            }
        } catch (e: IOException) {
            ApiResult.Error("No se pudo conectar a Mercado Público: ${e.message}")
        } catch (e: Exception) {
            ApiResult.Error("No se pudo interpretar la respuesta de Mercado Público: ${e.message}")
        }
    }
}
